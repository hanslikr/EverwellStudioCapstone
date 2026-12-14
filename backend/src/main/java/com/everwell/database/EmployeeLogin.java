
// Class to handle employee login.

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

// retrieve employee information.
import java.sql.ResultSet;

// handle DB errors.
import java.sql.SQLException;

// check the employee's password.
import org.mindrot.jbcrypt.BCrypt;

public class EmployeeLogin {

    // check employee email and password in database.
    public static int loginEmployee(String email, String password)
            throws SQLException, ClassNotFoundException {

        // find the employee using their email.
        String sql = "SELECT employee_id, password_hash "
                + "FROM employees WHERE email = ?";

        // connect to the database and prepare the SQL statement.
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            // add the employee email to the query.
            statement.setString(1, email);

            // retrieve the matching employee.
            try (ResultSet result = statement.executeQuery()) {

                // make sure employee account exists.
                if (result.next()) {

                    // get the saved password.
                    String passwordHash = result.getString("password_hash");

                    // check password against saved hash.
                    if (passwordHash != null && passwordHash.startsWith("$2")
                            && BCrypt.checkpw(password, passwordHash)) {

                        // return employee ID if login works.
                        return result.getInt("employee_id");
                    }
                }
            }
        }

        // return -1 if login fails.
        return -1;
    }
}
