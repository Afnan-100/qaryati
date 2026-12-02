# Qaryati – Part 5

Performance testing and engineering documentation contribution. Copy these files into the existing repository; do not replace the team's README or existing ADRs. Link these documents from the main README.

- [Architecture](docs/ARCHITECTURE.md)
- [Conceptual ERD](docs/ERD.md)
- [API documentation workflow](docs/API_DOCUMENTATION.md)
- [Performance report](docs/PERFORMANCE_REPORT.md)
- [ADRs](docs/adr/)

## Local execution (Windows PowerShell)
From the existing project root, inspect compose.yaml, .env.example and pom.xml. Use the team's configured environment; if applicable:

```powershell
Copy-Item .env.example .env
 docker compose up -d postgres
 .\mvnw.cmd spring-boot:run
```
In a separate terminal install k6 (`winget install k6 --source winget`), reopen terminal, then:

```powershell
k6 run --summary-export=read-before.json load-tests/read-load-test.js
$env:ALLOW_WRITES='yes'
$env:RUN_ID='baseline01'
$env:AUTH_TOKEN=Read-Host 'Test bearer token'
k6 run --summary-export=write-before.json load-tests/write-load-test.js
Remove-Item Env:AUTH_TOKEN
```
Use a disposable database only. For Basic authentication use BASIC_AUTH containing base64 username:password instead. Confirm request schema and paths; override WRITE_PAYLOAD with a JSON string containing __ID__ where unique values are required. Restore equivalent database state before repeating after optimization; use a new RUN_ID and export read-after.json/write-after.json. Do not commit secrets or sensitive output.

## Git
From the existing repository, update develop, create a feature branch, copy files, inspect git diff and commit focused changes. Open a pull request to the team's agreed integration branch.

## Completion status
This package is based on the supplied project discussion, not the actual source tree. Scripts have not been run against the application. API export, physical ERD verification, confirmed ADRs, measured results and evidence-based optimization remain necessary before claiming completion.
