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

    // VULNERABILITY: SQL Injection through string concatenation
    public List<String> findUsersByName(String name) {
        List<String> users = new ArrayList<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            stmt = conn.createStatement();

            // VULNERABILITY: Direct string concatenation leads to SQL injection
            String sql = "SELECT * FROM users WHERE name = '" + name + "'";
            rs = stmt.executeQuery(sql);

            while (rs.next()) {
                users.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            // VULNERABILITY: Information disclosure through error messages
            throw new RuntimeException("Database error occurred: " + e.getMessage() +
                                     " SQL State: " + e.getSQLState(), e);
        } finally {
            // VULNERABILITY: Resource leak - not all resources properly closed
            try {
                if (rs != null) rs.close();
                // Missing: stmt.close() and conn.close()
            } catch (SQLException e) {
                // Empty catch block - another code smell
            }
        }

        return users;
    }

    // VULNERABILITY: Another SQL injection vulnerability
    public boolean authenticateUser(String username, String password) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            Statement stmt = conn.createStatement();

            // VULNERABILITY: Authentication bypass through SQL injection
            String query = "SELECT COUNT(*) FROM users WHERE username = '" + username +
                          "' AND password = '" + password + "'";

            ResultSet rs = stmt.executeQuery(query);

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Authentication failed: " + e.getMessage());
        }

        return false;
    }

    // VULNERABILITY: Storing passwords in plain text
    public void createUser(String username, String password, String email) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            // VULNERABILITY: Still using string concatenation instead of prepared statements
            String sql = "INSERT INTO users (username, password, email) VALUES ('" +
                        username + "', '" + password + "', '" + email + "')";

            Statement stmt = conn.createStatement();
            stmt.executeUpdate(sql);

            // VULNERABILITY: No proper resource cleanup
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user", e);
        }
    }

    // BETTER PRACTICE (but still has issues): Using PreparedStatement but with other vulnerabilities
    public void updateUserEmail(int userId, String newEmail) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            // This is better (using PreparedStatement) but still has issues
            String sql = "UPDATE users SET email = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newEmail);
            pstmt.setInt(2, userId);

            int rowsUpdated = pstmt.executeUpdate();

            // VULNERABILITY: Information disclosure
            System.out.println("Updated " + rowsUpdated + " rows for user ID: " + userId);

        } catch (SQLException e) {
            // VULNERABILITY: Detailed error information exposure
            e.printStackTrace();
        } finally {
            // PARTIAL FIX: Some resource cleanup, but could be better with try-with-resources
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // CODE SMELL: Cognitive complexity and multiple responsibilities
    public String getUserData(String userId, String dataType, boolean includePrivate, String format) {
        Connection conn = null;
        StringBuilder result = new StringBuilder();

        try {
            conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);

            if (dataType.equals("personal")) {
                if (includePrivate) {
                    if (format.equals("json")) {
                        // Complex nested logic making the method hard to understand
                        Statement stmt = conn.createStatement();
                        String sql = "SELECT * FROM users WHERE id = '" + userId + "'";
                        ResultSet rs = stmt.executeQuery(sql);

                        if (rs.next()) {
                            result.append("{");
                            result.append("\"name\":\"").append(rs.getString("name")).append("\",");
                            result.append("\"email\":\"").append(rs.getString("email")).append("\",");
                            if (includePrivate) {
                                result.append("\"ssn\":\"").append(rs.getString("ssn")).append("\",");
                                result.append("\"salary\":\"").append(rs.getString("salary")).append("\"");
                            }
                            result.append("}");
                        }
                    } else if (format.equals("xml")) {
                        // More complex logic...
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

        } catch (SQLException e) {
            result.append("Error: ").append(e.getMessage());
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                // Silent failure
            }
        }

        return result.toString();
    }
}
