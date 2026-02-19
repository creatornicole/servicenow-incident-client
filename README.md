# ITSM Beleg

This repository provides a web client to manage incidents in a ServiceNow instance.

---

## Run Application Locally

The application requires both the backend and frontend to be running. Make sure to start the backend before the frontend.

### Backend: Spring Boot

```bash
./gradlew bootRun
```

#### Prerequisites
- Java 25
```bash
java -version
```

---

### Frontend: Angular

- navigate to the Angular project
```bash
cd .\frontend\frontendRest\
```
- install all dependencies
```bash
npm install
```
- change `target` inside `proxy.conf.json` to `http://localhost:8080`
- start the development server (default `http://localhost:4200`)
```bash
npm start
```

#### Prerequisites
- check Node.js
```bash
node -v
```
- check npm
```bash
npm -v
```
- if Angular CLI is not installed globally, install it
```bash
npm install -g @angular/cli
```
- check Angular version
```
ng version
```

---

### Add .env

Create a `.env` file in the project root and define the following variables.

```
SERVICENOW_INSTANCE=
SERVICENOW_USER=
SERVICENOW_PASSWORD=
```

---

## Run Tests

This project provides three types of tests:
- **Unit tests** - verify individual components and methods
- **Integration tests** - validate the interaction between components and services
- **Load tests** - measure performance under simulated traffic

### Unit Tests

#### Run all tests

- executes all tests inside `./src/test/java` (including subfolders like `controller`)
- must be executed from the project root (where `build.gradle.kts` is located)
- generates reports
  - HTML: `./build/reports/tests/test/index.html`
  - XML: `./build/test-results/test/`

```bash
./gradlew test 
```

#### Run a specific test class

```bash
./gradlew test --tests "com.itsm.itsmbeleg.controller.IncidentControllerTest"
```

#### Run a specific test method

```bash
./gradlew test --tests "com.itsm.itsmbeleg.controller.IncidentControllerTest.getIncidents_noParams_callsGetAllIncidents"
```

---

### Integration Test and Load Test

see `USAGE.md` inside `/posttests`