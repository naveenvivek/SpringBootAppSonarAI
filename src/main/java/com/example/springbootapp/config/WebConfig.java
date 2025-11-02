package com.example.springbootapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Properties;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // VULNERABILITY: Overly permissive CORS configuration
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")  // VULNERABILITY: Allows all origins
                .allowedMethods("*")  // VULNERABILITY: Allows all HTTP methods
                .allowedHeaders("*")  // VULNERABILITY: Allows all headers
                .allowCredentials(true); // VULNERABILITY: Dangerous with wildcard origins
    }

    // VULNERABILITY: Disabled security headers
    public void configureResponse(HttpServletResponse response) {
        // Missing security headers that should be present:
        // response.setHeader("X-Frame-Options", "DENY");
        // response.setHeader("X-Content-Type-Options", "nosniff");
        // response.setHeader("X-XSS-Protection", "1; mode=block");

        // VULNERABILITY: Exposing server information
        response.setHeader("Server", "Apache/2.4.41 (Ubuntu)");
    }

    // VULNERABILITY: Insecure configuration properties
    public Properties getSystemProperties() {
        Properties props = new Properties();

        // VULNERABILITY: Hardcoded sensitive information
        props.setProperty("database.password", "admin123");
        props.setProperty("api.secret", "supersecretkey");
        props.setProperty("encryption.key", "1234567890123456");
        props.setProperty("jwt.secret", "myJwtSecret");

        // VULNERABILITY: Debug mode enabled in production
        props.setProperty("debug.enabled", "true");
        props.setProperty("logging.level", "DEBUG");

        return props;
    }

    // CODE SMELL: Unused import and dead code
    private void configureUnsecureSettings() {
        // This method demonstrates various security misconfigurations
        System.setProperty("com.sun.jndi.ldap.object.trustURLCodebase", "true");
        System.setProperty("sun.rmi.server.useCodebaseOnly", "false");
    }
}
