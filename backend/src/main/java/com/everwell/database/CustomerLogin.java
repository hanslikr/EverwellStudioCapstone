
// Class to handle customer login.

/*
 * Sources/guides utilized:
 * https://github.com/jeremyh/jBCrypt
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/PreparedStatement.html
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/ResultSet.html
 * https://docs.oracle.com/javase/tutorial/jdbc/basics/prepared.html
 */

package com.everwell.database;

// connect to the MySQL database.
import java.sql.Connection;

// prepare and execute the SQL statement.
import java.sql.PreparedStatement;

// retrieve customer information.
import java.sql.ResultSet;

// handle DB errors.
import java.sql.SQLException;

// check the customer's password.
import org.mindrot.jbcrypt.BCrypt;

public class CustomerLogin {

    // check the customer's email and password.
    public int loginCustomer(String email, String password)
            throws SQLException, ClassNotFoundException {

        // find the customer using their email.
        String sql = "SELECT customer_id, password_hash "
                + "FROM customers WHERE email = ?";

        // connect to the database and prepare the SQL statement.
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // add the customer's email to the query.
            statement.setString(1, email);

            // retrieve the matching customer.
            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    // get the saved password
                    String passwordHash = result.getString("password_hash");

                    // compare the entered password with the saved hash.
                    if (passwordHash != null && passwordHash.startsWith("$2")
                            && BCrypt.checkpw(password, passwordHash)) {

                        // return the customer ID if login is successful
                        return result.getInt("customer_id");
                    }
                }
            }
        }

        // return -1 if login fails
        return -1;
    }
}
