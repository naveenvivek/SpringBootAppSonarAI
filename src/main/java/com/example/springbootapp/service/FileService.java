package com.example.springbootapp.service;

import org.springframework.stereotype.Service;
import java.io.*;
import java.util.logging.Logger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

@Service
public class FileService {

    private static final Logger logger = Logger.getLogger(FileService.class.getName());

    // VULNERABILITY: Path traversal vulnerability
    public String readFile(String filename) {
        try {
            // VULNERABILITY: No validation of file path - allows path traversal
            String filepath = "uploads/" + filename;
            return new String(Files.readAllBytes(Paths.get(filepath)));
        } catch (IOException e) {
            // VULNERABILITY: Information disclosure in logs
            logger.severe("Failed to read file: " + filename + " - " + e.getMessage());
            return null;
        }
    }

    // VULNERABILITY: Deserialization of untrusted data
    public Object deserializeObject(byte[] data) {
        try {
            ByteArrayInputStream bis = new ByteArrayInputStream(data);
            ObjectInputStream ois = new ObjectInputStream(bis);
            // VULNERABILITY: Deserializing untrusted data without validation
            return ois.readObject();
        } catch (Exception e) {
            throw new RuntimeException("Deserialization failed", e);
        }
    }

    // VULNERABILITY: Command injection
    public String executeCommand(String command) {
        try {
            // VULNERABILITY: Direct execution of user input without sanitization
            Process process = Runtime.getRuntime().exec(command);
            Scanner scanner = new Scanner(process.getInputStream());
            StringBuilder output = new StringBuilder();
            while (scanner.hasNextLine()) {
                output.append(scanner.nextLine()).append("\n");
            }
            scanner.close();
            return output.toString();
        } catch (IOException e) {
            return "Command execution failed";
        }
    }

    // VULNERABILITY: XXE (XML External Entity) vulnerability
    public void parseXml(String xmlContent) {
        try {
            // VULNERABILITY: XML parser without disabling external entities
            javax.xml.parsers.DocumentBuilderFactory factory =
                javax.xml.parsers.DocumentBuilderFactory.newInstance();
            // Missing: factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
            ByteArrayInputStream input = new ByteArrayInputStream(xmlContent.getBytes());
            builder.parse(input);
        } catch (Exception e) {
            logger.warning("XML parsing failed: " + e.getMessage());
        }
    }

    // VULNERABILITY: Resource leak - streams not properly closed
    public String readFileUnsafe(String filename) {
        try {
            FileInputStream fis = new FileInputStream(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            // VULNERABILITY: Streams not closed in finally block or try-with-resources
            return content.toString();
        } catch (IOException e) {
            return null;
        }
    }
}
