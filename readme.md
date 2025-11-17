# Bet Settlement Service

A distributed bet settlement system built with Spring Boot, utilizing Apache Kafka for event processing and Apache RocketMQ for settlement message handling.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Installation and Setup](#installation-and-setup)
- [API Reference](#api-reference)
- [Troubleshooting](#troubleshooting)

---

## Overview

The Bet Settlement Service is a microservice that demonstrates event-driven architecture for processing and settling bets. The system processes event outcomes and automatically settles related bets based on predefined rules.

### Key Features

- **Event Processing**: Apache Kafka handles event outcome publishing and consumption
- **Settlement Processing**: Apache RocketMQ manages bet settlement message queuing
- **In-Memory Storage**: Fast bet storage and retrieval using in-memory repository
- **RESTful API**: Complete REST API for bet management and event outcome processing
- **Automatic Settlement**: Asynchronous bet settlement based on event outcomes

### Technology Stack

- **Java 18**
- **Spring Boot 3.x**
- **Apache Kafka** - Event streaming platform
- **Apache RocketMQ** - Message queue for settlement processing
- **Docker & Docker Compose** - Container orchestration
- **Maven** - Dependency management and build tool

---

## Architecture

### Workflow

The system follows this settlement workflow:

1. **Bet Placement**
    - Bets are created via REST API or loaded from `bets.json`
    - Each bet contains: `betId`, `eventId`, `userId`, `amount`, `eventMarketId`, `eventWinnerId`

2. **Event Outcome Processing**
    - Event outcome is published via `POST /api/v1/event-outcomes`
    - Kafka Producer publishes the outcome message to Kafka topic
    - Kafka Consumer receives and processes the outcome
    - System queries all bets matching the `eventId`

3. **Settlement Message Creation**
    - For each matching bet, a `SettlementMessage` is created
    - Message contains `betId` and `eventWinnerId`
    - RocketMQ Producer publishes settlement messages

4. **Bet Settlement**
    - RocketMQ Consumer processes settlement messages
    - Bet status is updated: `settled = true`
    - Win/loss determination: `won = (bet.eventWinnerId == outcome.eventWinnerId)`

### Settlement Rules

| Condition | Result |
|-----------|--------|
| `bet.eventWinnerId == outcome.eventWinnerId` | Win (`won = true`) |
| `bet.eventWinnerId != outcome.eventWinnerId` | Loss (`won = false`) |

---

## Prerequisites

Ensure the following software is installed on your system:

- **Java 18** or higher
- **Maven 3.2+**
- **Docker** and **Docker Compose** (latest versions)
- **curl** (for testing APIs)
- **jq** (optional, for JSON formatting)

---

## Installation and Setup

### Step 1: Configure RocketMQ Broker

RocketMQ requires your local machine's IP address for proper networking.

1. Obtain your local IP address:
   ```bash
   ipconfig getifaddr en0
   ```

   Example output: `192.168.1.15`

2. Update the `broker.conf` file in the project root:
   ```properties
   brokerIP1 = <YOUR_LOCAL_IP>
   ```

   Replace `<YOUR_LOCAL_IP>` with your actual IP address (e.g., `192.168.1.15`)

### Step 2: Start Infrastructure Services

Start Kafka, Zookeeper, and RocketMQ using Docker Compose:

```bash
docker-compose up -d
```

Verify all containers are running:

```bash
docker ps
```

Expected containers:
- **Kafka**
- **Zookeeper**
- **RocketMQ NameServer**
- **RocketMQ Broker**

### Step 3: Build and Run the Application

1. Build the project:
   ```bash
   mvn clean install
   ```

2. Start the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```

The application will start at: **http://localhost:8080**

### Step 4: Verify Application Status

Check if the application is running:

```bash
curl http://localhost:8080/actuator/health
```

---

## API Reference

Base URL: **http://localhost:8080**

### 1. Create a Bet

**Endpoint:** `POST /api/v1/bets`

**Description:** Create a new bet for a specific event.

**Request Body:**
```json
{
  "betId": "B0011",
  "eventId": "E1014",
  "userId": "U502",
  "amount": 250.0,
  "eventMarketId": "MKT10",
  "eventWinnerId": "W011"
}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/v1/bets \
  -H 'Content-Type: application/json' \
  -d '{
    "betId": "B0011",
    "eventId": "E1014",
    "userId": "U502",
    "amount": 250.0,
    "eventMarketId": "MKT10",
    "eventWinnerId": "W011"
  }'
```

**Response (201 Created):**
```json
{
  "status": 201,
  "message": "Bet created successfully",
  "data": {
    "betId": "B0011",
    "eventId": "E1014",
    "userId": "U502",
    "amount": 250.0,
    "eventMarketId": "MKT10",
    "eventWinnerId": "W011",
    "settled": false,
    "won": false
  }
}
```

---

### 2. Publish Event Outcome

**Endpoint:** `POST /api/v1/event-outcomes`

**Description:** Publish an event outcome to trigger the settlement process for all related bets.

**Request Body:**
```json
{
  "eventId": "E1014",
  "eventName": "Championship Final",
  "eventWinnerId": "W011"
}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/v1/event-outcomes \
  -H 'Content-Type: application/json' \
  -d '{
    "eventId": "E1014",
    "eventName": "Championship Final",
    "eventWinnerId": "W011"
  }'
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Event outcome published successfully",
  "data": null
}
```

**Note:** This endpoint triggers the entire settlement workflow asynchronously.

---

### 3. Retrieve Bet Details

**Endpoint:** `GET /api/v1/bets/{betId}`

**Description:** Retrieve details of a specific bet, including settlement status.

**Path Parameter:**
- `betId` - Unique identifier of the bet

**Example:**
```bash
curl http://localhost:8080/api/v1/bets/B0011
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Bet retrieved successfully",
  "data": {
    "betId": "B0011",
    "eventId": "E1014",
    "userId": "U502",
    "amount": 250.0,
    "eventMarketId": "MKT10",
    "eventWinnerId": "W011",
    "settled": true,
    "won": true
  }
}
```

---

### Complete Workflow Example

Execute the complete bet settlement workflow:

```bash
# Step 1: Create a bet
curl -X POST http://localhost:8080/api/v1/bets \
  -H 'Content-Type: application/json' \
  -d '{
    "betId": "B0011",
    "eventId": "E1014",
    "userId": "U502",
    "amount": 250.0,
    "eventMarketId": "MKT10",
    "eventWinnerId": "W011"
  }'

# Step 2: Publish event outcome (triggers settlement)
curl -X POST http://localhost:8080/api/v1/event-outcomes \
  -H 'Content-Type: application/json' \
  -d '{
    "eventId": "E1014",
    "eventName": "Championship Final",
    "eventWinnerId": "W011"
  }'

# Step 3: Wait a few seconds for async processing, then retrieve settled bet
sleep 3
curl http://localhost:8080/api/v1/bets/B0011
```

---

### Loading Bets from JSON File

The application automatically loads bets from `src/main/resources/bets.json` on startup. This file contains pre-configured bets for testing purposes.

To modify the default bets, edit the `bets.json` file and restart the application.

---

## Troubleshooting

### Application Won't Start

**Issue:** Connection refused when accessing `http://localhost:8080`

**Solution:**
- Verify the Spring Boot application is running: `mvn spring-boot:run`
- Check for port conflicts: `lsof -i :8080`
- Review application logs for errors

### Settlement Not Processing

**Issue:** Bets remain unsettled after publishing event outcome

**Solution:**
1. Verify all Docker containers are healthy:
   ```bash
   docker ps
   docker logs <container_name>
   ```

2. Check Kafka and RocketMQ containers specifically:
   ```bash
   docker logs <kafka_container_id>
   docker logs <rocketmq_broker_container_id>
   ```

3. Ensure `broker.conf` has the correct local IP address

### RocketMQ Connection Issues

**Issue:** RocketMQ broker not accessible

**Solution:**
1. Verify your local IP in `broker.conf` matches your current network IP
2. Re-run `ipconfig getifaddr en0` to confirm your IP hasn't changed
3. Restart Docker containers: `docker-compose down && docker-compose up -d`

### Docker Containers Not Starting

**Issue:** `docker-compose up -d` fails

**Solution:**
- Ensure Docker Desktop is running
- Check Docker disk space: `docker system df`
- Clean up unused resources: `docker system prune`
- Review `docker-compose.yml` for configuration errors

---

## Stopping the Application

### Stop Spring Boot Application

Press `Ctrl+C` in the terminal where the application is running, or:

```bash
pkill -f "spring-boot:run"
```

### Stop Docker Services

```bash
docker-compose down
```

To remove volumes as well:

```bash
docker-compose down -v
```