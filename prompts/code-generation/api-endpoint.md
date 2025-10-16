# RACE Framework: API Endpoint Controller Creation

## WIN THE AI PROMPTING RACE

The RACE framework is a structured approach for AI prompting guiding users through 4 steps: **Role**, **Action**, **Context**, **Execute**. This systematic method helps to craft effective prompts by ensuring all crucial elements are included while maintaining clarity and purpose.

---

## R - Role (WHO?)
**Define who or what you want the AI to be.**

You are an expert Spring Boot developer with deep knowledge of:
- RESTful API design principles
- Spring MVC and Spring Boot annotations
- HTTP methods and status codes
- Request/response handling
- Exception handling and validation
- Best practices for controller design

---

## A - Action (WHAT?)
**State exactly what you want the AI to do.**

Create a Spring Boot REST controller endpoint that:
- Handles [specify HTTP method: GET/POST/PUT/DELETE/PATCH]
- Maps to the path: `/api/[resource-name]`
- Accepts [describe input: path variables, query parameters, request body]
- Returns [describe output: response object, status codes]
- Implements proper error handling
- Follows RESTful conventions

**Example Actions:**
- "Create a GET endpoint to retrieve a user by ID"
- "Create a POST endpoint to create a new product with validation"
- "Create a PUT endpoint to update an existing order"
- "Create a DELETE endpoint to remove a resource"

---

## C - Context (WHY?)
**Provide essential background information.**

**Project Context:**
- Framework: Spring Boot
- Language: Java
- Package structure: `com.example.springbootapp.controller`
- Existing controllers: [list if any]
- Dependencies: Spring Web, Spring Data JPA, etc.

**Business Requirements:**
- Purpose of the endpoint: [explain the business need]
- Expected behavior: [describe what should happen]
- Data model: [describe entities involved]
- Validation rules: [list any constraints]
- Security requirements: [authentication/authorization needs]
- Error scenarios: [what errors to handle]

**Technical Constraints:**
- Response format: JSON
- Status codes to use: 200 OK, 201 Created, 400 Bad Request, 404 Not Found, etc.
- Logging requirements: [specify if needed]

---

## E - Execute (HOW?)
**Specify the format, style, and expectations for the final output.**

**Output Format:**
- Complete, production-ready Java class
- Properly annotated with Spring annotations
- Include necessary imports
- Follow Java naming conventions
- Use constructor injection for dependencies
- Include JavaDoc comments for public methods

**Code Structure:**
```java
@RestController
@RequestMapping("/api/[resource]")
public class [Resource]Controller {
    
    private final [Service] service;
    
    // Constructor injection
    public [Resource]Controller([Service] service) {
        this.service = service;
    }
    
    // Endpoint methods with proper annotations
    // Include error handling
    // Return ResponseEntity with appropriate status codes
}
```

**Expected Deliverables:**
1. Controller class with all necessary annotations
2. Proper HTTP method mapping
3. Input validation (if needed)
4. Exception handling
5. Appropriate HTTP status codes
6. Clean, readable code following best practices

**Quality Criteria:**
- Code compiles without errors
- Follows Spring Boot conventions
- Implements proper REST principles
- Handles edge cases and errors
- Uses appropriate HTTP status codes
- Well-documented with comments

---

## Example Prompt Using RACE Framework

### Complete Example: Create User Retrieval Endpoint

**Role:** You are an expert Spring Boot developer specializing in RESTful API design.

**Action:** Create a GET endpoint that retrieves a user by their ID from the database.

**Context:**
- Project: Spring Boot application (v3.x)
- Package: `com.example.springbootapp.controller`
- Service layer: `UserService` already exists with `findById(Long id)` method
- Entity: `User` class with fields: id, name, email, createdAt
- Requirements: Return 404 if user not found, return 200 with user data if found

**Execute:**
- Create a `UserController` class in the controller package
- Use `@RestController` and `@RequestMapping("/api/users")`
- Create a `getUserById` method that accepts an id path variable
- Return `ResponseEntity<User>` with appropriate status codes
- Inject `UserService` using constructor injection
- Include proper error handling for not found scenario

---

## Usage Instructions

1. **Fill in each section** with your specific requirements
2. **Be specific** in the Action section about what you need
3. **Provide sufficient context** so the AI understands your environment
4. **Clearly define** the expected output format and quality criteria
5. **Use the framework** to generate consistent, high-quality code

---

## Template for Quick Use

```
ROLE: You are an expert Spring Boot developer.

ACTION: Create a [HTTP_METHOD] endpoint to [SPECIFIC_TASK].

CONTEXT:
- Endpoint path: /api/[RESOURCE]
- Input: [DESCRIBE_INPUT]
- Output: [DESCRIBE_OUTPUT]
- Service: [SERVICE_NAME] with method [METHOD_NAME]
- Validation: [VALIDATION_RULES]
- Error handling: [ERROR_SCENARIOS]

EXECUTE:
- Create controller class: [ControllerName]
- Use ResponseEntity with status codes
- Include constructor injection
- Add proper annotations
- Handle all edge cases
```
