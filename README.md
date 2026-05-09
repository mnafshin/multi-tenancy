# Multi-Tenancy (Spring Boot + PostgreSQL)

A practical reference project for multi-tenancy architecture patterns in Spring Boot, with PostgreSQL-backed integration tests for tenant isolation.

## What this repository demonstrates

- Shared database, shared schema (`tenant_id` discriminator)
- Shared database, schema per tenant (`search_path` routing)
- Database per tenant (physical isolation)
- Hybrid model (application filtering + PostgreSQL RLS)

Architecture notes and setup guidance are documented in:

- `multi-tenancy-architecture.md`

## Integration tests

Isolation behavior is validated in:

- `src/test/java/info/mnafshin/multitenancy/integration/SharedSchemaIsolationIntegrationTest.java`
- `src/test/java/info/mnafshin/multitenancy/integration/SchemaPerTenantIsolationIntegrationTest.java`
- `src/test/java/info/mnafshin/multitenancy/integration/DatabasePerTenantIsolationIntegrationTest.java`
- `src/test/java/info/mnafshin/multitenancy/integration/HybridIsolationIntegrationTest.java`
- `src/test/java/info/mnafshin/multitenancy/integration/PostgresIntegrationTestSupport.java`

## Requirements

- Java 21+
- Docker (required by Testcontainers integration tests)

## Run tests

```bash
./gradlew test --no-daemon
```

## Presentation

Reveal.js slides are available at:

- `docs/presentation/index.html`
- `docs/presentation/README.md`

Run locally:

```bash
cd docs/presentation
python3 -m http.server 8080
```

Then open `http://localhost:8080/index.html`.

## License

This project is licensed under the MIT License. See `LICENSE`.

