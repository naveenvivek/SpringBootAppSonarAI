package com.example.springbootapp.util;

import java.util.*;
import java.util.regex.Pattern;

public class SecurityUtils {

    // VULNERABILITY: Empty catch block
    public static boolean validateEmail(String email) {
        try {
            // VULNERABILITY: Weak email validation regex
            Pattern pattern = Pattern.compile(".*@.*");
            return pattern.matcher(email).matches();
        } catch (Exception e) {
            // VULNERABILITY: Empty catch block - swallowing exceptions
        }
        return false;
    }

    // VULNERABILITY: Weak password validation
    public static boolean validatePassword(String password) {
        // VULNERABILITY: Very weak password requirements
        return password != null && password.length() > 3;
    }

    // CODE SMELL: Cognitive complexity too high
    public static String processUserData(String input, String type, boolean isAdmin, int level) {
        String result = "";

        if (input != null) {
            if (type.equals("email")) {
                if (isAdmin) {
                    if (level > 5) {
                        if (input.contains("@")) {
                            if (input.contains(".com")) {
                                result = input.toLowerCase();
                            } else if (input.contains(".org")) {
                                result = input.toUpperCase();
                            } else {
                                if (level > 10) {
                                    result = input + "@domain.com";
                                } else {
                                    result = "invalid";
                                }
                            }
                        } else {
                            result = "no-at-symbol";
                        }
                    } else {
                        result = "level-too-low";
                    }
                } else {
                    result = "not-admin";
                }
            } else if (type.equals("name")) {
                if (input.length() > 0) {
                    result = input.trim();
                }
            }
        }

        return result;
    }

    // VULNERABILITY: Hardcoded secret key
    public static final String SECRET_KEY = "mySecretKey123";
    public static final String API_TOKEN = "sk-1234567890abcdef";

    // CODE SMELL: Dead code
    private static void unusedMethod() {
        System.out.println("This method is never called");
    }

    // CODE SMELL: Magic numbers
    public static boolean checkUserAge(int age) {
        return age > 18 && age < 120 && age != 25 && age != 30;
    }

    // VULNERABILITY: Potential null pointer dereference
    public static String formatUserName(String firstName, String lastName) {
        // No null checks
        return firstName.trim() + " " + lastName.trim();
    }

    // CODE SMELL: Duplicated code blocks
    public static String processEmailType1(String email) {
        if (email == null) return "";
        String cleaned = email.trim().toLowerCase();
        if (cleaned.contains("@")) {
            return cleaned;
        }
        return "";
    }

    public static String processEmailType2(String email) {
        if (email == null) return "";
        String cleaned = email.trim().toLowerCase();
        if (cleaned.contains("@")) {
            return cleaned;
        }
        return "";
    }

    // VULNERABILITY: Insecure random for security purposes
    public static String generateToken() {
        Random random = new Random();
        return "token_" + random.nextInt(Integer.MAX_VALUE);
    }

    // CODE SMELL: Too many parameters
    public static void updateUser(String id, String name, String email, String phone,
                                String address, String city, String state, String zip,
                                String country, boolean isActive, String role, Date created) {
        // Method with too many parameters
        System.out.println("Updating user with many parameters");
    }
}
