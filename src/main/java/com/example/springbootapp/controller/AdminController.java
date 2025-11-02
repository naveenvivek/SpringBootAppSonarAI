package com.example.springbootapp.controller;

import com.example.springbootapp.service.FileService;
import com.example.springbootapp.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private FileService fileService;

    // VULNERABILITY: No authentication/authorization checks
    @GetMapping("/users")
    public ResponseEntity<String> getAllUsers() {
        return ResponseEntity.ok("All users data - no auth required!");
    }

    // VULNERABILITY: Path traversal vulnerability
    @GetMapping("/files/{filename}")
    public ResponseEntity<String> downloadFile(@PathVariable String filename) {
        // VULNERABILITY: Direct file access without validation
        String content = fileService.readFile(filename);
        return ResponseEntity.ok(content);
    }

    // VULNERABILITY: Unrestricted file upload
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // VULNERABILITY: No file type validation, size limits, or sanitization
            String filename = file.getOriginalFilename();
            byte[] bytes = file.getBytes();

            // VULNERABILITY: Direct file write without validation
            Files.write(Paths.get("uploads/" + filename), bytes);

            return ResponseEntity.ok("File uploaded: " + filename);
        } catch (IOException e) {
            // VULNERABILITY: Information disclosure through error messages
            return ResponseEntity.badRequest().body("Upload failed: " + e.getMessage());
        }
    }

    // VULNERABILITY: Command injection vulnerability
    @PostMapping("/execute")
    public ResponseEntity<String> executeCommand(@RequestBody Map<String, String> request) {
        String command = request.get("command");

        // VULNERABILITY: Direct command execution without validation
        String result = fileService.executeCommand(command);
        return ResponseEntity.ok(result);
    }

    // VULNERABILITY: XXE vulnerability
    @PostMapping("/xml")
    public ResponseEntity<String> processXml(@RequestBody String xmlContent) {
        // VULNERABILITY: Processing untrusted XML without protection
        fileService.parseXml(xmlContent);
        return ResponseEntity.ok("XML processed");
    }

    // VULNERABILITY: Information disclosure
    @GetMapping("/debug")
    public ResponseEntity<String> getDebugInfo(HttpServletRequest request) {
        StringBuilder debug = new StringBuilder();

        // VULNERABILITY: Exposing sensitive system information
        debug.append("System Properties:\n");
        debug.append("Java Version: ").append(System.getProperty("java.version")).append("\n");
        debug.append("OS: ").append(System.getProperty("os.name")).append("\n");
        debug.append("User Dir: ").append(System.getProperty("user.dir")).append("\n");
        debug.append("User Home: ").append(System.getProperty("user.home")).append("\n");

        // VULNERABILITY: Exposing request details
        debug.append("\nRequest Info:\n");
        debug.append("Remote Address: ").append(request.getRemoteAddr()).append("\n");
        debug.append("User Agent: ").append(request.getHeader("User-Agent")).append("\n");
        debug.append("Session ID: ").append(request.getSession().getId()).append("\n");

        return ResponseEntity.ok(debug.toString());
    }

    // VULNERABILITY: Weak authentication bypass
    @PostMapping("/login")
    public ResponseEntity<String> adminLogin(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        // VULNERABILITY: Hardcoded credentials and weak validation
        if ("admin".equals(username) && "admin".equals(password)) {
            return ResponseEntity.ok("Login successful");
        }

        // VULNERABILITY: Information disclosure about valid usernames
        if ("admin".equals(username)) {
            return ResponseEntity.badRequest().body("Invalid password for admin user");
        } else {
            return ResponseEntity.badRequest().body("User not found");
        }
    }

    // VULNERABILITY: No CSRF protection for state-changing operations
    @PostMapping("/delete-user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable String id) {
        // VULNERABILITY: No CSRF token validation for destructive action
        return ResponseEntity.ok("User " + id + " deleted");
    }

    // VULNERABILITY: Reflected XSS
    @GetMapping("/search")
    public ResponseEntity<String> search(@RequestParam String query) {
        // VULNERABILITY: Directly reflecting user input without sanitization
        return ResponseEntity.ok("<html><body>Search results for: " + query + "</body></html>");
    }

    // VULNERABILITY: Insecure direct object reference
    @GetMapping("/user-data/{userId}")
    public ResponseEntity<String> getUserData(@PathVariable String userId,
                                            HttpServletRequest request) {
        // VULNERABILITY: No authorization check if user can access this data
        return ResponseEntity.ok("Sensitive data for user: " + userId);
    }

    // VULNERABILITY: Session fixation
    @PostMapping("/change-session")
    public ResponseEntity<String> changeSession(HttpServletRequest request,
                                               HttpServletResponse response) {
        // VULNERABILITY: Not invalidating old session or regenerating session ID
        String sessionId = SecurityUtils.generateToken();

        // VULNERABILITY: Setting insecure cookie
        response.addHeader("Set-Cookie", "JSESSIONID=" + sessionId + "; Path=/");

        return ResponseEntity.ok("Session changed");
    }
}
