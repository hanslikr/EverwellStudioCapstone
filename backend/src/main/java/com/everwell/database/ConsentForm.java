/*
 * Sources/guides utilized:
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/PreparedStatement.html
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/Connection.html
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/SQLException.html
 * https://docs.oracle.com/javase/tutorial/jdbc/basics/index.html
 * https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html
 * https://docs.oracle.com/javase/tutorial/jdbc/basics/processingsqlstatements.html
 * https://dev.mysql.com/doc/connector-j/en/
 * https://dev.mysql.com/doc/connector-j/en/connector-j-usagenotes-statements.html
 * https://dev.mysql.com/doc/connector-j/en/connector-j-reference.html
 * https://dev.to/marcobehler/jdbc-tutorial-nice-and-easy-32k7
 * https://www.comrevo.com/2019/07/java-mysql-insert-example-using-prepared-statement.html
 * https://www.youtube.com/watch?v=Q4T7jg0Lv4E
 * https://www.youtube.com/watch?v=CluKsd3UHg4
 * https://www.youtube.com/watch?v=IbCHISQOMUA
 * https://www.youtube.com/watch?v=S6mJpp5Dg7c
 * https://www.youtube.com/watch?v=Z4K7ibbzOq8
 */

package com.everwell.database;

// connect to the MySQL database.
import java.sql.Connection;

// prepare and execute the SQL statement.
import java.sql.PreparedStatement;

// handle DB errors.
import java.sql.SQLException;

// retrieve consent form information.
import java.sql.ResultSet;

// store consent form records.
import java.util.ArrayList;
import java.util.List;

public class ConsentForm {

    // hold information about a saved consent form.
    public static class ConsentRecord {

        private int consentId;
        private String serviceType;
        private String formResponses;
        private String consentDate;

        public ConsentRecord(int consentId, String serviceType,
                String formResponses, String consentDate) {
            this.consentId = consentId;
            this.serviceType = serviceType;
            this.formResponses = formResponses;
            this.consentDate = consentDate;
        }

        public int getConsentId() {
            return consentId;
        }

        public String getServiceType() {
            return serviceType;
        }

        public String getFormResponses() {
            return formResponses;
        }

        public String getConsentDate() {
            return consentDate;
        }
    }

    // save the completed consent form in the database.
    public boolean saveConsent(int customerId, String serviceDate,
            String formResponses, String signature)
            throws SQLException, ClassNotFoundException {

        // SQL statement to insert the consent form information.
        String sql = "INSERT INTO consent_forms "
                + "(customer_id, service_type, form_responses, client_signature) "
                + "VALUES (?, ?, ?, ?)";

        // connect to the database and prep the SQL statement.
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // connect the customer ID to the consent form.
            statement.setInt(1, customerId);

            // identify which service the consent form is for.
            statement.setString(2, "Head and Scalp Treatment");

            // add the customer responses and service date to the database.
            statement.setString(3, "Service Date: " + serviceDate
                    + "\n" + formResponses);

            // save the customer's typed signature.
            statement.setString(4, signature);

            // execute the SQL statement and check if the form was saved.
            return statement.executeUpdate() > 0;
        }
    }

    // save the completed massage therapy consent form in the database.
    public boolean saveMassageConsent(int customerId, String serviceDate,
            String formResponses, String signature)
            throws SQLException, ClassNotFoundException {

        // SQL statement to insert the massage consent form information.
        String sql = "INSERT INTO consent_forms "
                + "(customer_id, service_type, form_responses, client_signature) "
                + "VALUES (?, ?, ?, ?)";

        // connect to the database and prepare the SQL statement.
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // connect the customer ID to the consent form.
            statement.setInt(1, customerId);

            // identify which service the consent form is for.
            statement.setString(2, "Massage Therapy");

            // add the customer responses and service date to the database.
            statement.setString(3, "Service Date: " + serviceDate
                    + "\n" + formResponses);

            // save the customer's typed signature.
            statement.setString(4, signature);

            // execute the SQL statement and check if the form was saved.
            return statement.executeUpdate() > 0;
        }
    }

    // get the customer's saved consent forms.
    public List<ConsentRecord> getConsentFormsByCustomer(int customerId)
            throws SQLException, ClassNotFoundException {

        List<ConsentRecord> records = new ArrayList<>();

        String sql = "SELECT consent_id, service_type, form_responses, consent_date "
                + "FROM consent_forms WHERE customer_id = ? "
                + "ORDER BY consent_date DESC";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    records.add(new ConsentRecord(
                            result.getInt("consent_id"),
                            result.getString("service_type"),
                            result.getString("form_responses"),
                            result.getString("consent_date")));
                }
            }
        }

        return records;
    }

    // count the customer's saved consent forms.
    public int getConsentCount(int customerId)
            throws SQLException, ClassNotFoundException {

        String sql = "SELECT COUNT(*) AS total "
                + "FROM consent_forms WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("total");
                }
            }
        }

        return 0;
    }

    // check if the customer has earned a reward.
    public boolean isRewardEligible(int customerId)
            throws SQLException, ClassNotFoundException {

        return getConsentCount(customerId) >= 10;
    }
}
