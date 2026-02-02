# Korber Assignment - E-Commerce Microservices

This project implements two microservices for managing inventory and orders in an e-commerce system.

## What's Included

- **Inventory Service** - Manages product stock with expiry dates
- **Order Service** - Processes orders and updates inventory

## Technologies

- Java 17
- Spring Boot 3.2.0
- H2 Database
- Liquibase
- Maven

## Setup

Make sure you have Java 17 and Maven installed.

### Building

```bash
mvn clean install
```

### Running

**Start Inventory Service:**
```bash
cd inventory-service
mvn spring-boot:run
```

**Start Order Service (in another terminal):**
```bash
cd order-service
mvn spring-boot:run
```

## API Endpoints

### Inventory Service (Port 8081)

- GET `/inventory/{productId}` - Get inventory batches
- POST `/inventory/update` - Update inventory  
- GET `/inventory/check/{productId}/{quantity}` - Check availability

### Order Service (Port 8082)

- POST `/order` - Place an order

## Testing APIs

**Get Inventory:**
```bash
curl http://localhost:8081/inventory/1001
```

**Place Order:**
```bash
curl -X POST http://localhost:8082/order \
  -H "Content-Type: application/json" \
  -d '{"productId": 1002, "quantity": 3}'
```

## API Documentation

Swagger UI is available at:
- Inventory: http://localhost:8081/swagger-ui.html
- Order: http://localhost:8082/swagger-ui.html

## Database Console

H2 Console:
- Inventory: http://localhost:8081/h2-console (JDBC URL: `jdbc:h2:mem:inventorydb`)
- Order: http://localhost:8082/h2-console (JDBC URL: `jdbc:h2:mem:orderdb`)

Username: `sa`, Password: (empty)

## Running Tests

```bash
mvn test
```

## Features

- FIFO inventory allocation based on expiry dates
- Factory pattern for extensible inventory handling
- Inter-service communication via REST
- Automatic database initialization with sample data
- Comprehensive unit and integration tests

## Project Structure

```
korber_assign/
├── inventory-service/
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── src/test/
├── order-service/
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── src/test/
└── pom.xml
```

## Notes

- Both services use H2 in-memory database
- Data is loaded automatically on startup
- Services communicate via REST APIs
- Factory pattern is implemented in Inventory Service

---

Created for Korber assessment
