package Model;

import Utils.DBConnection;

import java.sql.*;

public class UserDAO {
    private static UserDAO instance;
    private static User currentUser;

    private UserDAO() {
        try {
            createUsersTable();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static UserDAO getInstance() {
        if (instance == null) {
            instance = new UserDAO();
        }
        return instance;
    }
    
    public User getCurrentUser() {
        return currentUser; 
    }
    
    public User validateSignIn(String username, String password) throws SQLException {
        String sql = "SELECT username, password, firstName, lastName FROM Users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Set the logged-in user
                    currentUser = new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        null,  // Assume email isn't fetched here
                        rs.getString("firstName"),
                        rs.getString("lastName")
                    );
                    return currentUser;  // Return the user if found
                }
            }
        }
        return null;  // Return null if credentials are invalid
    }

    
    public void createUsersTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS Users (" +
                     "id INTEGER PRIMARY KEY, " +
                     "username varchar(100) NOT NULL, " +
                     "password varchar(100) NOT NULL, " +
                     "email varchar(100) NOT NULL, " +
                     "firstName varchar(100), " +    // Add this line
                     "lastName varchar(100))";       // Add this line
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    public boolean isUsernameTaken(String username) throws SQLException {
        String sql = "SELECT * FROM Users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void registerUser(User user) throws SQLException {
        String sql = "INSERT INTO Users (username, password, email, firstName, lastName) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getFirstName());   // Add First Name
            pstmt.setString(5, user.getLastName());    // Add Last Name
            pstmt.executeUpdate();
        }
    }

    public boolean checkForgotPassword(String username, String email) throws SQLException {
        String sql = "SELECT username, email FROM Users WHERE username = ? AND email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean updatePassword(String username, String email, String newPassword) throws SQLException {
        String sql = "UPDATE Users SET password = ? WHERE username = ? AND email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            pstmt.setString(3, email);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    public void updateUser(User user) throws SQLException {
        String sql = "UPDATE Users SET firstName = ?, lastName = ?, email = ?, password = ? WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getFirstName());
            pstmt.setString(2, user.getLastName());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPassword());
            pstmt.setString(5, user.getUsername());
            pstmt.executeUpdate();
        }
    }
}
