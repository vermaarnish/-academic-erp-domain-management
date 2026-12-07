
# Academic ERP – Student Domain Management System

## Project Information

| Field | Details |
|---|---|
| Institute | International Institute of Information Technology Bangalore |
| Course | CSE513B – Enterprise Software Development |
| Student | Arnish Verma |
| Roll Number | MT2026013 |
| Programme | M.Tech Computer Science and Engineering |
| Use Case | 5.1 – Student Domain CRUD |
| Project Type | Individual Mini Project |

## Overview

The Student Domain Management System is a full-stack web application developed as part of the Academic Enterprise Resource Planning (ERP) system.

The application enables administrative employees to manage academic domains, including their programme, batch, intake capacity and qualification requirements. It also allows administrators to view students enrolled in a particular academic domain.

The system implements Google OAuth 2.0 authentication, Role-Based Access Control (RBAC), input validation, database integrity constraints and centralized exception handling.

## Features

- Google OAuth 2.0 authentication
- Role-Based Access Control
- Create new academic domains
- View existing academic domains
- Update domain information
- Delete eligible academic domains
- View students enrolled in a domain
- Search domains by programme and batch
- Dashboard displaying domain and student statistics
- Automatic calculation of available seats
- Duplicate domain prevention
- Capacity validation
- Restricted deletion of domains containing students
- Centralized exception handling
- CSRF protection
- Secure logout
- User-friendly authentication error messages for unauthorized login attempts
- Automated backend integration testing (22 tests passed)

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, HTML, CSS, Vite |
| Backend | Java (17 compilation target), Spring Boot |
| Authentication | Google OAuth 2.0, OpenID Connect |
| Security | Spring Security |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Build Tools | Maven, npm |
| Testing | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test |
| Version Control | Git, GitHub |
| Development Tools | IntelliJ IDEA, VS Code, DBeaver |

## System Architecture

```mermaid
flowchart TD
    U[User] --> F[React Frontend]
    F --> S[Spring Security]
    S <--> G[Google OAuth]
    S --> C[REST Controller]
    C --> SL[Service Layer]
    SL --> R[Repository Layer]
    R --> DB[(MySQL Database)]
```

The application follows a layered architecture to maintain separation of concerns.

- Controller Layer: Handles HTTP requests and responses.
- Service Layer: Implements business logic and validations.
- Repository Layer: Performs database operations.
- Entity Layer: Represents database tables using JPA.
- DTO Layer: Transfers data between frontend and backend.
- Security Layer: Handles authentication and authorization.
- Exception Layer: Provides meaningful error responses.

## Role-Based Access Control

The system supports two types of users.

| Functionality | Admin | Normal User |
|---|:---:|:---:|
| Google Login | Yes | Yes |
| View Dashboard | Yes | Yes |
| View Domains | Yes | Yes |
| Search Domains | Yes | Yes |
| Create Domain | Yes | No |
| Update Domain | Yes | No |
| Delete Domain | Yes | No |
| View Enrolled Students | Yes | No |
| Logout | Yes | Yes |

The role of an authenticated employee is determined using the department associated with that employee in the database.

Employees belonging to the Admin department receive administrative privileges. Other registered employees receive Normal User privileges.

Unregistered users are denied access and redirected to the login page with an appropriate authentication error message.

## Database Design

The database consists of four relevant tables:

| Table | Description |
|---|---|
| domains | Stores academic domain information |
| students | Stores student information and domain associations |
| departments | Stores department information |
| employees | Stores employee information and department associations |

### Entity Relationships

```mermaid
erDiagram
    DOMAINS ||--o{ STUDENTS : contains
    DEPARTMENTS ||--o{ EMPLOYEES : contains

    DOMAINS {
        bigint domain_id PK
        varchar program
        int batch
        int capacity
        varchar qualification
    }

    STUDENTS {
        bigint student_id PK
        varchar roll_number UK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar photograph_path
        decimal cgpa
        int total_credits
        int graduation_year
        bigint domain FK
    }

    DEPARTMENTS {
        bigint department_id PK
        varchar name UK
        int capacity
    }

    EMPLOYEES {
        bigint employee_id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar title
        varchar photograph_path
        bigint department FK
    }
```

### Database Constraints

- Primary key constraints for all entities.
- Foreign key constraints for student-domain associations.
- Foreign key constraints for employee-department associations.
- Unique programme and batch combination.
- Unique employee and student email addresses.
- Unique student roll numbers.
- Unique department names.
- Positive domain and department capacities.
- CGPA restricted between 0 and 10.
- Non-negative total credits.
- Restricted deletion of referenced domains and departments.

## REST API Endpoints

### Domain Management

| HTTP Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/domains` | Retrieve all domains | Admin, User |
| GET | `/api/domains/{id}` | Retrieve a specific domain | Admin, User |
| POST | `/api/domains` | Create a domain | Admin |
| PUT | `/api/domains/{id}` | Update a domain | Admin |
| DELETE | `/api/domains/{id}` | Delete a domain | Admin |
| GET | `/api/domains/{id}/students` | Retrieve enrolled students | Admin |

### Authentication

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/oauth2/authorization/google` | Initiate Google login |
| GET | `/api/auth/me` | Retrieve authenticated user details |
| GET | `/api/auth/csrf` | Retrieve CSRF token |
| POST | `/logout` | Terminate authenticated session |

## Business Rules

1. A domain must have a valid programme, batch, capacity and qualification.
2. Two domains cannot have the same programme and batch combination.
3. Domain capacity must be greater than zero.
4. Domain capacity cannot be reduced below the number of enrolled students.
5. A domain containing enrolled students cannot be deleted.
6. Only administrative employees can create, update or delete domains.
7. Only administrative employees can view enrolled student information.
8. Users must be registered employees to access the application.

## Exception Handling

The application uses centralized exception handling to return appropriate HTTP status codes.

| Status Code | Description |
|---|---|
| 200 OK | Successful request |
| 400 Bad Request | Invalid input or validation failure |
| 401 Unauthorized | Authentication required |
| 403 Forbidden | Insufficient access privileges |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate data or business rule violation |

Unauthorized Google login attempts are handled by displaying a meaningful authentication error message on the frontend login page.

## Application Screenshots

### 1. Google Login Page

![Google Login Page](report/screenshot/Google%20login%20page.png)

### 2. Admin Dashboard

![Admin Dashboard](report/screenshot/Admin%20dashboard.png)

### 3. Add Domain Form

![Add Domain Form](report/screenshot/Add%20Domain%20form.png)

### 4. Enrolled Students

![Enrolled Students](report/screenshot/Enrolled%20student.png)

## Project Structure

```text
academic-erp-domain-management/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/academic/erp/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   ├── service/
│   │   │   │   └── ErpApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   │       └── java/com/academic/erp/
│   │           ├── DomainIntegrationTest.java
│   │           └── ErpApplicationTests.java
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── App.jsx
│   │   ├── App.css
│   │   ├── api.js
│   │   ├── index.css
│   │   └── main.jsx
│   ├── package.json
│   └── vite.config.js
│
├── database/
│   ├── create_tables.sql
│   ├── alter_tables.sql
│   └── insert_data.sql
│
├── report/
│   ├── screenshot/
│   └── Project report (PDF)
│
├── .gitignore
└── README.md
```

## Installation and Setup

### Prerequisites

- JDK 21 (recommended; Maven compilation target is Java 17)
- Node.js and npm
- MySQL Server
- Git
- Google Cloud OAuth credentials
- IntelliJ IDEA or another Java IDE

### 1. Clone the Repository

```bash
git clone https://github.com/vermaarnish/-academic-erp-domain-management.git academic-erp-domain-management

cd academic-erp-domain-management
```

### 2. Database Configuration

Start the MySQL server and execute the following SQL scripts on a fresh database in the specified order:

1. `database/create_tables.sql`
2. `database/alter_tables.sql`
3. `database/insert_data.sql`

The database name is:

```text
academic_erp
```

The sample employee records contain placeholder email addresses.

Update these email addresses locally using the Google accounts intended for Admin and Normal User authentication.

Do not execute the initialization scripts repeatedly on an already initialized database.

### 3. Google OAuth Configuration

Create an OAuth 2.0 Web Application client using Google Cloud Console.

Configure the following authorized redirect URI:

```text
http://localhost:8080/login/oauth2/code/google
```

Configure the following OAuth scopes:

- openid
- profile
- email

If the OAuth application is in testing mode, register the required Google accounts as test users.

### 4. Configure Environment Variables

Configure the following environment variables in the local IntelliJ Run Configuration or in the terminal used to start the backend:

| Variable | Description |
|---|---|
| DB_PASSWORD | Local MySQL database password |
| GOOGLE_CLIENT_ID | Google OAuth Client ID |
| GOOGLE_CLIENT_SECRET | Google OAuth Client Secret |

Verify that the datasource URL and username in the backend configuration match the local MySQL installation.

Keep actual passwords and OAuth credentials outside version control.

For a normal backend launch from Windows PowerShell, enter your actual local credentials at the following prompts:

```powershell
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Enter MySQL password" -AsSecureString)).Password

$env:GOOGLE_CLIENT_ID = Read-Host "Enter Google OAuth client ID"

$env:GOOGLE_CLIENT_SECRET = [System.Net.NetworkCredential]::new("", (Read-Host "Enter Google OAuth client secret" -AsSecureString)).Password
```

Use a fresh terminal for normal application launches, not the terminal configured for automated tests.

### 5. Run the Backend

Open the backend folder in IntelliJ IDEA.

Configure the required environment variables and run:

```text
ErpApplication.java
```

Alternatively, after setting the required environment variables in the terminal, run the following on Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The backend server runs at:

```text
http://localhost:8080
```

### 6. Run the Frontend

Open a separate terminal in the project directory.

```bash
cd frontend
npm install
npm run dev
```

Open the application in a web browser:

```text
http://localhost:5173
```

The Vite development proxy forwards API requests to the Spring Boot backend.

Ensure that MySQL, Spring Boot and React are running simultaneously.

## Testing Scenarios

The following scenarios can be used to verify the application manually:

| Test Scenario | Expected Result |
|---|---|
| Admin login | Administrative dashboard displayed |
| Normal User login | Read-only access to domains |
| Unregistered user login | Authentication error message displayed |
| Create valid domain | Domain created successfully |
| Duplicate programme and batch | Request rejected |
| Invalid capacity | Validation error |
| Update existing domain | Domain updated successfully |
| Reduce capacity below enrollment | Request rejected |
| View enrolled students | Student details displayed to Admin |
| Delete empty domain | Domain deleted successfully |
| Delete populated domain | Request rejected |
| Unauthorized modification | Access denied |
| Logout | Session terminated |

## Automated Backend Testing

The backend includes 22 automated integration tests implemented using JUnit, Spring Boot Test, MockMvc and Spring Security Test.

The test file is located at:

```text
backend/src/test/java/com/academic/erp/DomainIntegrationTest.java
```

The tests were executed against a separate MySQL database (`academic_erp_test`) to isolate testing operations from the original application database.

Google OpenID Connect authentication is simulated using Spring Security's `oidcLogin()` helper. Transactional rollback is configured to prevent permanent changes to test records.

### Test Coverage

| Testing Area | Tests | What Was Verified |
|---|---:|---|
| Authentication and RBAC | 9 | Authentication requirements, user roles and access restrictions |
| CSRF Protection | 1 | Rejection of administrative POST requests without a CSRF token |
| Domain and Student Retrieval | 3 | Domain details, nonexistent domains and empty student lists |
| Domain Creation | 2 | Successful creation, seat calculation and duplicate detection |
| Input Validation | 4 | Blank fields, invalid capacity, missing body and malformed JSON |
| Domain Modification | 1 | Updating domain details and available seats |
| Domain Deletion | 2 | Deleting an empty domain and rejecting nonexistent IDs |
| **Total** | **22** | **All tests passed** |

### Test Results

| Parameter | Observed Result |
|---|---:|
| Tests Executed | 22 |
| Tests Passed | 22 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Success Rate | 100% |
| Total Maven Build Duration | 43.404 seconds |
| Build Status | SUCCESS |

Test execution date: 7 December 2026.

The following result was obtained after executing the automated integration tests:

```text
[INFO] Results:
[INFO]
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
[INFO] Total time: 43.404 s
```

### Running the Automated Tests

#### Step 1: Create a Separate Test Database

Create a new MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS academic_erp_test;
```

Make temporary copies of the following SQL scripts:

- `create_tables.sql`
- `alter_tables.sql`
- `insert_data.sql`

Replace references to `academic_erp` with `academic_erp_test` in the copied scripts and ensure that each script targets the test database.

Execute the scripts in the specified order.

Do not modify the original SQL scripts or repeatedly insert the seed data into an already initialized database.

#### Step 2: Configure Test Environment Variables

Open a new Windows PowerShell terminal in the project root directory.

```powershell
cd backend

$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/academic_erp_test?allowPublicKeyRetrieval=true&useSSL=false"

$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Enter MySQL password" -AsSecureString)).Password

$env:GOOGLE_CLIENT_ID = "test-client-id"

$env:GOOGLE_CLIENT_SECRET = "test-client-secret"
```

The dummy OAuth credentials are used only for simulated authentication during automated testing.

Verify the database URL:

```powershell
echo $env:SPRING_DATASOURCE_URL
```

Ensure that the URL points to `academic_erp_test` instead of the original `academic_erp` database.

#### Step 3: Execute the Automated Tests

```powershell
.\mvnw.cmd "-Dtest=DomainIntegrationTest" test
```

The Maven test runner executes the 22 integration tests and displays the test results.

Close the testing terminal after execution to discard temporary environment variables and prevent them from affecting normal application launches.

### Testing Limitations

Google OpenID Connect authentication is simulated during automated integration testing rather than exercising the live Google OAuth callback or employee-to-role mapping.

Actual administrator login and unauthorized login behaviour were verified separately through the application interface.

Performance testing, load testing and database unavailability testing are outside the scope of the automated test suite.

## Security

The application implements the following security mechanisms:

- Google OAuth 2.0 authentication
- OpenID Connect
- Email-based employee identification
- Department-based role assignment
- Server-side authorization
- Session-based authentication
- CSRF protection
- Input validation
- Database integrity constraints
- Environment variable-based credential management
- Meaningful unauthorized login error handling

Sensitive credentials and local IDE configurations should remain excluded from version control.

## Project Report

The complete mini-project report, including the database design report, is available in the report directory of this repository.

[View Project Report Directory](report/)

The report includes:

- Abstract and Introduction
- Problem Statement and Objectives
- Functional Requirements
- System Architecture and Technology Stack
- Conceptual Database Design
- Logical Design and ORM Mapping
- Database Implementation Scripts
- Frontend and Backend Implementation
- REST API Documentation
- Google OAuth 2.0 Authentication
- Role-Based Access Control
- Automated Testing and Results
- Exception and Validation Results
- Manual and System Verification
- Conclusion and Future Scope

## Future Scope

- Integration with the Student Admission module.
- Advanced filtering, sorting and pagination.
- Administrative interface for managing employee roles and permissions.
- Audit logging for domain creation, modification and deletion.
- Graphical reports and student enrollment analytics.

## Conclusion

The Academic ERP Student Domain Management System provides a structured and secure solution for managing academic domains and their associated students.

The project demonstrates full-stack application development, REST API design, relational database management, authentication, authorization, validation and exception handling using React, Spring Boot and MySQL.

All 22 automated backend integration tests were executed successfully with zero failures, errors or skipped tests, validating the tested CRUD operations, input validation and security restrictions.

## Author

**Arnish Verma**

- Roll Number: MT2026013
- M.Tech Computer Science and Engineering
- IIIT Bangalore
- CSE513B – Enterprise Software Development

Developed as an individual academic mini project.



