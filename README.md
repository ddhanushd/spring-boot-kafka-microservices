# Spring Boot Kafka Microservices

A backend microservices project built using **Spring Boot, Apache Kafka, PostgreSQL, and Docker Compose**.

The project demonstrates event-driven communication between independent microservices using Kafka. It also includes a Spring Cloud API Gateway that provides a single entry point for accessing the services.

Each service runs independently in a Docker container, with persistent data storage using Docker volumes.

## Architecture

The project consists of four application components:

| Component | Port | Responsibility |
|---|---:|---|
| API-Gateway | 8080 | Single entry point that routes client requests |
| Order-Service | 8081 | Handles order creation and retrieval |
| Notification-Service | 8082 | Consumes order events and processes notifications |
| Payment-Service | 8083 | Consumes order events and processes payments |

Kafka handles asynchronous event communication between services, while PostgreSQL provides persistent data storage.

### Technology Stack

- Java 25
- Spring Boot
- Spring Cloud Gateway (Server Web MVC)
- Spring Data JPA
- Spring Boot Actuator
- Apache Kafka
- PostgreSQL
- Maven
- Docker
- Docker Compose

## How It Works

1. A client sends an order request through the API Gateway.
2. The API Gateway forwards the request to Order-Service.
3. Order-Service saves the order in PostgreSQL.
4. Order-Service publishes an order-created event to Kafka.
5. Payment-Service consumes the event and processes the payment.
6. Notification-Service consumes the event and processes the notification.

Kafka enables asynchronous communication between the services without requiring direct synchronous calls between them.

## API Gateway

The project includes a Spring Cloud Gateway (Server Web MVC) that provides a single entry point for accessing the microservices.

**Gateway Base URL:** `http://localhost:8080`

### Configured Routes

| Gateway Endpoint | Target Service |
|---|---|
| `/orders/**` | Order-Service (`8081`) |
| `/payments/**` | Payment-Service (`8083`) |
| `/notifications/**` | Notification-Service (`8082`) |
| `/notification-health` | Notification-Service Actuator health endpoint |

The notification-health route forwards requests to `/actuator/health` on Notification-Service.

**Note:** Notification-Service currently processes Kafka events and does not expose a business REST controller. The `/notifications/**` route is configured, but business REST operations are not yet implemented.

### Test Gateway Routes

```powershell
# Order-Service
Invoke-RestMethod http://localhost:8080/orders

# Payment-Service
Invoke-RestMethod http://localhost:8080/payments

# Notification-Service health
Invoke-RestMethod http://localhost:8080/notification-health

# API Gateway health
Invoke-RestMethod http://localhost:8080/actuator/health
```

The Gateway uses a separate Docker Spring profile to communicate with services through Docker Compose service names.

## Prerequisites

Make sure the following tools are installed:

- Java 25 or a compatible version supported by the project
- Docker Desktop
- Git

Docker Desktop must be running before starting the application.

## Getting Started

### 1. Clone the Repository

```powershell
git clone https://github.com/ddhanushd/spring-boot-kafka-microservices.git

cd spring-boot-kafka-microservices
```

### 2. Create Docker Volumes

The project uses external named volumes to persist Kafka and PostgreSQL data.

Create them before starting the containers:

```powershell
docker volume create kafka-data

docker volume create postgres-data
```

### 3. Start the Application

Run the following command from the project root:

```powershell
docker compose up -d --build
```

This builds and starts:

- Kafka
- PostgreSQL
- API-Gateway
- Order-Service
- Notification-Service
- Payment-Service

### 4. Check Container Health

```powershell
docker compose ps
```

Kafka, PostgreSQL, and the three microservices have Docker health checks. The API Gateway currently starts without a Docker health check, so verify its application health using its Actuator endpoint:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

A healthy Gateway returns a status of `UP`.

### 5. Stop the Application

```powershell
docker compose down
```

**Note:** This command stops and removes containers but preserves the named Docker volumes and their data.

Do not use `docker compose down -v` if you want to preserve your database and Kafka data.

## API Testing

### Order-Service

Direct Base URL:

`http://localhost:8081`

Gateway Base URL:

`http://localhost:8080`

#### Create an Order

**POST** `/orders`

Example request body:

```json
{
  "email": "customer@example.com",
  "amount": 2000
}
```

PowerShell example through the API Gateway:

```powershell
$body = @{
    email = "customer@example.com"
    amount = 2000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/orders" -Method Post -ContentType "application/json" -Body $body
```

#### Retrieve Orders

**GET** `/orders`

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/orders" -Method Get
```

### Payment-Service

#### Retrieve Payments

**GET** `/payments`

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/payments" -Method Get
```

The Gateway forwards this request to Payment-Service.

## Health Checks

Each Spring Boot application exposes an Actuator health endpoint.

| Component | Health Endpoint |
|---|---|
| API-Gateway | `http://localhost:8080/actuator/health` |
| Order-Service | `http://localhost:8081/actuator/health` |
| Notification-Service | `http://localhost:8082/actuator/health` |
| Payment-Service | `http://localhost:8083/actuator/health` |

Example:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health" -Method Get
```

A healthy application returns a status of `UP`.

## Docker Logs

View logs for individual services:

```powershell
docker compose logs api-gateway

docker compose logs order-service

docker compose logs notification-service

docker compose logs payment-service

docker compose logs kafka

docker compose logs postgres
```

Follow logs continuously:

```powershell
docker compose logs -f
```

## Project Structure

```text
spring-boot-kafka-microservices/
│
├── API-Gateway/
│   ├── src/
│   ├── Dockerfile
│   ├── .dockerignore
│   └── pom.xml
│
├── Order-Service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── Payment-Service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── Notification-Service/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── database/
│   └── init.sql
│
├── docker-compose.yml
└── README.md
```

## Future Enhancements

Planned improvements:

- Service Discovery with Eureka
- Centralized Configuration Server
- Saga Pattern
- Transactional Outbox Pattern
- Resilience4j
- Distributed Tracing
- Monitoring and Dashboards
- Swagger / OpenAPI
- Automated Integration Testing

## Author

**Dhanush Devaraj**

GitHub: https://github.com/ddhanushd
