
// Sources/referenced
// https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpExchange.html
// https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/package-summary.html
// https://www.youtube.com/watch?v=LJjIaCKuzoc
// https://www.youtube.com/results?search_query=Java+HttpServer+POST+HTML+form+MySQL+JDBC
// https://www.youtube.com/results?search_query=Java+HttpServer+HttpExchange+tutorial+Windows
// https://www.youtube.com/results?search_query=Java+HttpServer+HTML+form+POST+tutorial
// https://www.youtube.com/results?search_query=Java+URLDecoder+HashMap+form+data+tutorial
// https://github.com/jeremyh/jBCrypt

package com.everwell.database;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WebsiteServer {

    // keeps track of customers and employees who are logged in.
    private static final Map<String, String> sessions = new ConcurrentHashMap<>();
    private static final Map<String, Integer> sessionIds = new ConcurrentHashMap<>();

    // get the logged in account from the browser cookie.
    private static String getSessionId(HttpExchange exchange) {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");

        if (cookie != null) {
            for (String item : cookie.split(";")) {
                item = item.trim();

                if (item.startsWith("EVERWELL_SESSION=")) {
                    return item.substring("EVERWELL_SESSION=".length());
                }
            }
        }

        return null;
    }

    // check if the logged in account is a customer.
    private static int getLoggedInCustomerId(HttpExchange exchange) {
        String sessionId = getSessionId(exchange);

        if (sessionId != null && "customer".equals(sessions.get(sessionId))) {
            return sessionIds.get(sessionId);
        }

        return -1;
    }

    // check if the logged in account is an employee.
    private static int getLoggedInEmployeeId(HttpExchange exchange) {
        String sessionId = getSessionId(exchange);

        if (sessionId != null && "employee".equals(sessions.get(sessionId))) {
            return sessionIds.get(sessionId);
        }

        return -1;
    }

    // separate information sent from website forms.
    private static Map<String, String> getFormFields(HttpExchange exchange)
            throws IOException {

        String formData = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> fields = new HashMap<>();

        for (String field : formData.split("&")) {
            String[] parts = field.split("=", 2);

            if (parts.length == 2) {
                String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                fields.put(name, value);
            }
        }

        return fields;
    }

    // send a response back to the website.
    private static void sendResponse(HttpExchange exchange, int status,
            String response, String contentType) throws IOException {

        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, responseBytes.length);
        exchange.getResponseBody().write(responseBytes);
        exchange.close();
    }

    // send the browser back to the homepage.
    private static void redirectHome(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Location", "/");
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    // read and display an HTML page.
    private static void sendPage(HttpExchange exchange, String fileName)
            throws IOException {

        Path file = Path.of("..", fileName);
        byte[] page = Files.readAllBytes(file);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, page.length);
        exchange.getResponseBody().write(page);
        exchange.close();
    }

    // keep special characters from breaking JSON responses.
    private static String jsonValue(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    public static void main(String[] args) throws IOException {

        // web server on port 8081.
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8081), 0);

        // allow the website to load pictures from the images folder.
        server.createContext("/images/", exchange -> {

            String imageName = exchange.getRequestURI().getPath()
                    .substring("/images/".length());

            Path imageFolder = Path.of("..", "images").toAbsolutePath().normalize();
            Path imageFile = imageFolder.resolve(imageName).normalize();

            if (!imageFile.startsWith(imageFolder) || !Files.isRegularFile(imageFile)) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            String contentType = Files.probeContentType(imageFile);

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            byte[] image = Files.readAllBytes(imageFile);

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, image.length);
            exchange.getResponseBody().write(image);
            exchange.close();
        });

        // show the website when someone visits the homepage.
        server.createContext("/", exchange -> {
            sendPage(exchange, "index.html");
        });

        // show the consent forms when someone visits the consent page.
        server.createContext("/consent.html", exchange -> {
            if (getLoggedInCustomerId(exchange) < 1) {
                redirectHome(exchange);
                return;
            }

            sendPage(exchange, "consent.html");
        });

        // show the massage consent form when someone visits the massage consent page.
        server.createContext("/massage-consent.html", exchange -> {
            if (getLoggedInCustomerId(exchange) < 1) {
                redirectHome(exchange);
                return;
            }

            sendPage(exchange, "massage-consent.html");
        });

        // only show the dashboard if the customer is logged in.
        server.createContext("/dashboard.html", exchange -> {

            if (getLoggedInCustomerId(exchange) < 1) {
                redirectHome(exchange);
                return;
            }

            sendPage(exchange, "dashboard.html");
        });

        // only show the employee dashboard if an employee is logged in.
        server.createContext("/employee-dashboard.html", exchange -> {

            if (getLoggedInEmployeeId(exchange) < 1) {
                redirectHome(exchange);
                return;
            }

            sendPage(exchange, "employee-dashboard.html");
        });

        // handle customer login.
        server.createContext("/login", exchange -> {

            try {
                Map<String, String> fields = getFormFields(exchange);

                String email = fields.get("email");
                String password = fields.get("password");

                if (email == null || email.isBlank()
                        || password == null || password.isBlank()) {
                    sendResponse(exchange, 400,
                            "Please enter your email and password.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                CustomerLogin login = new CustomerLogin();
                int customerId = login.loginCustomer(email, password);

                if (customerId > 0) {
                    String sessionId = UUID.randomUUID().toString();

                    sessions.put(sessionId, "customer");
                    sessionIds.put(sessionId, customerId);

                    exchange.getResponseHeaders().add(
                            "Set-Cookie",
                            "EVERWELL_SESSION=" + sessionId
                                    + "; HttpOnly; SameSite=Lax; Path=/");

                    sendResponse(exchange, 200, "Login successful!",
                            "text/plain; charset=UTF-8");
                } else {
                    sendResponse(exchange, 401, "Incorrect email or password.",
                            "text/plain; charset=UTF-8");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Login error. Please try again.",
                        "text/plain; charset=UTF-8");
            }
        });

        // handle employee login.
        server.createContext("/employee-login", exchange -> {

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendPage(exchange, "employee-login.html");
                return;
            }

            try {
                Map<String, String> fields = getFormFields(exchange);

                String email = fields.get("email");
                String password = fields.get("password");

                if (email == null || email.isBlank()
                        || password == null || password.isBlank()) {
                    sendResponse(exchange, 400,
                            "Please enter your email and password.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                int employeeId = EmployeeLogin.loginEmployee(email, password);

                if (employeeId > 0) {
                    String sessionId = UUID.randomUUID().toString();

                    sessions.put(sessionId, "employee");
                    sessionIds.put(sessionId, employeeId);

                    exchange.getResponseHeaders().add(
                            "Set-Cookie",
                            "EVERWELL_SESSION=" + sessionId
                                    + "; HttpOnly; SameSite=Lax; Path=/");

                    sendResponse(exchange, 200, "Employee login successful!",
                            "text/plain; charset=UTF-8");
                } else {
                    sendResponse(exchange, 401,
                            "Incorrect employee email or password.",
                            "text/plain; charset=UTF-8");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500,
                        "Employee login error. Please try again.",
                        "text/plain; charset=UTF-8");
            }
        });

        // get the customer list for employees.
        server.createContext("/api/employee/customers", exchange -> {

            int employeeId = getLoggedInEmployeeId(exchange);

            if (employeeId < 1) {
                sendResponse(exchange, 401, "{\"error\":\"Employee login required.\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            try {
                String sql = "SELECT first_name, last_name, email, date_of_birth "
                        + "FROM customers ORDER BY last_name, first_name";

                StringBuilder response = new StringBuilder("[");

                try (var connection = DatabaseConnection.getConnection();
                        var statement = connection.prepareStatement(sql);
                        var result = statement.executeQuery()) {

                    boolean first = true;

                    while (result.next()) {
                        if (!first) {
                            response.append(",");
                        }

                        first = false;

                        response.append("{")
                                .append("\"firstName\":\"")
                                .append(jsonValue(result.getString("first_name"))).append("\",")
                                .append("\"lastName\":\"")
                                .append(jsonValue(result.getString("last_name"))).append("\",")
                                .append("\"email\":\"")
                                .append(jsonValue(result.getString("email"))).append("\",")
                                .append("\"dateOfBirth\":\"")
                                .append(jsonValue(result.getString("date_of_birth"))).append("\"")
                                .append("}");
                    }
                }

                response.append("]");

                sendResponse(exchange, 200, response.toString(),
                        "application/json; charset=UTF-8");

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Could not load customers.\"}",
                        "application/json; charset=UTF-8");
            }
        });

        // send the logged in account information to the website.
        server.createContext("/api/me", exchange -> {

            String sessionId = getSessionId(exchange);

            if (sessionId == null || !sessions.containsKey(sessionId)) {
                sendResponse(exchange, 401, "{\"error\":\"Please log in.\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            int accountId = sessionIds.get(sessionId);
            String role = sessions.get(sessionId);

            try {
                String sql;

                if ("customer".equals(role)) {
                    sql = "SELECT first_name, last_name, email, date_of_birth "
                            + "FROM customers WHERE customer_id = ?";
                } else {
                    sql = "SELECT first_name, last_name, email "
                            + "FROM employees WHERE employee_id = ?";
                }

                try (var connection = DatabaseConnection.getConnection();
                        var statement = connection.prepareStatement(sql)) {

                    statement.setInt(1, accountId);

                    try (var result = statement.executeQuery()) {
                        if (result.next()) {
                            String response = "{"
                                    + "\"id\":" + accountId + ","
                                    + "\"role\":\"" + role + "\","
                                    + "\"firstName\":\"" + jsonValue(result.getString("first_name")) + "\","
                                    + "\"lastName\":\"" + jsonValue(result.getString("last_name")) + "\","
                                    + "\"email\":\"" + jsonValue(result.getString("email")) + "\","
                                    + ("customer".equals(role)
                                            ? "\"dateOfBirth\":\"" + jsonValue(result.getString("date_of_birth")) + "\""
                                            : "\"dateOfBirth\":\"\"")
                                    + "}";

                            sendResponse(exchange, 200, response,
                                    "application/json; charset=UTF-8");
                            return;
                        }
                    }
                }

                sendResponse(exchange, 404, "{\"error\":\"Account not found.\"}",
                        "application/json; charset=UTF-8");

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Could not load account.\"}",
                        "application/json; charset=UTF-8");
            }
        });

        // get customer consent history and reward information.
        server.createContext("/api/consents", exchange -> {

            int customerId = getLoggedInCustomerId(exchange);

            if (customerId < 1) {
                sendResponse(exchange, 401, "{\"error\":\"Please log in.\"}",
                        "application/json; charset=UTF-8");
                return;
            }

            try {
                ConsentForm consentForm = new ConsentForm();
                var records = consentForm.getConsentFormsByCustomer(customerId);
                int count = consentForm.getConsentCount(customerId);

                StringBuilder response = new StringBuilder();
                response.append("{\"count\":").append(count)
                        .append(",\"rewardEligible\":").append(count >= 10)
                        .append(",\"forms\":[");

                for (int i = 0; i < records.size(); i++) {
                    ConsentForm.ConsentRecord record = records.get(i);

                    if (i > 0) {
                        response.append(",");
                    }

                    response.append("{")
                            .append("\"consentId\":").append(record.getConsentId()).append(",")
                            .append("\"serviceType\":\"").append(jsonValue(record.getServiceType())).append("\",")
                            .append("\"formResponses\":\"").append(jsonValue(record.getFormResponses())).append("\",")
                            .append("\"consentDate\":\"").append(jsonValue(record.getConsentDate())).append("\"")
                            .append("}");
                }

                response.append("]}");

                sendResponse(exchange, 200, response.toString(),
                        "application/json; charset=UTF-8");

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\":\"Could not load consent forms.\"}",
                        "application/json; charset=UTF-8");
            }
        });

        // log the customer or employee out and clear the session.
        server.createContext("/logout", exchange -> {

            String sessionId = getSessionId(exchange);

            if (sessionId != null) {
                sessions.remove(sessionId);
                sessionIds.remove(sessionId);
            }

            exchange.getResponseHeaders().add(
                    "Set-Cookie",
                    "EVERWELL_SESSION=; HttpOnly; SameSite=Lax; Path=/; Max-Age=0");

            exchange.getResponseHeaders().set("Location", "/");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });

        // handle customer registration.
        server.createContext("/register", exchange -> {

            try {
                Map<String, String> fields = getFormFields(exchange);

                String firstName = fields.get("firstName");
                String lastName = fields.get("lastName");
                String email = fields.get("email");
                String dateOfBirth = fields.get("dob");
                String password = fields.get("password");

                if (firstName == null || lastName == null
                        || email == null || dateOfBirth == null
                        || password == null) {
                    sendResponse(exchange, 400,
                            "Please complete all registration fields.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                CustomerRegistration registration = new CustomerRegistration();

                boolean registered = registration.registerCustomer(
                        firstName,
                        lastName,
                        email,
                        LocalDate.parse(dateOfBirth),
                        password);

                if (registered) {
                    sendResponse(exchange, 200, "Registration successful!",
                            "text/plain; charset=UTF-8");
                } else {
                    sendResponse(exchange, 400,
                            "Registration was not completed.",
                            "text/plain; charset=UTF-8");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 400,
                        "Registration error. Please check the information.",
                        "text/plain; charset=UTF-8");
            }
        });

        // handle completed consent form submissions.
        server.createContext("/consent", exchange -> {

            try {
                int customerId = getLoggedInCustomerId(exchange);

                if (customerId < 1) {
                    sendResponse(exchange, 401, "Please log in first.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                Map<String, String> fields = getFormFields(exchange);

                String serviceDate = fields.get("serviceDate");
                String scalpConcerns = fields.getOrDefault("scalpConcerns", "");
                String scalpConditions = fields.get("scalpConditions");
                String allergies = fields.getOrDefault("allergies", "");
                String medications = fields.getOrDefault("medications", "");
                String additionalInformation = fields.getOrDefault("additionalInformation", "");
                String acknowledgment = fields.get("acknowledgment");
                String signature = fields.get("signature");

                if (serviceDate == null || serviceDate.isBlank()
                        || scalpConditions == null || scalpConditions.isBlank()
                        || !"Yes".equals(acknowledgment)
                        || signature == null || signature.isBlank()) {
                    sendResponse(exchange, 400,
                            "Please complete all required fields.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                String formResponses = "Scalp Concerns: " + scalpConcerns
                        + "\nScalp Conditions: " + scalpConditions
                        + "\nAllergies: " + allergies
                        + "\nMedications: " + medications
                        + "\nAdditional Information: " + additionalInformation;

                ConsentForm consentForm = new ConsentForm();

                boolean saved = consentForm.saveConsent(
                        customerId, serviceDate, formResponses, signature);

                if (saved) {
                    sendResponse(exchange, 200, "Consent form saved successfully!",
                            "text/plain; charset=UTF-8");
                } else {
                    sendResponse(exchange, 500, "Consent form was not saved.",
                            "text/plain; charset=UTF-8");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "Consent form error. Please try again.",
                        "text/plain; charset=UTF-8");
            }
        });

        // handle completed massage consent form submissions.
        server.createContext("/massage-consent", exchange -> {

            try {
                int customerId = getLoggedInCustomerId(exchange);

                if (customerId < 1) {
                    sendResponse(exchange, 401, "Please log in first.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                Map<String, String> fields = getFormFields(exchange);

                String serviceDate = fields.get("serviceDate");
                String massageConcerns = fields.getOrDefault("massageConcerns", "");
                String areasToFocus = fields.getOrDefault("areasToFocus", "");
                String areasToAvoid = fields.getOrDefault("areasToAvoid", "");
                String injuriesConditions = fields.getOrDefault("injuriesConditions", "");
                String allergies = fields.getOrDefault("allergies", "");
                String medications = fields.getOrDefault("medications", "");
                String additionalInformation = fields.getOrDefault("additionalInformation", "");
                String acknowledgment = fields.get("acknowledgment");
                String signature = fields.get("signature");

                if (serviceDate == null || serviceDate.isBlank()
                        || !"Yes".equals(acknowledgment)
                        || signature == null || signature.isBlank()) {
                    sendResponse(exchange, 400,
                            "Please complete all required fields.",
                            "text/plain; charset=UTF-8");
                    return;
                }

                String formResponses = "Massage Concerns: " + massageConcerns
                        + "\nAreas to Focus On: " + areasToFocus
                        + "\nAreas to Avoid: " + areasToAvoid
                        + "\nInjuries or Medical Conditions: " + injuriesConditions
                        + "\nAllergies: " + allergies
                        + "\nMedications: " + medications
                        + "\nAdditional Information: " + additionalInformation;

                ConsentForm consentForm = new ConsentForm();

                boolean saved = consentForm.saveMassageConsent(
                        customerId, serviceDate, formResponses, signature);

                if (saved) {
                    sendResponse(exchange, 200,
                            "Massage consent form saved successfully!",
                            "text/plain; charset=UTF-8");
                } else {
                    sendResponse(exchange, 500,
                            "Massage consent form was not saved.",
                            "text/plain; charset=UTF-8");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500,
                        "Massage consent form error. Please try again.",
                        "text/plain; charset=UTF-8");
            }
        });

        // start web server.
        server.start();

        System.out.println("Website is running at http://localhost:8081");
    }
}
