
//Sources/guides utilized:
// https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/Connection.html
// https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html
// https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/SQLException.html
// https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/ClassNotFoundException.html

package com.everwell.database;

// imports the classes needed to work with the db connection.
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        // try to connect to the Everwell db.
        // the connection automatically closes when the test is finished.
        try (Connection connection = DatabaseConnection.getConnection()) {

            // If the connection works, display a confirmation message.
            if (connection != null && !connection.isClosed()) {
                System.out.println("Successfully connected to Everwell Wellness database!");
            }

        } catch (SQLException | ClassNotFoundException e) {

            // if something is to goes wrong, display the problem/error
            System.out.println("Database connection failed.");
            e.printStackTrace();
        }
    }
}
