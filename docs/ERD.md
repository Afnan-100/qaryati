# Conceptual ERD

This is a conceptual model based on the project specification, not a verified physical schema. Reconcile table names, keys, cardinalities and constraints with Flyway migrations.

```mermaid
erDiagram
 VILLAGE ||--o{ VILLAGE_NAME : has
 VILLAGE ||--o{ POPULATION_RECORD : records
 SOURCE ||--o{ POPULATION_RECORD : supports
 VILLAGE ||--o| LOCATION : describes
 VILLAGE ||--o{ HISTORICAL_EVENT : has
 VILLAGE ||--o{ LANDMARK : has
 VILLAGE ||--o{ VILLAGE_COMMUNITY_ITEM : has
 SOURCE o|--o{ VILLAGE_COMMUNITY_ITEM : documents
 VILLAGE ||--o{ AUDIT_RECORD : changes
```
Population records represent a reference year, population value and source. Historical information should retain provenance. Avoid silently replacing conflicting records. Indexes must follow measured query patterns; verify foreign keys and uniqueness rules in the actual migrations.
