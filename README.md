Multi-tenant Spring Boot REST API for managing investment funds, investors, dated credit/debit transactions, and point-in-time fund and investor reporting.
```markdown
# Ark Investment Management API

Multi-tenant Spring Boot REST API for managing investment funds, investors, dated credit/debit transactions, and point-in-time fund and investor reporting.

## Run in a Single Command

```bash
docker compose up --build
```

Stop services and remove the database volume:

```bash
docker compose down -v
```

## URLs

- **API Base URL:** `http://localhost:8080/api/v1`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec:** `http://localhost:8080/v3/api-docs`

```