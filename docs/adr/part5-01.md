# ADR: Modular monolith

Status: Proposed documentation; confirm with module owner.

## Context
Qaryati requires maintainability, reliability and trustworthy village information.

## Decision
Keep domain modules in one deployable Spring Boot application.

## Alternatives and consequences
Microservices introduce network and deployment overhead; enforce package boundaries to limit coupling.
