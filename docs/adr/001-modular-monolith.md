# ADR-001: Use Modular Monolith Architecture

- **Status**: Accepted
- **Date**: 2026-10-14
- **Deciders**: Afnan Abdallah (team lead)

## Context

Qaryati is a knowledge platform for Palestinian villages with multiple
distinct concerns:
- Village identity and administrative data
- Population records with historical provenance
- Heritage, landmarks, and history
- Economy and community facilities
- External API integration (geocoding)
- Data quality, auditing, and provenance

The system must be deliverable by a small academic team within one
semester while demonstrating professional software engineering practices.
The evaluation criteria emphasize architecture quality, modularity, and
clear boundaries.

Two main architectural styles were considered: a microservices
architecture and a modular monolith.

## Decision

We will build the system as a **Modular Monolith** using Spring Boot,
organized into clearly bounded modules:

- `village` — core identity and administrative data
- `population` — historical population records
- `heritage` — history, landmarks, cultural characteristics
- `economy` — agriculture, facilities, community
- `identity` — users, roles, authentication
- `audit` — change history and provenance
- `integration` — external API adapters

Each module has its own internal layers (api, application, domain,
infrastructure) and communicates with other modules only through
well-defined application services or domain events, never by directly
accessing another module's repositories or entities.

## Alternatives Considered

1. **Microservices**: Rejected because:
   - Requires significant operational overhead (service discovery, network
     resilience, distributed tracing) that is unjustified for the project
     scope.
   - Introduces distributed data consistency problems (sagas) that add
     complexity without proportional benefit.
   - Harder to demonstrate to evaluators in a single deployable unit.

2. **Traditional Layered Monolith (no modules)**: Rejected because:
   - Allows unrestricted cross-layer coupling, which conflicts with the
     requirement for high cohesion and controlled coupling.
   - Does not demonstrate architectural thinking as clearly.

## Consequences

### Positive
- Single deployable unit → simple Docker setup, easy CI/CD, easy
  demonstration.
- Strong module boundaries prepare the codebase for potential future
  extraction into microservices if needed.
- Clear ownership per module → simpler for a small team to divide work.
- In-process communication → no network failures between modules.

### Negative
- Requires discipline to avoid breaking module boundaries (mitigated by
  code review and package-private visibility).
- All modules share one deployment lifecycle.
- A bug in one module could affect others at runtime.

### Mitigations
- Enforce module boundaries via package structure and ArchUnit tests.
- Use Spring events for cross-module communication where appropriate.
- Document each module's public API in `docs/architecture.md`.