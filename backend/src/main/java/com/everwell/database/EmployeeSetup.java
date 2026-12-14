
// Class to create an employee account.

/*
 * Sources/guides utilized:
 * https://github.com/jeremyh/jBCrypt
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/PreparedStatement.html
 * https://docs.oracle.com/en/java/javase/17/docs/api/java.util/java/util/Scanner.html
 */

package com.everwell.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

import org.mindrot.jbcrypt.BCrypt;

public class EmployeeSetup {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            // collect employee information.
            System.out.print("Employee first name: ");
            String firstName = scanner.nextLine().trim();

            System.out.print("Employee last name: ");
            String lastName = scanner.nextLine().trim();

            System.out.print("Employee email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Employee password: ");
            String password = scanner.nextLine();

            // make sure required information was entered.
            if (firstName.isBlank() || lastName.isBlank()
                    || email.isBlank() || password.length() < 8) {

                System.out.println("Please enter all information and use a password with at least 8 characters.");
                return;
            }

            // hash password before saving it.
            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));

            // insert the employee information into the database.
            String sql = "INSERT INTO employees "
                    + "(first_name, last_name, email, password_hash) "
                    + "VALUES (?, ?, ?, ?)";

            try (Connection connection = DatabaseConnection.getConnection();
                    PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, firstName);
                statement.setString(2, lastName);
                statement.setString(3, email);
                statement.setString(4, passwordHash);

                // save employee account in database.
                statement.executeUpdate();

                System.out.println("Employee account created successfully.");
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println("Employee account could not be created: " + e.getMessage());
        }
    }
}
