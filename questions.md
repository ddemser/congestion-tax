# Questions — Congestion Tax Calculator

Questions that arose during implementation. In a real engagement these would go to a product owner or domain expert.

---

## Business rules

**Q1: What is the exact definition of "within 60 minutes" for the single-charge rule?**  
I interpreted it as: a 60-minute window starting at the **first** passage in the group. Once 60 minutes have elapsed from the window start, a new window begins. An alternative reading is that *any two consecutive* passages within 60 minutes chain together (sliding window). The two interpretations diverge when three or more passages span more than 60 minutes in total but each pair is less than 60 minutes apart.

**Q2: Does the daily cap (60 SEK) apply per tolling direction, or per vehicle across all stations?**  
The spec says "per day and vehicle", so I applied it as the aggregate cap regardless of direction. If entry and exit are billed separately, the cap logic may need to change.

**Q3: Are "days before a public holiday" rolling (computed each year) or pre-configured per year?**  
I stored specific dates for 2013 in the JSON config. For production this requires either (a) annual manual updates, (b) integration with a Swedish public holiday API, or (c) a rule engine that computes moveable feasts (Easter, Ascension, etc.).

**Q4: Is the timestamp timezone local Gothenburg time (CET/CEST) or UTC?**  
I assumed local time. If timestamps are received in UTC the application must convert them before evaluating which fee slot applies.

**Q5: Should "month of July" apply to **any** year or only to the year being billed (2013)?**  
I applied it calendar-month-wide for any year. This seems correct but should be confirmed for future city rules.

**Q6: What happens if a vehicle passes at exactly 06:30 — does it fall in the 06:00–06:29 (8 SEK) slot or the 06:30–06:59 (13 SEK) slot?**  
I treated the table as half-open intervals `[start, end)`, so 06:30:00 falls in the 13 SEK slot. This matches the "–" notation in the spec (06:00**–**06:29 implies the slot ends at 06:30:00).

---

## Data / config

**Q7: How should new holiday years be added to the config — manual JSON editing, an admin API, or an external calendar feed?**  
Currently a JSON file. An admin REST API or a sync job pulling from a Swedish calendar service (e.g., `almanak.se`) would be more maintainable.

**Q8: What is the source of truth for "foreign vehicles"? Is registration plate prefix sufficient, or is there a lookup service?**  
The application receives `vehicleType` as an enum from the caller. The caller is responsible for determining whether a vehicle is foreign. In production a licence-plate lookup integration would be needed.

---

## Technical / scope

**Q9: Should the config file support hot-reload (city rules change without restarting the app)?**  
Not implemented. A `@Scheduled` reload or Spring Cloud Config would be options.

**Q10: How should multiple years of data be handled — one combined JSON per city, one file per year, or a shared "rules + date overrides" structure?**  
The current model stores exempt dates explicitly. A multi-year setup would need year-scoped entries or a reference to an annual holiday calendar.

**Q11: What does "foreign vehicle" mean in the context of this API — is it the caller's responsibility to classify, or should the API accept a registration number and look it up?**  
Assumed caller responsibility for this assignment.

---

## Additional work given more time

- Admin endpoints (`POST /api/v1/cities`, `PUT /api/v1/cities/{id}`) to manage rules at runtime without restarting the service.
- Multi-year holiday data and a holiday-generation utility for moveable feasts.
- Persistent storage (PostgreSQL) with the JSON file as the seed/import format.
- Authentication/authorisation on the API.
- Rate limiting and request logging.
- OpenTelemetry tracing for observability.
- Docker / docker-compose packaging.
- Integration tests with `@SpringBootTest` hitting the live HTTP layer.
