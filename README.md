The implementation is based on the following assumptions.

- **Durability is required.** Data must survive application restarts. H2 in file-based mode (`./data/api/transactions`).
- The `currency` query parameter must use the Treasury API's own `country_currency_desc` naming convention (e.g. `Canada-Dollar`, `Euro Zone-Euro`), not currency codes (e.g. `CAD`, `EUR`) or symbols (e.g. $, £).
- "6 months" is interpreted as **6 calendar months**, not 180 days.
- This is a **store and retrieve** API only: no update or delete operations are supported.
- **Authentication and authorisation are out of scope.**
- **No Dockerfile or CI pipeline** (e.g. GitHub Actions) is included.

---

## System Requirements

- Java 21 LTS
- Maven 3.8+

---

## How to run

```
mvn spring-boot:run
```

The service starts on `http://localhost:8080`.
