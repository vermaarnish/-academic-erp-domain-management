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

The Student Domain Management System is a full-stack web application
developed as part of the Academic Enterprise Resource Planning (ERP)
system.

The application enables administrative employees to manage academic
domains, including their programme, batch, intake capacity and
qualification requirements. It also allows administrators to view
students enrolled in a particular academic domain.

The system implements Google OAuth 2.0 authentication, Role-Based
Access Control (RBAC), input validation, database integrity constraints
and centralized exception handling.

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

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, HTML, CSS, Vite |
| Backend | Java 21, Spring Boot |
| Authentication | Google OAuth 2.0, OpenID Connect |
| Security | Spring Security |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Build Tools | Maven, npm |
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

The application follows a layered architecture to maintain separation
of concerns.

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

The role of an authenticated employee is determined using the
department associated with that employee in the database.

Employees belonging to the Admin department receive administrative
privileges. Other registered employees receive Normal User privileges.

Unregistered users are denied access.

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

4. Domain capacity cannot be reduced below the number of enrolled
   students.

5. A domain containing enrolled students cannot be deleted.

6. Only administrative employees can create, update or delete domains.

7. Only administrative employees can view enrolled student information.

8. Users must be registered employees to access the application.

## Exception Handling

The application uses centralized exception handling to return
appropriate HTTP status codes.

| Status Code | Description |
|---|---|
| 200 OK | Successful request |
| 400 Bad Request | Invalid input or validation failure |
| 401 Unauthorized | Authentication required |
| 403 Forbidden | Insufficient access privileges |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate data or business rule violation |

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
│   └── screenshot/
│
├── .gitignore
└── README.md
```

## Installation and Setup

### Prerequisites

- Java Development Kit 21
- Node.js and npm
- MySQL Server
- Git
- Google Cloud OAuth credentials
- IntelliJ IDEA or another Java IDE

### 1. Clone the Repository

Clone this repository using the URL available under the
Code button on GitHub.

```bash
git clone <repository-url>
cd academic-erp-domain-management
```

### 2. Database Configuration

Start the MySQL server and execute the following SQL scripts
on a fresh database in the specified order:

1. `database/create_tables.sql`
2. `database/alter_tables.sql`
3. `database/insert_data.sql`

The database name is:

```text
academic_erp
```

The sample employee records contain placeholder email addresses.

Update these email addresses locally using the Google accounts
intended for Admin and Normal User authentication.

Do not execute the initialization scripts repeatedly on an
already initialized database.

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

If the OAuth application is in testing mode, register the
required Google accounts as test users.

### 4. Configure Environment Variables

Configure the following environment variables in the local
IntelliJ Run Configuration:

| Variable | Description |
|---|---|
| DB_PASSWORD | Local MySQL database password |
| GOOGLE_CLIENT_ID | Google OAuth Client ID |
| GOOGLE_CLIENT_SECRET | Google OAuth Client Secret |

Verify that the datasource URL and username in the backend
configuration match the local MySQL installation.

Actual passwords and OAuth credentials are intentionally
excluded from this repository.

### 5. Run the Backend

Open the backend folder in IntelliJ IDEA.

Configure the required environment variables and run:

```text
ErpApplication.java
```

Alternatively, after setting the required environment variables
in the terminal, run the following on Windows:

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

The Vite development proxy forwards API requests to the
Spring Boot backend.

Ensure that MySQL, Spring Boot and React are running
simultaneously.

## Testing Scenarios

The following scenarios can be used to verify the application:

| Test Scenario | Expected Result |
|---|---|
| Admin login | Administrative dashboard displayed |
| Normal User login | Read-only access to domains |
| Unregistered user login | Access denied |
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

Sensitive credentials and local IDE configurations are excluded
from version control.

## Database Design Report

The database design report covers:

1. Conceptual Design using UML Class Diagram.
2. Logical Design using Object-Relational Mapping.
3. Implementation Design using SQL scripts.

The final Database Design Report PDF will be added to the
report directory.

## Conclusion

The Academic ERP Student Domain Management System provides
a structured and secure solution for managing academic domains
and their associated students.

The project demonstrates full-stack application development,
REST API design, relational database management, authentication,
authorization, validation and exception handling using
React, Spring Boot and MySQL.

## Author

**Arnish Verma**

- Roll Number: MT2026013
- M.Tech Computer Science and Engineering
- IIIT Bangalore
- CSE513B – Enterprise Software Development

Developed as an individual academic mini project.
