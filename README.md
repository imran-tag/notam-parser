# NOTAM Parser

A Spring Boot REST API that fetches live aviation NOTAMs (Notices to Airmen)
from the [FAA NOTAM Search API](https://api.faa.gov/notamSearch/swagger-ui/index.html)
and parses them into structured JSON — including full Q-line decoding per
ICAO Annex 15.

No API key required.

## Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/notams/{icaoCode}` | All active NOTAMs for an airport |
| `GET` | `/api/notams/{icaoCode}?subject=FR` | Filtered by Q-code subject (e.g. `FR`=runway, `MX`=taxiway, `FL`=lighting) |
| `GET` | `/api/notams/{icaoCode}/summary` | One-line-per-NOTAM plain text summary |
| `GET` | `/actuator/health` | Spring Boot health check |

### Example requests

```bash
# All NOTAMs for Zurich Airport
curl http://localhost:8080/api/notams/LSZH

# Runway NOTAMs only (Q-code subject "FR")
curl "http://localhost:8080/api/notams/LSZH?subject=FR"

# Quick text summary for Heathrow
curl http://localhost:8080/api/notams/EGLL/summary

# Works with any ICAO code — try Los Angeles:
curl http://localhost:8080/api/notams/KLAX
```

### Example response (`/api/notams/LSZH`)

```json
[
  {
    "number": "A0042/24",
    "type": "NEW",
    "location": "LSZH",
    "effectiveStart": "2024-01-15T06:00:00Z",
    "effectiveEnd": "2024-01-15T08:00:00Z",
    "qLine": {
      "fir": "LSAS",
      "qCode": "QFRLC",
      "subject": "Runway",
      "condition": "Closed",
      "traffic": "IV",
      "purpose": "NBO",
      "scope": "A",
      "lowerFl": 0,
      "upperFl": 999,
      "coordinates": "4722N00832E005"
    },
    "body": "RWY 16/34 CLSD DUE MAINT",
    "rawText": "(A0042/24 NOTAMN\nQ) LSAS/QFRLC/IV/NBO/A/000/999/..."
  }
]
```

## Q-code subject filter reference

| Subject | Description |
|---|---|
| `FR` | Runway |
| `MX` | Taxiway |
| `FL` | Lighting |
| `FA` | Aerodrome |
| `MS` | VOR |
| `MN` | NDB |
| `MG` | ILS / MLS |
| `RD` | Danger / restricted / prohibited area |
| `RP` | Procedure |

Full Q-code reference: ICAO Annex 15 / PANSAIM Doc 8126.

## Architecture

```
controller/
  NotamController.java        GET /api/notams/{icaoCode}[?subject=XX]
  GlobalExceptionHandler.java Consistent JSON error responses

service/
  NotamService.java           Orchestrates fetch + parse, applies filters
  QLineParser.java            Regex-based Q-line parser with ICAO lookup tables

client/
  FaaNotamClient.java         HTTP client for FAA NOTAM Search API

model/
  Notam.java                  Domain object (immutable @Value + @Builder)
  QLine.java                  Parsed Q-line fields
  NotamType.java              NEW / REPLACE / CANCEL enum

dto/
  FaaNotamResponse.java       FAA API response envelope
  FaaNotamItem.java           Single NOTAM item from FAA API
```

## Run locally

```bash
git clone https://github.com/imran-tag/notam-parser.git
cd notam-parser
./mvnw spring-boot:run
```

Or build and run the JAR:

```bash
./mvnw clean package
java -jar target/notam-parser-0.0.1-SNAPSHOT.jar
```

## Run tests

```bash
./mvnw test
```

## Tech stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Build | Maven |
| HTTP client | RestTemplate (Spring Web) |
| Validation | Jakarta Bean Validation |
| Boilerplate | Lombok |
| Tests | JUnit 5 + AssertJ |
| Data source | FAA NOTAM Search API (free, no key) |

## Licence

MIT
