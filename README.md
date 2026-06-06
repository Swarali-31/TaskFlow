# TaskFlow – Event Driven Workflow Engine

A Spring Boot-based workflow engine that executes dynamic, configurable task pipelines triggered by business events. Built with Hibernate/JPA for state management and auditability.

## Features

- **Event-driven execution** – Business events trigger matching workflows automatically
- **Configurable pipelines** – Define multi-step sequential task chains via REST API or admin UI
- **Web dashboard** – Login, trigger events, view activity, manage workflows and users
- **Role-based access** – Admin vs User permissions with session authentication
- **Execution tracking** – Full audit trail of workflow and task executions
- **Pluggable task types** – HTTP requests, validation, data transformation, notifications, logging, delays
- **Retry support** – Per-task and per-workflow retry configuration
- **Dual database support** – H2 (dev) and MySQL (production)

## Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Security (session auth)
- Spring Data JPA / Hibernate
- MySQL / H2
- Maven

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+

### Run (Windows)

```powershell
.\start.ps1
```

Or manually:

```bash
mvn spring-boot:run
```

Open **http://localhost:8080** and sign in with a demo account:

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |

### Roles

| Role | Can do |
|------|--------|
| **Admin** | Create/edit/delete workflows, manage users, retry failed executions, view all activity |
| **User** | Trigger events on active workflows, view own events and executions |

The app starts on `http://localhost:8080` with an in-memory H2 database. H2 console: `http://localhost:8080/h2-console`

### Run with MySQL

1. Start MySQL and create a database (or let the app create it)
2. Update credentials in `application.yml` under the `mysql` profile
3. Run:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

## API Reference

All `/api/**` endpoints (except login) require an authenticated session. Use the web UI or log in via `POST /api/auth/login`, then send requests with the session cookie.

### Auth

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/auth/login` | Sign in | Public |
| GET | `/api/auth/me` | Current user | Authenticated |
| POST | `/api/auth/logout` | Sign out | Authenticated |

### Users

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/users` | List users | Admin |
| POST | `/api/users` | Create user | Admin |
| PATCH | `/api/users/{id}/enabled` | Enable/disable user | Admin |
| DELETE | `/api/users/{id}` | Delete user | Admin |

### Workflows

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/workflows` | Create a workflow with tasks | Admin |
| PUT | `/api/workflows/{id}` | Update workflow | Admin |
| GET | `/api/workflows` | List workflows (all for admin, active only for users) | Authenticated |
| GET | `/api/workflows/{id}` | Get workflow by ID | Authenticated |
| GET | `/api/workflows/event-type/{type}` | Get workflows for event type | Authenticated |
| PATCH | `/api/workflows/{id}/status?status=ACTIVE` | Update workflow status | Admin |
| DELETE | `/api/workflows/{id}` | Delete workflow | Admin |

### Events

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| POST | `/api/events` | Process a business event | Authenticated |
| GET | `/api/events` | List events (own events for users) | Authenticated |
| GET | `/api/events/{id}` | Get event with execution summaries | Authenticated |

### Executions

| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| GET | `/api/executions` | List executions (own for users) | Authenticated |
| GET | `/api/executions/{id}` | Get execution with task details | Authenticated |
| GET | `/api/executions/workflow/{workflowId}` | Executions for a workflow | Authenticated |
| GET | `/api/executions/status/{status}` | Filter by status | Authenticated |
| POST | `/api/executions/{id}/retry` | Retry a failed execution | Admin |

## Example Usage

### 1. Trigger a payment event (uses seeded workflow)

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -c cookies.txt \
  -d '{"username":"admin","password":"admin123"}'

curl -X POST http://localhost:8080/api/events \
  -b cookies.txt \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "PAYMENT_RECEIVED",
    "correlationId": "payment-001",
    "payload": "{\"paymentId\":\"PAY-001\",\"accountId\":\"ACC-42\",\"amount\":149.99}"
  }'
```

### 2. Create a custom workflow

```bash
curl -X POST http://localhost:8080/api/workflows \
  -b cookies.txt \
  -H "Content-Type: application/json" \
  -d '{
    "name": "invoice-processing",
    "description": "Validate and notify on submitted invoices",
    "eventType": "INVOICE_SUBMITTED",
    "tasks": [
      {
        "stepOrder": 1,
        "name": "Validate Invoice",
        "taskType": "VALIDATE_PAYLOAD",
        "taskConfig": "{\"requiredFields\":[\"invoiceId\",\"amount\"]}"
      },
      {
        "stepOrder": 2,
        "name": "Send Confirmation",
        "taskType": "SEND_NOTIFICATION",
        "taskConfig": "{\"channel\":\"email\",\"subject\":\"Invoice Received\"}"
      }
    ]
  }'
```

### 3. Check execution status

```bash
curl http://localhost:8080/api/executions/1
```

## Task Types

| Type | Description | Config Example |
|------|-------------|----------------|
| `VALIDATE_PAYLOAD` | Validate required JSON fields | `{"requiredFields":["field1","field2"]}` |
| `LOG_MESSAGE` | Log a message | `{"message":"Processing started"}` |
| `TRANSFORM_DATA` | Enrich/transform context data | `{"addFields":{"key":"value"}}` |
| `SEND_NOTIFICATION` | Simulate notification dispatch | `{"channel":"email","recipient":"user@example.com"}` |
| `HTTP_REQUEST` | Call external HTTP endpoint | `{"url":"https://api.example.com","method":"POST"}` |
| `DELAY` | Pause execution | `{"delayMs":2000}` |

## Project Structure

```
src/main/java/com/taskflow/
├── config/          # Security, seed data
├── controller/      # REST API endpoints
├── dto/             # Request/response objects
├── engine/          # Workflow engine and task executors
├── exception/       # Global error handling
├── model/           # JPA entities and enums
├── repository/      # Spring Data repositories
├── security/        # Auth helpers and user details
└── service/         # Business logic layer
```

## Run Tests

```bash
mvn test
```

## License

MIT
