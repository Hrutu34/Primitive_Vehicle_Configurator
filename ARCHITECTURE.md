# Primitive Vehicle Configurator — System Architecture

Overview

This document outlines the high-level system architecture for the enterprise-grade 3D Car Configurator Platform. The system is cloud-native, modular, secure, and designed for high concurrency and extensibility.

Core Components

- Frontend (React + TypeScript + R3F)
  - Landing site, catalog, 3D viewer, configurator UI, admin SPA
  - Uses Vite, Tailwind, React Query, Zustand for state
  - Three.js + React Three Fiber + Drei for 3D rendering
- Backend (Spring Boot 3, Java 21)
  - REST API, JWT Auth, RBAC, Pricing engine, Config engine
  - Services: VehicleService, AssetService, PricingService, UserService, AdminService, AnalyticsService
  - Persistence: PostgreSQL (primary), Redis (cache, sessions, rate-limiting)
- Asset Storage
  - MinIO (S3-compatible) or AWS S3 for GLB/GLTF/HDR/KTX2 assets
  - CDN in front for global delivery
- Infrastructure
  - Docker + Docker Compose for local dev
  - Kubernetes manifests for production (Helm charts recommended)
  - Nginx as edge/proxy, TLS termination, static hosting for frontend
- CI/CD
  - GitHub Actions for build, test, docker image publish
  - Image registry (GitHub Packages / ECR)
- Observability
  - Prometheus + Grafana for metrics
  - ELK / OpenSearch for logs
  - Distributed tracing (Jaeger)

Scalability & Resilience

- Stateless backend pods behind a LoadBalancer; sessions via JWT + Redis for shared state
- Autoscaling based on CPU/requests; database read replicas for scale
- Asset CDN ensures global low-latency delivery
- Database migrations with Flyway or Liquibase

Security

- JWT access + refresh tokens; short access expiry
- RBAC for admin APIs
- Secure upload flow with presigned URLs to MinIO/S3
- Input validation, rate limiting, audit logging
- Secrets managed via cloud provider (Vault/K8s Secrets)

Extensibility

- Vehicle metadata-driven engine: adding a vehicle is a data operation (JSON + assets)
- Plugin-ready pricing rules for regions, taxes, discounts
- Feature flags for incremental rollouts

Mermaid diagram

```mermaid
flowchart LR
  A[User Browser] -->|HTTPS| NG[Nginx / CDN]
  NG --> FE[React Frontend]
  FE --> API[Spring Boot API]
  API --> DB[(Postgres)]
  API --> RS[Redis]
  API --> AS[MinIO / S3]
  AS --> CDN[CDN]
  API --> MQ[(Optional Message Bus)]
  API --> AN[Analytics / Events]
```

Next steps

1. Finalize DB schema and ER diagram.
2. Scaffold Spring Boot project with core modules and security.
3. Scaffold React app with R3F viewer prototype.
