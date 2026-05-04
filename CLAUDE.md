# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Output Job Tracker** — a Spring Boot backend + React frontend system for monitoring print/output job execution status, tracking SLA compliance, and sending email notifications. The files here are source artifacts that must be assembled into a Maven project structure before building.

## Assembling the Project

The `.java` files in the root are individual source artifacts. To create a runnable project:

```bash
# Create Maven project structure
mkdir -p src/main/java/com/outputjob/tracker/{entity,repository,service,controller,dto,scheduler}
mkdir -p src/main/resources src/test/java

# Copy pom.xml from artifact
cp maven_dependencies.txt pom.xml

# Place Java files into the package structure (see deployment_guide.md for full mapping):
# java_entity_customer.java    → entity/ (Customer, ServiceLevel, Job, JobExecution, enums)
# java_repositories.java       → repository/ (5 Spring Data JPA repos)
# java_service_layer.java      → service/ (JobExecutionService, report DTOs)
# reporting_service.java       → service/ReportingService.java
# email_notification_service.java → service/EmailService.java
# notification_scheduler.java  → scheduler/NotificationScheduler.java
# java_rest_controllers.java   → controller/ (Customer, Job, JobExecution controllers)
# reporting_controller.java    → controller/ReportingController.java
```

## Build & Run Commands

**Backend:**
```bash
mvn clean package -DskipTests        # Build JAR → target/tracker-1.0.0.jar
mvn spring-boot:run                  # Run in development (hot reload via DevTools)
mvn test                             # Run all tests
mvn test -Dtest=ClassName            # Run a single test class
java -jar target/tracker-1.0.0.jar  # Run production JAR
```

**Frontend** (React app created separately via `npx create-react-app`):
```bash
npm start        # Dev server on :3000
npm run build    # Production build → build/
npm test         # Run tests
```

**Health check:**
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/customers
```

## Required Configuration

Create `src/main/resources/application.properties` before running (see `deployment_guide.md` for full template). Minimum required:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/output_job_tracker
spring.datasource.username=outputjob_user
spring.datasource.password=<password>
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=<email>
spring.mail.password=<app-password>
```

Database setup: `mysql -u outputjob_user -p output_job_tracker < print_job_schema.sql`

## Architecture

**Package:** `com.outputjob.tracker`

**Domain model** (4 DB tables):
- `Customer` → `ServiceLevel` (SLA hours) — top-level entities
- `Job` → belongs to Customer + ServiceLevel; has `FileFrequency` (DAILY/WEEKLY/MONTHLY/ON_DEMAND) and expected delivery time
- `JobExecution` → one record per job-per-date; tracks `JobStatus` lifecycle: PENDING → RECEIVED → PROCESSING → GENERATED → DELIVERED → COMPLETED (or ERROR/CANCELLED)
- `StatusHistory` → immutable audit log of every status transition on a JobExecution

**Service layer:**
- `JobExecutionService` — core logic: generates `JobExecution` records for a date based on job frequency rules, handles status transitions, persists `StatusHistory` on every update
- `ReportingService` — produces `DailySummary`, `WeeklyReport`, `CustomerPerformanceReport`, `SLAComplianceReport` DTOs
- `EmailService` — wraps JavaMailSender; called by services on status changes and by the scheduler

**Scheduler** (`NotificationScheduler`):
- Hourly: checks for late/overdue files and sends alerts
- Daily/weekly: triggers summary report emails

**REST API base path:** `/api/`  
Controllers: `CustomerController`, `JobController`, `JobExecutionController`, `ReportingController`

**Frontend:** Single-page React dashboard (`src/App.js`) with `API_BASE_URL` constant pointing to the backend. Uses `lucide-react` for icons. Update `API_BASE_URL` to `/api` when serving frontend and backend from the same Nginx origin.

## Key Design Notes

- `spring.jpa.hibernate.ddl-auto=validate` in production — schema must match `print_job_schema.sql` exactly; Hibernate will not auto-migrate.
- All entities use `@PrePersist`/`@PreUpdate` for `createdAt`/`updatedAt` — do not set these manually.
- CORS origins are configured in `application.properties` (`spring.web.cors.allowed-origins`), not in controller annotations.
- Email uses Gmail App Passwords (not the account password) when 2FA is enabled.
