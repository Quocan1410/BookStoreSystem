package Model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import Utils.DBConnection;

public class AuthModel {

    private Connection connect;

    // Method to validate the sign-in credentials using Statement
    public boolean validateSignIn(String username, String password) throws SQLException {
        String selectData = "SELECT username, password FROM Users WHERE username = '" + username + "' AND password = '" + password + "'";

        try {
            connect = DBConnection.connect();
            Statement stmt = connect.createStatement();
            ResultSet result = stmt.executeQuery(selectData);

            return result.next(); // If a record is found, the credentials are valid
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (connect != null) {
                connect.close();
            }

        }
    }

    // Create the Users table if it doesn't exist
    public void createUsersTable() throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS Users (" +
                                "id INTEGER PRIMARY KEY, " +
                                "username varchar(100) NOT NULL, " +
                                "password varchar(100) NOT NULL, " +
                                "email varchar(100) NOT NULL" + ");";
        try {
            connect = DBConnection.connect();
            if (connect != null) {
                Statement stmt = connect.createStatement();
                stmt.execute(createTableSQL);
                stmt.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (connect != null) {
                connect.close();
            }
        }
    }

    // Check if username exists in the database
    public boolean isUsernameTaken(String username) throws SQLException {
        String checkUsername = "SELECT * FROM Users WHERE username = '" + username + "'";
        try {
            connect = DBConnection.connect();
            Statement stmt = connect.createStatement();
            ResultSet result = stmt.executeQuery(checkUsername);
            return result.next(); // If a record is found, the username is taken
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (connect != null) {
                connect.close();
            }
        }
    }

    // Register a new user
    public void registerUser(String username, String password, String email) throws SQLException {
        String insertData = "INSERT INTO Users (username, password, email) VALUES ('" + username + "', '" + password + "', '" + email + "')";
        try {
            connect = DBConnection.connect();
            Statement stmt = connect.createStatement();
            stmt.executeUpdate(insertData);
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (connect != null) {
                connect.close();
            }
        }
    }
    
    // Check if username and email match for password recovery
    public boolean checkForgotPassword(String username, String email) throws SQLException {
        String checkData = "SELECT username, email FROM Users WHERE username = '" + username + "' AND email = '" + email + "'";
        try {
            connect = DBConnection.connect();
            Statement stmt = connect.createStatement();
            ResultSet result = stmt.executeQuery(checkData);
            return result.next(); // If a record is found, the username and email match
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (connect != null) {
                connect.close();
            }
        }
    }
    
    // Update the password for a user
    public boolean updatePassword(String username, String email, String newPassword) throws SQLException {
        String updateData = "UPDATE Users SET password = '" + newPassword + "' WHERE username = '" + username + "' AND email = '" + email + "'";
        int rowsAffected = 0;

        try {
            connect = DBConnection.connect();
            Statement stmt = connect.createStatement();
            rowsAffected = stmt.executeUpdate(updateData);
            
            
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (connect != null) {
                connect.close();
            }
        }

        return rowsAffected > 0; // Return true if the password was updated
    }
}