
// Sources/refrenced
//https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpExchange.html
//https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/package-summary.html
//https://docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpExchange.html
//https://www.youtube.com/watch?v=LJjIaCKuzoc&utm
//https://www.youtube.com/results?search_query=Java+HttpServer+POST+HTML+form+MySQL+JDBC 
//https://www.youtube.com/results?search_query=Java+HttpServer+HttpExchange+tutorial+Windows
//https://www.youtube.com/results?search_query=Java+HttpServer+HTML+form+POST+tutorial
//https://www.youtube.com/results?search_query=Java+URLDecoder+HashMap+form+data+tutorial 

package com.everwell.database;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class WebsiteServer {

    public static void main(String[] args) throws IOException {

        // web server on port 8081
        HttpServer server = HttpServer.create(
                new InetSocketAddress(8081), 0);

        // show website the website when someone visits homepage
        server.createContext("/", exchange -> {

            // read existing HTML file..
            Path file = Path.of("..", "index.html");
            byte[] page = Files.readAllBytes(file);

            // tell the browser the response is a HTML page
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, page.length);

            exchange.getResponseBody().write(page);

            exchange.close();
        });

        // show the consent forms when someone visits the consent page.
        server.createContext("/consent.html", exchange -> {

            // read existing consent form file.
            Path file = Path.of("..", "consent.html");
            byte[] page = Files.readAllBytes(file);

            // tell the browser the response is a HTML page.
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, page.length);
            exchange.getResponseBody().write(page);
            exchange.close();
        });

        // show the massage consent form when someone visits the massage consent page.
        server.createContext("/massage-consent.html", exchange -> {

            // read the existing massage consent form file.
            Path file = Path.of("..", "massage-consent.html");
            byte[] page = Files.readAllBytes(file);

            // tell the browser the response is a HTML page.
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, page.length);
            exchange.getResponseBody().write(page);
            exchange.close();
        });

        // show the dashboard when someone visits the dashboard page.
        server.createContext("/dashboard.html", exchange -> {

            // read the existing dashboard file.
            Path file = Path.of("..", "dashboard.html");
            byte[] page = Files.readAllBytes(file);

            // tell the browser the response is a HTML page.
            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(200, page.length);
            exchange.getResponseBody().write(page);
            exchange.close();
        });

        // handle customer registration.
        server.createContext("/register", exchange -> {

            String response;
            int responseCode = 200;

            try {
                // get customer information from the registration form.
                InputStream input = exchange.getRequestBody();
                String formData = new String(input.readAllBytes(), StandardCharsets.UTF_8);

                // separate the customer information.
                String[] fields = formData.split("&");

                String firstName = URLDecoder.decode(fields[0].split("=")[1], StandardCharsets.UTF_8);
                String lastName = URLDecoder.decode(fields[1].split("=")[1], StandardCharsets.UTF_8);
                String email = URLDecoder.decode(fields[2].split("=")[1], StandardCharsets.UTF_8);
                String dateOfBirth = URLDecoder.decode(fields[3].split("=")[1], StandardCharsets.UTF_8);
                String password = URLDecoder.decode(fields[4].split("=")[1], StandardCharsets.UTF_8);

                // save customer information in the database.
                CustomerRegistration registration = new CustomerRegistration();

                boolean registered = registration.registerCustomer(
                        firstName,
                        lastName,
                        email,
                        LocalDate.parse(dateOfBirth),
                        password);

                // show if the customer was registered successfully.
                if (registered) {
                    response = "Registration successful!";
                } else {
                    response = "Registration was not completed.";
                }

            } catch (Exception e) {
                e.printStackTrace();
                response = "Registration error: " + e.getMessage();
                responseCode = 500;
            }

            // tell browser request was successful =200- responsebody=registration message
            // sent back to website. close connection after sending.
            // https://www.youtube.com/watch?v=LJjIaCKuzoc&utm
            // https://www.youtube.com/watch?v=9HQkw89Ulqk&utm
            exchange.sendResponseHeaders(responseCode, response.getBytes(StandardCharsets.UTF_8).length);
            exchange.getResponseBody().write(response.getBytes(StandardCharsets.UTF_8));
            exchange.close();
        });

        // handle completed consent form submissions.
        server.createContext("/consent", exchange -> {

            String response;
            int responseCode = 200;

            try {
                // get the consent information from the form.
                InputStream input = exchange.getRequestBody();
                String formData = new String(input.readAllBytes(), StandardCharsets.UTF_8);

                // separate the consent form information.
                Map<String, String> fields = new HashMap<>();

                for (String field : formData.split("&")) {
                    String[] parts = field.split("=", 2);

                    if (parts.length == 2) {
                        String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                        String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                        fields.put(name, value);
                    }
                }

                // get the customer information from the consent form.
                int customerId = Integer.parseInt(fields.get("customerId"));
                String serviceDate = fields.get("serviceDate");
                String scalpConcerns = fields.getOrDefault("scalpConcerns", "");
                String scalpConditions = fields.get("scalpConditions");
                String allergies = fields.getOrDefault("allergies", "");
                String medications = fields.getOrDefault("medications", "");
                String additionalInformation = fields.getOrDefault("additionalInformation", "");
                String acknowledgment = fields.get("acknowledgment");
                String signature = fields.get("signature");

                // check that the required consent information was provided.
                if (serviceDate == null || serviceDate.isBlank()
                        || scalpConditions == null || scalpConditions.isBlank()
                        || !"Yes".equals(acknowledgment)
                        || signature == null || signature.isBlank()) {
                    throw new IllegalArgumentException("Please complete all required fields.");
                }

                // collect the customer's answers together.
                String formResponses = "Scalp Concerns: " + scalpConcerns
                        + "\nScalp Conditions: " + scalpConditions
                        + "\nAllergies: " + allergies
                        + "\nMedications: " + medications
                        + "\nAdditional Information: " + additionalInformation;

                // save the completed consent form in the database.
                ConsentForm consentForm = new ConsentForm();

                boolean saved = consentForm.saveConsent(
                        customerId,
                        serviceDate,
                        formResponses,
                        signature);

                // show if the consent form was saved successfully.
                if (saved) {
                    response = "Consent form saved successfully!";
                } else {
                    response = "Consent form was not saved.";
                    responseCode = 500;
                }

            } catch (Exception e) {
                e.printStackTrace();
                response = "Consent form error: " + e.getMessage();
                responseCode = 500;
            }

            // send the consent form response back to the website.
            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseCode, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });

        // handle completed massage consent form submissions.
        server.createContext("/massage-consent", exchange -> {

            String response;
            int responseCode = 200;

            try {
                // get the massage consent information from the form.
                InputStream input = exchange.getRequestBody();
                String formData = new String(input.readAllBytes(), StandardCharsets.UTF_8);

                // separate the massage consent information.
                Map<String, String> fields = new HashMap<>();

                for (String field : formData.split("&")) {
                    String[] parts = field.split("=", 2);

                    if (parts.length == 2) {
                        String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                        String value = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                        fields.put(name, value);
                    }
                }

                // get the customer information from the massage consent form.
                int customerId = Integer.parseInt(fields.get("customerId"));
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

                // check that the required consent information was provided.
                if (serviceDate == null || serviceDate.isBlank()
                        || !"Yes".equals(acknowledgment)
                        || signature == null || signature.isBlank()) {
                    throw new IllegalArgumentException("Please complete all required fields.");
                }

                // collect the customer's answers together.
                String formResponses = "Massage Concerns: " + massageConcerns
                        + "\nAreas to Focus On: " + areasToFocus
                        + "\nAreas to Avoid: " + areasToAvoid
                        + "\nInjuries or Medical Conditions: " + injuriesConditions
                        + "\nAllergies: " + allergies
                        + "\nMedications: " + medications
                        + "\nAdditional Information: " + additionalInformation;

                // save the completed massage consent form in the database.
                ConsentForm consentForm = new ConsentForm();

                boolean saved = consentForm.saveMassageConsent(
                        customerId,
                        serviceDate,
                        formResponses,
                        signature);

                // show if the massage consent form was saved successfully.
                if (saved) {
                    response = "Massage consent form saved successfully!";
                } else {
                    response = "Massage consent form was not saved.";
                    responseCode = 500;
                }

            } catch (Exception e) {
                e.printStackTrace();
                response = "Massage consent form error: " + e.getMessage();
                responseCode = 500;
            }

            // send the massage consent form response back to the website.
            byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseCode, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });

        // start web server.
        server.start();

        System.out.println("Website is running at http://localhost:8081");
    }
}
