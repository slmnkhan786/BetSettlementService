# Bet Settlement System — Kafka + RocketMQ

## This project demonstrates:
- Kafka Producer for event outcomes
- Kafka Consumer to process outcome events
- RocketMQ Producer to publish settlement messages (bets to be settled)
- RocketMQ Consumer to settle bets
- Bet storage in-memory

---
## 1. System Setup (Do This Before Running APIs)

### 1.1 Prerequisites
Ensure the following are installed:
- Java 18
- Maven 3.2+
- Docker & Docker Compose (latest)

### 1.2 Get Your Local Host IP (Required for RocketMQ)
Run in terminal:
```
ipconfig getifaddr en0
```
Copy the IPv4 address (example: `192.168.1.15`).

### 1.3 Update RocketMQ broker.conf
Open: `broker.conf` (placed in project root)
Replace:
```
brokerIP1 = <YOUR_LOCAL_IP>
```
Example:
```
brokerIP1 = 192.168.1.15
```

### 1.4 Start Kafka + RocketMQ Using Docker
From project root:
```
docker-compose up -d
```
Verify everything is running:
```
docker ps
```
You should see these containers:
- Kafka
- Zookeeper
- RocketMQ NameServer
- RocketMQ Broker

### 1.5 Start the Spring Boot Application
```
mvn clean install
mvn spring-boot:run
```
Application starts at: http://localhost:8080

---
## 2. System Architecture Overview
Complete bet settlement workflow.

### 2.1 Bet Creation
Bets can be added in two ways:
1. Through REST API
2. Auto-loaded from `bets.json` (File location: `src/main/resources/bets.json`)

### 2.2 Event Outcome Processing
Flow after event outcome is published:
1. Client calls - `POST /api/v1/event-outcomes`
2. Kafka Producer publishes outcome message
3. Kafka Consumer receives outcome
4. System fetches all bets matching `eventId`
5. For each bet, system creates a `SettlementMessage`:
```json
{
  "betId": "B0011",
  "eventWinnerId": "W011"
}
```
6. `SettlementMessage` is produced to RocketMQ
7. RocketMQ Consumer consumes Settlement message and settles bet: `{settled: true, won: true/false}` based on rules below

### 2.3 Settlement Rules
- `bet.eventWinnerId == outcome.eventWinnerId` → win
- Otherwise → loss
- Bet is updated: `{ settled = true, won = true/false }`

---
## 3. API Usage (Run Only After Setup)

### 3.1 Create Bet
Example:
```
curl --location 'localhost:8080/api/v1/bets' \
--header 'Content-Type: application/json' \
--data '{
  "betId": "B0011",
  "eventId": "E1014",
  "userId": "U502",
  "amount": 250.0,
  "eventMarketId": "MKT10",
  "eventWinnerId": "W011"
}'
```
Sample Response:
```json
{
  "status": 201,
  "message": "Bet created successfully",
  "data": { ... }
}
```

### 3.2 Load Bets from JSON File
Automatically loads all bets from: `src/main/resources/bets.json`

### 3.3 Publish Event Outcome (Triggers Kafka Producer)
`POST /api/v1/event-outcomes`

Example:
```
curl --location 'localhost:8080/api/v1/event-outcomes' \
--header 'Content-Type: application/json' \
--data '{
  "eventId": "E1014",
  "eventName": "Championship Final",
  "eventWinnerId": "W011"
}'
```
This triggers:
- Kafka → process outcome
- RocketMQ → settle bet

### 3.4 Get Final Settled Bet
`GET /api/v1/bets/{betId}`

Example Request:
```
curl localhost:8080/api/v1/bets/B0011
```
Sample Response:
```json
{
  "status": 200,
  "data": {
    "betId": "B0011",
    "settled": true,
    "won": true
  }
}
```

### 3.5 Quick Runnable Command Set (Copy/Paste Friendly)
Export a base URL once (macOS/Linux bash/zsh):
```bash
export BASE_URL=http://localhost:8080
```
PowerShell (Windows):
```powershell
$env:BASE_URL = 'http://localhost:8080'
```

Create Bet (bash/zsh, uses heredoc for readable JSON):
```bash
curl -s -X POST "$BASE_URL/api/v1/bets" \
  -H 'Content-Type: application/json' \
  -d @- <<'JSON' | jq .
{
  "betId": "B0011",
  "eventId": "E1014",
  "userId": "U502",
  "amount": 250.0,
  "eventMarketId": "MKT10",
  "eventWinnerId": "W011"
}
JSON
```
(If jq not installed, omit `| jq .`.)

Create Bet (PowerShell):
```powershell
$body = @{
  betId = 'B0011'
  eventId = 'E1014'
  userId = 'U502'
  amount = 250.0
  eventMarketId = 'MKT10'
  eventWinnerId = 'W011'
} | ConvertTo-Json
curl -Method POST "$env:BASE_URL/api/v1/bets" -ContentType 'application/json' -Body $body
```

Publish Event Outcome:
```bash
curl -s -X POST "$BASE_URL/api/v1/event-outcomes" \
  -H 'Content-Type: application/json' \
  -d '{"eventId":"E1014","eventName":"Championship Final","eventWinnerId":"W011"}' | jq .
```

Get Settled Bet:
```bash
curl -s "$BASE_URL/api/v1/bets/B0011" | jq .
```

One-Line Full Flow (assuming bet not pre-existing):
```bash
export BASE_URL=http://localhost:8080 && \
curl -s -X POST "$BASE_URL/api/v1/bets" -H 'Content-Type: application/json' -d '{"betId":"B0011","eventId":"E1014","userId":"U502","amount":250.0,"eventMarketId":"MKT10","eventWinnerId":"W011"}' >/dev/null && \
curl -s -X POST "$BASE_URL/api/v1/event-outcomes" -H 'Content-Type: application/json' -d '{"eventId":"E1014","eventName":"Championship Final","eventWinnerId":"W011"}' >/dev/null && \
curl -s "$BASE_URL/api/v1/bets/B0011" | jq .
```

Troubleshooting Tips:
- If curl fails with connection refused, ensure the Spring Boot app is running.
- If settlement does not occur, verify Kafka & RocketMQ containers are healthy (`docker ps`).
- Ensure `broker.conf` has correct local IP before starting containers.

---
## 4. Stop All Services
```
docker-compose down
```