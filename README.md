# Binance Price Tracker

A service that on a scheduled basis retrieves the average price of a trading pair from the Binance exchange, stores it in the database and provides it via REST.

![img.png](img.png)

## Tech Stack

- Java 21, Spring Boot 3.5
- PostgreSQL, Liquibase, Spring JDBC (`JdbcTemplate`)
- RestClient (for requests to Binance)
- Docker Compose

## Quick Start

.env:

```dotenv
POSTGRES_DB=binance_price_service_db
POSTGRES_USER=change_me
POSTGRES_PASSWORD=change_me
POSTGRES_PORT=5432

DATASOURCE_URL=jdbc:postgresql://binance-price-service-db:${POSTGRES_PORT}/${POSTGRES_DB}
DATASOURCE_USERNAME=${POSTGRES_USER}
DATASOURCE_PASSWORD=${POSTGRES_PASSWORD}

BINANCE_POLL_INTERVAL=PT30S
```

```bash
docker compose up -d --build
```
Verify everything is up:

```bash
docker compose ps
```

The application listens on host port `8089` (container port `8080`), the database on host port `5435` (container port `5432`).

## Environment Variables

| Variable                | Description                                   
|-------------------------|-----------------------------------------------
| `POSTGRES_DB`           | DB name                                 
| `POSTGRES_USER`         | DB user                                 
| `POSTGRES_PASSWORD`     | DB password                             
| `POSTGRES_PORT`         | PostgreSQL port (inside compose network)      
| `DATASOURCE_URL`        | JDBC URL for Spring                           
| `DATASOURCE_USERNAME`   | Spring DataSource username                    
| `DATASOURCE_PASSWORD`   | Spring DataSource password                    
| `BINANCE_POLL_INTERVAL` | Binance polling interval as ISO-8601 Duration 

Additionally configured in `application.yml`:

| Property         | Default                   | Description          |
|------------------|---------------------------|----------------------|
| `binance.url`    | `https://api.binance.com` | Binance API base URL |
| `binance.symbol` | `BNBUSDT`                 | Trading pair         |

## Endpoints

Base path: `/api/v1/prices`. All dates are ISO-8601 UTC (`YYYY-MM-DDTHH:mm:ssZ`).

### 1. GET latest price

```bash
curl "http://localhost:8089/api/v1/prices/latest"
```

Response:

```json
{
  "symbol": "BNBUSDT",
  "price": 612.34567890,
  "fetchedAt": "2026-12-29T12:00:00Z"
}
```

If no records exist – `404` with body:

```json
{
  "status": 404,
  "message": "No price found for symbol: BNBUSDT",
  "path": "/api/v1/prices/latest"
}
```

### 2. GET average price over a period

```bash
curl "http://localhost:8089/api/v1/prices/average?from=...&to=..."
```

Response:

```json
{
  "averagePrice": 612.34567890
}
```

If there is no data in the interval – `averagePrice: null` with `200`.

### 3. GET paginated list of records

```bash
curl "http://localhost:8089/api/v1/prices?from=...&to=...&page=0&size=20"
```

Response:

```json
{
  "items": [
    {
      "symbol": "BNBUSDT",
      "price": "...",
      "fetchedAt": "..."
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 135,
  "hasNext": true
}
```

Parameters:

- `from`, `to` – required, ISO-8601 Instant
- `page` – zero-based page number
- `size` – page size

Validation: `from <= to`, `page >= 0`, `size > 0`. Violations return `400`.

### 4. GET trend over a period

```bash
curl "http://localhost:8089/api/v1/prices/trend?from=...&to=..."
```

Response:

```json
{
  "symbol": "BNBUSDT",
  "start_date": "2026-12-29T00:00:00Z",
  "end_date": "2026-12-29T23:59:59Z",
  "trend": "UPWARD"
}
```

Trend values: `UPWARD`, `DOWNWARD`, `FLAT`.
