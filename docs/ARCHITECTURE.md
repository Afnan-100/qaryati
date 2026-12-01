# Qaryati architecture

Qaryati is an API-centric knowledge platform for Palestinian villages. The documented baseline uses Java, Spring Boot, Maven, a relational database, JPA and Flyway. A modular monolith keeps deployment simple while separating domain responsibilities.

```mermaid
flowchart TD
 Client --> API[Versioned REST controllers]
 API --> Security[Security and validation]
 Security --> Services[Module application services]
 Services --> Domain[Domain rules]
 Services --> Repositories[JPA repositories]
 Repositories --> DB[(Relational database)]
 Services --> Port[Geocoding port - planned integration]
 Port --> Adapter[External provider adapter]
 Adapter --> Provider[Mapping provider]
```

Baseline modules: village, population, shared. Target modules: geography, heritage, community and audit/security. Confirm final names and implementation against the merged repository. Controllers should delegate business rules to services; DTOs isolate HTTP contracts; repositories own persistence. Transactions should cover related writes and audit records. Shared error handling should avoid exposing internal exceptions.

Security target: authenticated writes, role-based authorization and attributable audit records. Confirm actual roles and authentication mechanism with the security owner. External integration target: bounded timeouts, provider abstraction, rate limits and caching; verify actual configuration before documenting values.
