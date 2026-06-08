# Smart Hospital Management System

A full-stack smart hospital management system. Java backend with OOP classes, REST API, and AI features. React + Vite frontend for the professional GUI.

## Run & Operate

- **Backend (Java)**: Built with Maven — `cd artifacts/hospital-java && mvn -q package -DskipTests && java -jar target/hospital-api.jar`
- **Frontend (React)**: `pnpm --filter @workspace/hospital-ui run dev`
- The `artifacts/api-server: API Server` workflow runs the Java JAR on port 8080
- The `artifacts/hospital-ui: web` workflow runs the React frontend on port 25800

## Stack

- **Backend**: Java 17 (GraalVM), built-in `HttpServer`, Gson for JSON, Maven (Shade Plugin for fat JAR)
- **Frontend**: React + Vite + TypeScript, TanStack Query, Wouter (routing)
- **API Client**: Orval codegen from OpenAPI spec → React Query hooks in `lib/api-client-react`
- **No external DB**: data stored in-memory in the Hospital Singleton (resets on restart)

## Where things live

- `artifacts/hospital-java/` — Java backend (OOP classes, AI, HTTP server)
  - `src/main/java/hospital/model/` — OOP model classes (Person, Staff, Doctor, Nurse, Patient, Appointment, Bill, MedicalRecord)
  - `src/main/java/hospital/Hospital.java` — Singleton data store
  - `src/main/java/hospital/ai/` — AI features (SymptomChecker, RiskScorer)
  - `src/main/java/hospital/server/` — HTTP server + route handlers
  - `target/hospital-api.jar` — compiled fat JAR (gitignored)
- `artifacts/hospital-ui/` — React frontend
- `lib/api-spec/openapi.yaml` — API contract (source of truth)
- `lib/api-client-react/src/generated/` — generated hooks (do not edit)

## OOP Concepts Demonstrated

- **Encapsulation**: Private fields + getters/setters in all model classes
- **Inheritance**: `Person → Staff → Doctor` and `Person → Staff → Nurse`
- **Polymorphism**: `showInfo()` overridden in Patient, Doctor, Nurse
- **Abstraction**: `Person` and `Staff` are abstract classes
- **Singleton Pattern**: `Hospital.getInstance()` — only one hospital object exists

## AI Features

- **Symptom Checker** (`SymptomChecker.java`): Rule-based expert system — maps symptoms to possible diseases + specialist recommendations
- **Risk Scorer** (`RiskScorer.java`): Weighted scoring model — computes patient risk (LOW/MEDIUM/HIGH/CRITICAL) based on age, disease, and status

## Architecture decisions

- Backend is pure Java with no framework — uses `com.sun.net.httpserver.HttpServer` (built-in, beginner-friendly)
- Gson serializes `toMap()` results from each model class (not direct field access) for controlled JSON output
- API routes are registered as context paths on the HttpServer; handlers parse path params manually
- Maven Shade Plugin builds a fat JAR so no classpath management needed at runtime
- After any Java code change, must rebuild: `cd artifacts/hospital-java && mvn -q package -DskipTests`

## Gotchas

- **After editing Java files**: Must rebuild the JAR with `mvn -q package -DskipTests` then restart the `API Server` workflow
- **Data is in-memory**: Restarting the Java server resets all data to sample data
- `pnpm --filter @workspace/api-spec run codegen` regenerates the frontend API hooks from the OpenAPI spec

## User preferences

- Java is the primary backend language (student OOP project)
- Backend and frontend kept strictly separate
- Code comments explaining OOP concepts for learning purposes

## Product

Hospital admin dashboard. Manage patients, doctors, appointments, and bills. AI symptom checker and patient risk assessment. Real-time dashboard with stats.
