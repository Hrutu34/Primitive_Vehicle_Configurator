# Backend - Spring Boot scaffold

This folder contains a minimal Spring Boot 3 / Java 21 scaffold to bootstrap development.

Features included:
- Maven project
- H2 runtime database for development
- Flyway migrations (place SQL files in `src/main/resources/db/migration`)
- Basic `Vehicle` JPA entity, repository and REST controller
- JWT skeleton (filter + config)
- Dockerfile for containerized runs

Run locally:

```bash
# from backend/
./mvnw spring-boot:run
```

Or build and run the jar:

```bash
./mvnw package
java -jar target/vehicle-configurator-backend-0.1.0.jar
```

Configuration: `src/main/resources/application.yml` contains dev defaults (H2).
