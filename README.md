# Congestion Tax Calculator

Spring Boot 3.2 / Java 17 REST API for calculating Gothenburg congestion tax fees.

## Quick start

```bash
# from the project root
mvn spring-boot:run
```

The app loads tax rules from `config/tax-rules.json` (relative to the working directory).  
No database or external service required.

- **API base:** `http://localhost:8080/api/v1`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

---

## Calculate tax — POST /api/v1/tax/calculate

```json
POST http://localhost:8080/api/v1/tax/calculate
Content-Type: application/json

{
  "vehicleType": "CAR",
  "cityId": 1,
  "timestamps": [
    "2013-02-07 06:23:27",
    "2013-02-07 15:27:00",
    "2013-02-08 06:20:27",
    "2013-02-08 06:27:00",
    "2013-02-08 14:35:00",
    "2013-02-08 15:29:00",
    "2013-02-08 15:47:00",
    "2013-02-08 16:01:00",
    "2013-02-08 16:48:00",
    "2013-02-08 17:49:00",
    "2013-02-08 18:29:00",
    "2013-02-08 18:35:00",
    "2013-03-26 14:25:00",
    "2013-03-28 14:07:27"
  ]
}
```

Expected result for a **Car** with the full post-it list:

| Date       | Fee  | Note                        |
|------------|------|-----------------------------|
| 2013-01-14 | 0    | 21:00 → no fee slot         |
| 2013-01-15 | 0    | 21:00 → no fee slot         |
| 2013-02-07 | 21   | 8 + 13 SEK                  |
| 2013-02-08 | 60   | 70 SEK, capped at 60        |
| 2013-03-26 | 8    | 14:25 → 8 SEK slot          |
| 2013-03-28 | 0    | Exempt (day before Good Fri)|
| **Total**  | **89** |                           |

---

## Vehicle types

`CAR`, `MOTORCYCLE`, `MILITARY`, `DIPLOMAT`, `FOREIGN`, `EMERGENCY`, `BUS`

Exempt types (by default for Gothenburg): all except `CAR`.

---

## Bonus — changing city rules

Tax rules live in `config/tax-rules.json` **outside** the compiled JAR.  
Edit that file and restart the service — no code changes needed.

To point to a different file:

```bash
APP_TAXRULES_FILE=/etc/congestion/my-city.json mvn spring-boot:run
# or
java -jar target/congestion-tax-calculator-1.0.0-SNAPSHOT.jar \
     --app.tax-rules.file=/etc/congestion/my-city.json
```

---

## Run tests

```bash
mvn test
```
