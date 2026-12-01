# ADR: External provider isolation

Status: Proposed documentation; confirm with module owner.

## Context
Qaryati requires maintainability, reliability and trustworthy village information.

## Decision
Use a geocoding port and adapter with bounded timeouts, caching and rate limits.

## Alternatives and consequences
Direct provider calls are simpler initially but spread provider dependencies; cached results can become stale.
