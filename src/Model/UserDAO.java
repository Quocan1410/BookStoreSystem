// File: Model/UserDAO.java
package Model;

import Utils.DBConnection;
import java.sql.*;

public class UserDAO {
    private static UserDAO instance;
    private static User currentUser;

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "reading_admin";

    private UserDAO() {
        try {
            createUsersTable();
            initializeDefaultAdmin();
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

    private void createUsersTable() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS Users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username VARCHAR(100) NOT NULL UNIQUE,
                password VARCHAR(100) NOT NULL,
                email VARCHAR(100),
                firstName VARCHAR(100),
                lastName VARCHAR(100)
            )
        """;

        try (Connection conn = DBConnection.getUserConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    private void initializeDefaultAdmin() throws SQLException {
        if (!isUserExists(ADMIN_USERNAME)) {
            String sql = "INSERT INTO Users (username, password) VALUES (?, ?)";
            try (Connection conn = DBConnection.getUserConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, ADMIN_USERNAME);
                pstmt.setString(2, ADMIN_PASSWORD);
                pstmt.executeUpdate();
                System.out.println("Default admin account created");
            }
        }
    }

    public boolean isUserExists(String username) throws SQLException {
        String sql = "SELECT username FROM Users WHERE username = ?";
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean validateLogin(String username, String password) throws SQLException {
        String sql = "SELECT * FROM Users WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                boolean valid = rs.next();
                if (valid) {
                    currentUser = new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        null, null, null
                    );
                }
                return valid;
            }
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM Users WHERE username = ?";
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("firstName"),
                        rs.getString("lastName")
                    );
                }
                return null;
            }
        }
    }

    public void registerUser(User user) throws SQLException {
        if (isUserExists(user.getUsername())) {
            throw new SQLException("Username already exists");
        }

        String sql = """
            INSERT INTO Users (username, password, email, firstName, lastName)
            VALUES (?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getFirstName());
            pstmt.setString(5, user.getLastName());
            pstmt.executeUpdate();
        }
    }

    public void updateUser(User user) throws SQLException {
        String sql = """
            UPDATE Users 
            SET password = ?, email = ?, firstName = ?, lastName = ?
            WHERE username = ?
        """;
        
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getPassword());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getFirstName());
            pstmt.setString(4, user.getLastName());
            pstmt.setString(5, user.getUsername());
            pstmt.executeUpdate();
        }
    }

    public boolean updatePassword(String username, String email, String newPassword) throws SQLException {
        String sql = "UPDATE Users SET password = ? WHERE username = ? AND email = ?";
        
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            pstmt.setString(3, email);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean checkForgotPassword(String username, String email) throws SQLException {
        String sql = "SELECT username FROM Users WHERE username = ? AND email = ?";
        
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void deleteUser(String username) throws SQLException {
        if (username.equals(ADMIN_USERNAME)) {
            throw new SQLException("Cannot delete admin account");
        }

        String sql = "DELETE FROM Users WHERE username = ?";
        try (Connection conn = DBConnection.getUserConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        }
    }

    public boolean isAdmin(String username) {
        return ADMIN_USERNAME.equals(username);
    }
    
    public int getTotalCustomers() throws SQLException {
        String sql = "SELECT COUNT(DISTINCT username) FROM Users WHERE username != 'admin'";
        try (Connection conn = DBConnection.getUserConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
}