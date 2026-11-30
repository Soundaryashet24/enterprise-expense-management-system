![CI](https://github.com/Soundaryashet24/Enterprise-Expense-Management-System/actions/workflows/ci.yml/badge.svg)
# Enterprise Expense Management System

A Java and Spring Boot backend application designed to manage employee expenses, expense submissions, approval workflows and role-based access control.

The application follows a layered architecture and incorporates REST API development, database management, authentication, automated testing, containerization and continuous integration.

## Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 4 |
| Security | Spring Security, JWT, BCrypt |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Database Migration | Flyway |
| API Documentation | Swagger UI, OpenAPI |
| Testing | JUnit 5, Mockito, MockMvc, H2 |
| Build Tool | Maven |
| Logging | SLF4J, Logback |
| Monitoring | Spring Boot Actuator, Micrometer |
| Containerization | Docker, Docker Compose |
| Continuous Integration | GitHub Actions |
| Version Control | Git, GitHub |

## Key Features

### Employee Management

- Employee information management.
- Employee-specific expense retrieval.
- Request validation and centralized exception handling.
- Role-based access to employee information.

### Expense Management

- Expense submission, retrieval, update and deletion.
- Employee-expense relationship management.
- Expense categorization and date tracking.
- Expense approval and rejection workflows.
- Ownership-based authorization.
- Prevention of unauthorized expense modifications.

### Search and Data Retrieval

- Server-side pagination.
- Dynamic filtering using JPA Specifications.
- Filtering by status, category and employee.
- Configurable sorting.
- Database indexing for selected search fields.

### Authentication and Authorization

- JWT-based stateless authentication.
- BCrypt password encoding.
- Employee and manager roles.
- Method-level and service-level authorization.
- Expense ownership validation.
- Prevention of manager self-approval.

## Application Architecture

The application follows a layered modular monolith architecture.

```text
Client
   |
Spring Security / JWT
   |
Controller Layer
   |
Service Layer
   |
Repository Layer
   |
MySQL Database
```

- Controller layer handles HTTP requests and responses.
- Service layer implements business logic and authorization rules.
- Repository layer manages database operations.
- DTOs separate API contracts from persistence entities.
- Centralized exception handling provides consistent error responses.

## Database Design

The application uses a relational database with a one-to-many relationship between employees and expenses.

```text
Employee (1) -------- (N) Expenses
```

### Employee

- ID
- Name
- Email

### Expenses

- ID
- Amount
- Category
- Description
- Expense date
- Status
- Employee ID

Flyway manages version-controlled database migrations:

- V1: Initial database schema.
- V2: Expense status and date indexes.

Hibernate validates the database schema during application startup.

## Expense Workflow

```text
                  SUBMITTED
                  /       \
             APPROVED    REJECTED
```

Employees and managers can submit their own expenses. Managers can approve or reject submitted expenses belonging to other employees.

Approved and rejected expenses cannot be modified through the normal submission workflow.

## REST API Endpoints

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/login` | Public |
| GET | `/auth/me` | Authenticated |

### Employee Management

| Method | Endpoint | Access |
|---|---|---|
| GET | `/employees` | Manager |
| GET | `/employees/{id}` | Manager |
| GET | `/employees/{id}/expenses` | Owner or manager |

Employee creation, modification and deletion endpoints are currently restricted by the authorization policy.

### Expense Management

| Method | Endpoint | Access |
|---|---|---|
| POST | `/expenses` | Owner |
| GET | `/expenses` | Manager |
| GET | `/expenses/{id}` | Owner or manager |
| PUT | `/expenses/{id}` | Owner of submitted expense |
| DELETE | `/expenses/{id}` | Owner of submitted expense |
| PATCH | `/expenses/{id}/approve` | Manager |
| PATCH | `/expenses/{id}/reject` | Manager |

Approval and rejection are subject to ownership and status restrictions.

### Example Search Request

```http
GET /expenses?status=SUBMITTED&page=0&size=10&sortBy=amount&direction=desc
```

## Getting Started

### Prerequisites

- Docker Desktop or Docker Engine
- Docker Compose
- Git

For running the application directly without Docker:

- Java 21
- Maven
- MySQL

### Clone the Repository

```bash
git clone https://github.com/Soundaryashet24/enterprise-expense-management-system
cd enterprise-expense-management-system
```

### Environment Configuration

Copy `.env.example` to `.env` and configure the required database credentials, JWT secret and demonstration user credentials.

The JWT secret must be a Base64-encoded random key of at least 32 bytes.

Actual credentials must never be committed to version control.

### Run with Docker

```bash
docker compose up --build -d
```

Verify container status:

```bash
docker compose ps
```

View application logs:

```bash
docker compose logs -f app
```

For a fresh database, create demonstration employee records matching the employee and manager IDs configured in `.env`.

### API Documentation

Swagger UI:

`http://localhost:8080/swagger-ui.html`

OpenAPI specification:

`http://localhost:8080/v3/api-docs`

### Production Profile

```bash
docker compose -f compose.yaml -f compose.prod.yaml up --build -d
```

The production profile disables Swagger documentation, reduces logging verbosity and restricts default error details.

### Stop the Application

```bash
docker compose down
```

Database records are preserved using Docker volumes.

## Logging and Monitoring

The application uses SLF4J and Logback for application logging, with console output, file output and log rotation.

Spring Boot Actuator provides application health and runtime monitoring.

| Endpoint | Access |
|---|---|
| `/actuator/health` | Public |
| `/actuator/info` | Manager |
| `/actuator/metrics` | Manager |

## Automated Testing

The project includes unit, controller, integration and security tests using JUnit, Mockito, MockMvc and H2.

Run the complete test suite:

```bash
mvn clean verify
```

The H2 test profile isolates automated tests from the application database.

MySQL-specific migration and persistence behaviour are verified separately using Docker.

## Continuous Integration

GitHub Actions automates:

- Java environment setup.
- Maven dependency caching.
- Application compilation.
- Automated test execution.
- Application packaging.
- Test report generation.
- Docker image build verification.

## Security Considerations

- Environment-based secret management.
- JWT authentication and role-based authorization.
- Ownership-based expense access.
- Non-root application container.
- Private database networking.
- Restricted monitoring endpoints.
- Production-specific application configuration.

## Current Limitations

- Authentication uses demonstration users configured through environment variables.
- User registration and database-backed account management are not implemented.
- Managers cannot approve their own expenses.
- A frontend application is not included.
- Automated cloud deployment is not configured.
- Production-grade auditing, concurrency protection and comprehensive security testing require further development.

## Future Enhancements

- Database-backed user and role management.
- Administrator role.
- Refresh tokens and token revocation.
- Multi-level approval workflows.
- Expense receipt uploads.
- Expense reporting and analytics.
- Email notifications.
- Audit trails.
- MySQL integration testing using Testcontainers.
- Prometheus and Grafana integration.
- Cloud deployment with HTTPS.
- Automated deployment pipeline.

## Author

Software Engineer | Java | Spring Boot | Python | MySQL | Backend Development
