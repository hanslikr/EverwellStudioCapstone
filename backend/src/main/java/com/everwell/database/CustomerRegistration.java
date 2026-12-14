// Class to register customers using their name, email, date of birth, and password.

//class for registering customers
// PW's are now being hashed before storage in MySQL db.

// sources/guides used:
// https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/Connection.html
// https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/PreparedStatement.html
// https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/SQLException.html
// https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/time/LocalDate.html
// https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html
// https://github.com/jeremyh/jBCrypt

package com.everwell.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import org.mindrot.jbcrypt.BCrypt;

public class CustomerRegistration {

    // customer info from registration form here:
    public boolean registerCustomer(
            String firstName,
            String lastName,
            String email,
            LocalDate dateOfBirth,
            String password) throws SQLException, ClassNotFoundException {

        // hash the password before saving it.
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));

        // insert a new customer into the database:
        String sql = "INSERT INTO customers "
                + "(first_name, last_name, email, date_of_birth, password_hash) "
                + "VALUES (?, ?, ?, ?, ?)";

        // connect to db and and prepare the SQL statement.
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // Add the customer information to the SQL statement.
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.setDate(4, java.sql.Date.valueOf(dateOfBirth));
            statement.setString(5, passwordHash);

            // execute SQL statement and check if customer got added as expected
            return statement.executeUpdate() == 1;

        }
    }
}
