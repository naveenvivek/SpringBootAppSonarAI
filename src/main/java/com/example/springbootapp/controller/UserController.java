package com.example.springbootapp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    // VULNERABILITY: Hardcoded credentials
    private static final String DB_PASSWORD = "admin123";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/mydb";
    private static final String DB_USER = "root";

    // VULNERABILITY: Using weak random number generator
    private Random random = new Random();

    // GET - Retrieve all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = new ArrayList<>();
        users.add(new User(1L, "John Doe", "john.doe@example.com"));
        users.add(new User(2L, "Jane Smith", "jane.smith@example.com"));
        return ResponseEntity.ok(users);
    }

    // GET - Retrieve user by ID with SQL Injection vulnerability
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        try {
            // VULNERABILITY: SQL Injection - direct string concatenation
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            Statement stmt = conn.createStatement();
            String query = "SELECT * FROM users WHERE id = " + id; // SQL Injection vulnerability
            stmt.executeQuery(query);

            // Simulate returning a user
            User user = new User(Long.parseLong(id), "John Doe", "john.doe@example.com");
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            // VULNERABILITY: Information disclosure through exception details
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }
    }

    // VULNERABILITY: Weak cryptographic algorithm
    @PostMapping("/encrypt")
    public ResponseEntity<String> encryptPassword(@RequestBody String password) {
        try {
            // VULNERABILITY: Using MD5 which is cryptographically broken
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if(hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return ResponseEntity.ok(hexString.toString());
        } catch (NoSuchAlgorithmException e) {
            return ResponseEntity.badRequest().body("Error encrypting password");
        }
    }

    // VULNERABILITY: Session fixation and insecure random
    @PostMapping("/session")
    public ResponseEntity<String> createSession() {
        // VULNERABILITY: Predictable session ID using weak random
        String sessionId = "session_" + random.nextInt(10000);
        return ResponseEntity.ok(sessionId);
    }

    // POST - Create a new user
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        // In a real application, you would save to a database
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    // PUT - Update an existing user
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        return ResponseEntity.ok(user);
    }

    // DELETE - Delete a user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        return ResponseEntity.noContent().build();
    }

    // Inner class for User model
    static class User {
        private Long id;
        private String name;
        private String email;

        public User() {
        }

        public User(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}

