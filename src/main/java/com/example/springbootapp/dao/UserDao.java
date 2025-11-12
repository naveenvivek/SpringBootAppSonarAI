package com.example.springbootapp.dao;

import org.springframework.stereotype.Repository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UserDao {

    // VULNERABILITY: Hardcoded database credentials
    private static final String DB_URL = "jdbc:mysql://localhost:3306/userdb?useSSL=false";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "password123";

    public List<String> findUsersByName(String name) {
        List<String> users = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM users WHERE name = ?")) {

            pstmt.setString(1, name);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    users.add(rs.getString("name"));
                }
            }

        } catch (SQLException e) {
            // VULNERABILITY: Information disclosure through error messages
            throw new RuntimeException("Database error occurred: " + e.getMessage() +
                    " SQL State: " + e.getSQLState(), e);
        }

        return users;
    }

    public boolean authenticateUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ? AND password = ?")) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Authentication failed: " + e.getMessage());
        }

        return false;
    }

    public void createUser(String username, String password, String email) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO users (username, password, email) VALUES (?, ?, ?)")) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, email);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user", e);
        }
    }

    public void updateUserEmail(int userId, String newEmail) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement("UPDATE users SET email = ? WHERE id = ?")) {

            pstmt.setString(1, newEmail);
            pstmt.setInt(2, userId);

            int rowsUpdated = pstmt.executeUpdate();

            System.out.println("Updated " + rowsUpdated + " rows for user ID: " + userId);

        } catch (SQLException e) {
            // VULNERABILITY: Detailed error information exposure
            throw new RuntimeException("Database error occurred: " + e.getMessage() +
                    " SQL State: " + e.getSQLState(), e);
        }
    }

    public String getUserData(String userId, String dataType, boolean includePrivate, String format) {
        StringBuilder result = new StringBuilder();

        try (Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD)) {
            PreparedStatement pstmt = null;
            ResultSet rs = null;

            try {
                pstmt = conn.prepareStatement("SELECT * FROM users WHERE id = ?");
                pstmt.setString(1, userId);

                rs = pstmt.executeQuery();

                if (rs.next()) {
                    if (dataType.equals("personal")) {
                        if (includePrivate) {
                            if (format.equals("json")) {
                                result.append("{");
                                result.append("\"name\":\"").append(rs.getString("name")).append("\",");
                                result.append("\"email\":\"").append(rs.getString("email")).append("\",");
                                if (includePrivate) {
                                    result.append("\"ssn\":\"").append(rs.getString("ssn")).append("\",");
                                    result.append("\"salary\":\"").append(rs.getString("salary")).append("\"");
                                }
                                result.append("}");
                            } else if (format.equals("xml")) {
                                result.append("<user>");
                                result.append("<name>John Doe</name>");
                                result.append("</user>");
                            }
                        } else {
                            result.append("Access denied for private data");
                        }
                    } else if (dataType.equals("public")) {
                        result.append("Public data for user: ").append(userId);
                    }

                }
            } finally {
                try {
                    if (rs != null) rs.close();
                } catch (SQLException e) {
                    // Ignore
                }
                try {
                    if (pstmt != null) pstmt.close();
                } catch (SQLException e) {
                    // Ignore
                }
            }

        } catch (SQLException e) {
            result.append("Error: ").append(e.getMessage());
        }

        return result.toString();
    }
}