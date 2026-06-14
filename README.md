# Primitive Vehicle Configurator

This repository contains the design and initial artifacts for a production-grade 3D car configurator platform.

What's included (Phase 1)

- `ARCHITECTURE.md` — High-level architecture and component diagram.
- `db/schema.sql` — PostgreSQL schema for core entities.

Next steps (I can scaffold these now):

- Scaffold Spring Boot backend with modules: `auth`, `vehicles`, `assets`, `pricing`, `admin`.
- Create JPA entities matching `db/schema.sql` and Flyway migrations.
- Scaffold React + Vite frontend with a minimal Three.js viewer prototype.
- Add Docker Compose for local dev: Postgres, Redis, MinIO, Backend, Frontend.

Run locally (once scaffolded)

```powershell
# from repo root (Windows PowerShell)
# start containers (when docker-compose present)
docker compose up --build
```

Ask me to proceed and I'll scaffold the Spring Boot project and initial frontend viewer next.
