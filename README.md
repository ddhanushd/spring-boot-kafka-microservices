# Spring Boot Kafka Microservices

A backend microservices project built using **Spring Boot, Apache Kafka, PostgreSQL, and Docker Compose**.

The project demonstrates event-driven communication between independent microservices using Kafka. Each service has its own database and can run independently in a containerized environment.

## Architecture

The project currently consists of three microservices:

| Service | Port | Responsibility |
|---|---:|---|
| Order-Service | 8081 | Handles order creation and retrieval |
| Notification-Service | 8082 | Consumes order events and processes notifications |
| Payment-Service | 8083 | Consumes order events and processes payments |

### Technology Stack

- Java
- Spring Boot
- Spring Data JPA
- Spring Boot Actuator
- Apache Kafka
- PostgreSQL
- Maven
- Docker
- Docker Compose

## How It Works

1. A client sends an order request to Order-Service.
2. Order-Service saves the order in PostgreSQL.
3. Order-Service publishes an order-created event to Kafka.
4. Payment-Service consumes the event and processes the payment.
5. Notification-Service consumes the event and processes the notification.

Kafka enables asynchronous communication between the services without requiring direct synchronous calls between them.

## Prerequisites

Make sure the following tools are installed:

- Java 25 or a compatible version supported by the project
- Docker Desktop
- Git

Docker Desktop must be running before starting the application.

## Getting Started

### 1. Clone the repository

```powershell
git clone https://github.com/ddhanushd/spring-boot-kafka-microservices.git

cd spring-boot-kafka-microservices
```

### 2. Create Docker volumes

The project uses external named volumes to persist Kafka and PostgreSQL data.

Create them before starting the containers:

```powershell
docker volume create kafka-data

docker volume create postgres-data
```

### 3. Start the application

Run the following command from the project root:

```powershell
docker compose up -d --build
```

This builds and starts:

- Kafka
- PostgreSQL
- Order-Service
- Notification-Service
- Payment-Service

### 4. Check container health

```powershell
docker compose ps
```

All five containers should eventually report `healthy`.

### 5. Stop the application

```powershell
docker compose down
```

**Note:** This command stops and removes containers but preserves the named Docker volumes and their data.

Do not use `docker compose down -v` if you want to preserve your database and Kafka data.

## API Testing

### Order-Service

Base URL:

```text
http://localhost:8081
```

#### Create an order

**POST** `/orders`

Example request body:

```json
{
  "email": "customer@example.com",
  "amount": 2000
}
```

PowerShell example:

```powershell
$body = @{
    email = "customer@example.com"
    amount = 2000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/orders" -Method Post -ContentType "application/json" -Body $body
```

#### Retrieve orders

**GET** `/orders`

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/orders" -Method Get
```

### Health Checks

Each Spring Boot service exposes an Actuator health endpoint.

| Service | Health endpoint |
|---|---|
| Order-Service | http://localhost:8081/actuator/health |
| Notification-Service | http://localhost:8082/actuator/health |
| Payment-Service | http://localhost:8083/actuator/health |

Example:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/actuator/health" -Method Get
```

A healthy service returns:

```json
{
  "status": "UP"
}
```

## Docker Logs

View logs for individual services:

```powershell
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

- API Gateway
- Service Discovery with Eureka
- Centralized Configuration Server
- Saga Pattern
- Transactional Outbox Pattern
- Resilience4j
- Distributed Tracing
- Monitoring and Dashboards
- Swagger / OpenAPI
- Automated Integration Testing

