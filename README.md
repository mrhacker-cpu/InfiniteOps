# InfiniteOps: Enterprise DevSecOps Release Orchestration Platform

InfiniteOps is a distributed, event-driven, fault-tolerant microservices platform that orchestrates enterprise software releases across multiple environment boundaries (`DEV`, `QA`, `STAGING`, `PROD`). Designed with rigorous clean-code architecture, SOLID principles, and database-per-service patterns, it demonstrates real-world resilience engineering, asynchronous messaging, and comprehensive observability.

---

## Key Core Features
- **Stateless Microservices Grid**: Clean division of concerns with Eureka service discovery, centralized Spring Cloud Config Server, and Spring Cloud Gateway routing.
- **Header-Injected Downstream Security**: Decoupled JWT verification; the API Gateway acts as the single security guard, validating access tokens and injecting secure identities (`X-User-Id`, `X-User-Roles`) downstream.
- **Smart Rollback Engine**: Auto-remediation deployment orchestrator. If a simulated deployment pipeline fails, the engine queries the historical logs for the last successful stable deployment inside that environment, triggers a rollback execution, writes an incident log, and notifies stakeholders asynchronously.
- **Event-Driven Communications**: Standardized JSON event payloads published to Apache Kafka for orchestration triggers, alerts, and immutable audit logs.
- **Complete Observability Stack**: Exposes real-time Prometheus Actuator metrics, Grafana visualization dashboards, and Zipkin distributed request trace graphs.

---

## 1. System Architecture

```mermaid
graph TD
    Client[React Frontend Dashboard] -->|HTTP Port 8080| GW[api-gateway]
    
    %% API Routing
    GW -->|/api/auth/**| Auth[auth-service: 8081]
    GW -->|/api/releases/**| Release[release-service: 8082]
    GW -->|/api/deployments/**| Deploy[deployment-service: 8083]
    GW -->|/api/notifications/**| Notif[notification-service: 8084]
    GW -->|/api/audit/**| Audit[audit-service: 8085]
    
    %% Core Registries
    Auth -.->|Register| Eureka[discovery-server: 8761]
    Release -.->|Register| Eureka
    Deploy -.->|Register| Eureka
    Notif -.->|Register| Eureka
    Audit -.->|Register| Eureka
    GW -.->|Register| Eureka
    
    %% Databases (Database-per-service)
    Auth -->|JDBC| DB_Auth[(infiniteops_auth)]
    Release -->|JDBC| DB_Release[(infiniteops_release)]
    Deploy -->|JDBC| DB_Deploy[(infiniteops_deploy)]
    Notif -->|JDBC| DB_Notif[(infiniteops_notification)]
    Audit -->|JDBC| DB_Audit[(infiniteops_audit)]
    
    %% Inter-service Sync Calls
    Deploy -->|Feign + Circuit Breaker| Release
    
    %% Event Messaging
    Release -->|Publish release-approved| Kafka((Kafka Brokers))
    Deploy -->|Publish deployment-started/success/failed/rollback| Kafka
    Kafka -->|Consume| Notif
    Kafka -->|Consume| Audit
```

---

## 2. Dynamic Service Communication

```mermaid
sequenceDiagram
    autonumber
    actor Dev as Developer / DevOps
    participant GW as api-gateway (8080)
    participant Auth as auth-service (8081)
    participant Rel as release-service (8082)
    participant Dep as deployment-service (8083)
    participant Kafka as Kafka Brokers

    Dev->>GW: POST /api/auth/login
    GW->>Auth: Forward /auth/login
    Auth-->>Dev: JWT Access + Refresh Tokens

    Dev->>GW: POST /api/releases (Target env, description)
    Note over GW: Intercept & validate JWT
    GW->>Rel: Forward /releases with X-User headers
    Rel-->>Dev: Release Created (DRAFT state)

    Dev->>GW: POST /api/releases/{id}/submit
    GW->>Rel: Submit release for approval
    Rel-->>Dev: Release submitted (READY state)
```

---

## 3. Deployment Sequence

```mermaid
sequenceDiagram
    autonumber
    actor Lead as Admin / DevOps
    participant GW as api-gateway
    participant Rel as release-service
    participant Dep as deployment-service
    participant Kafka as Kafka Brokers

    Lead->>GW: POST /api/releases/{id}/approve
    GW->>Rel: Approve Release
    Note over Rel: Transition to APPROVED
    Rel->>Kafka: Publish event: release-approved
    Rel-->>Lead: Approved response

    Lead->>GW: POST /api/deployments/start
    GW->>Dep: Trigger Deployment Pipeline
    Note over Dep: Fetch release status via OpenFeign
    Dep->>Rel: GET /releases/{id} (Verify state is APPROVED)
    Rel-->>Dep: Response: status APPROVED
    Note over Dep: Transition deployment to RUNNING
    Dep->>Kafka: Publish event: deployment-started
    Dep-->>Lead: Deployment triggered (Background worker runs)
```

---

## 4. Smart Rollback Engine Workflow

```mermaid
sequenceDiagram
    autonumber
    participant Dep as deployment-service
    participant Rel as release-service
    participant DB as Postgres (deployment DB)
    participant Kafka as Kafka Brokers

    Note over Dep: Simulated deployment fails at stage 'Health Probe'
    Dep->>DB: Update deployment state to FAILED
    Dep->>Kafka: Publish event: deployment-failed
    
    Note over Dep: *** Trigger Smart Rollback Engine ***
    Dep->>DB: Query last successful deployment for this environment
    DB-->>Dep: Return previous stable version (e.g., v1.3.0)
    
    Note over Dep: Auto-triggering Restoration deploy
    Dep->>DB: Write incident log to rollback_history
    Dep->>Kafka: Publish event: rollback-triggered
    Dep->>Rel: Feign call: updateStatus(releaseId, ROLLED_BACK)
    Note over Dep: Deploy stable v1.3.0 in background
    Dep->>DB: Update deployment status to ROLLED_BACK
```

---

## 5. Technology Stack Summary

| Layer | Component | Details |
| :--- | :--- | :--- |
| **Backend Core** | Java 25, Spring Boot 3.4.3, JPA, Hibernate | Main framework and database mapper layers |
| **Cloud Routing** | Eureka Discovery, Spring Cloud Gateway, OpenFeign | Service registration, path filters, declarative sync clients |
| **Databases** | PostgreSQL 15 | Database-per-service pattern (5 separate DBs) |
| **Migrations** | Flyway DB | Versioned migration SQL scripts managed natively per service |
| **Event Stream** | Apache Kafka | Event bus for async orchestration telemetry |
| **Security** | Spring Security + JWT | Access token (15m) + Refresh token (7d) + BCrypt (strength 12) |
| **Observability** | Prometheus, Grafana, Actuator, Micrometer, Zipkin | Health metrics, dashboarding, span trace logs |
| **Fault Tolerance** | Resilience4j | Circuit breaker fallback mapping and request retries |
| **Mapping** | MapStruct 1.5.5 | Boilerplate-free compile-time entity-to-DTO conversions |
| **Frontend** | React 18, Custom Modular CSS, Lucide icons | Premium geometric space cockpit visualization |

---

## 6. Microservices Matrix

1. **api-gateway (Port 8080)**: Intercepts public traffic, validates JWT access signatures, extracts roles, injects standard security context downstream, and handles path rewrites.
2. **auth-service (Port 8081)**: Manages users registration, passwords encryption, JWT issuance, and refresh sessions.
3. **release-service (Port 8082)**: Governs draft-to-approval workflows, updates release states, and publishes release metadata.
4. **deployment-service (Port 8083)**: The orchestrator. Executes multi-stage deployments and hosts the Smart Rollback auto-remediation scripts.
5. **notification-service (Port 8084)**: Listens to all Kafka orchestration events to write and store alerts, exposing tray-badge unread counts.
6. **audit-service (Port 8085)**: Consumes Kafka telemetry to assemble a central, immutable governance timeline.
7. **discovery-server (Port 8761)**: Netflix Eureka microservices registration directory.
8. **config-server (Port 8888)**: Shared configurations store configured in native native filesystem mode.

---

## 7. Step-by-Step Local Setup

### Prerequisites
- Java 25 + Maven 3.9+ installed.
- Docker & Docker Compose installed.
- Node.js (v18+) for running the frontend.

### Step 1: Clean and Compile the Codebase
Build all services inside the root folder using Maven:
```bash
mvn clean package -DskipTests
```

### Step 2: Spin up the Infrastructure and Services
Boot the Docker containers defining database grids, Kafka messaging, monitoring dashboards, and the 8 microservices:
```bash
docker-compose up --build -d
```
Verify all containers register successfully:
```bash
docker ps
```

### Step 3: Start the Frontend Cockpit
Launch the React dashboard:
```bash
cd frontend-dashboard
npm install
npm start
```
The browser will launch the cockpit automatically at: `http://localhost:3000`.

---

## 8. Swagger / OpenAPI Documentation

Each microservice exposes a comprehensive Swagger UI console for developer exploration:
- **auth-service**: `http://localhost:8081/swagger-ui.html`
- **release-service**: `http://localhost:8082/swagger-ui.html`
- **deployment-service**: `http://localhost:8083/swagger-ui.html`
- **notification-service**: `http://localhost:8084/swagger-ui.html`
- **audit-service**: `http://localhost:8085/swagger-ui.html`
- **api-gateway documentation**: Available via gateway route forwards.

---

## 9. Future Enhancements
- **Kubernetes Helm Charts**: Transition the Docker-Compose network into highly resilient Kubernetes pods under standard Helm orchestration.
- **AI incident Analysis**: Deploy ML trace listeners to evaluate logs inside the `deployment_logs` table, classifying failure roots and automating recommendation options.
- **Live WebSocket Notifications**: Connect frontend alerts directly to notification-service sockets to avoid dashboard polling.
