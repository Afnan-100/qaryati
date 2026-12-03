# Security, provenance, and audit

## Running the backend

Use Java 21 and Docker. Start PostgreSQL with `docker compose up -d postgres` and run
`./mvnw spring-boot:run` (Windows: `.\mvnw.cmd spring-boot:run`).
Run the unit and PostgreSQL integration tests with `./mvnw -B verify`
(Windows: `.\mvnw.cmd -B verify`). GitHub Actions runs the same Maven checks
on pull requests and pushes to develop and main.

## Authentication and roles

Configure a trusted OpenID Connect provider to issue JWT access tokens with a
stable `sub` and a signed `roles` array. Configure Qaryati using:

- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` with the provider's issuer URL.
- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_AUDIENCES` with the API's audience.

Send the access token in `Authorization: Bearer <token>`. The identity provider
handles sign-in and token issuance. With no issuer configured, protected requests
are denied. The temporary Basic Auth credentials were removed.

| Role | Access |
| --- | --- |
| Anonymous | Existing village GET endpoints, source lookup, and application health |
| EDITOR | Create and update villages, add names and population records, register sources |
| REVIEWER | Editor access plus village status changes, deletion, population review, and audit reads |

Account creation, updates, deletion, and role assignment are performed in the
identity provider by its administrators. Qaryati derives permissions from the
signed roles claim in the access token. Role changes are reflected when the
provider issues a new token. Log out through the provider and clear the access
token from the client. An already-issued access token may remain usable until
its expiry under stateless JWT validation.

For end-to-end acceptance with the team's provider, verify successful and
rejected sign-in, logout, role assignment by an administrator, rejection of
role changes by an ordinary user, and rejection of an expired access token by a
protected Qaryati endpoint. The Maven integration tests exercise API access
with a mocked JWT decoder and cannot verify provider-side account operations.

## Population data

1. Register a source with `POST /api/v1/sources` and a JSON body such as
   `{"title":"Population census","url":"https://example.org/census","publicationYear":2020}`.
2. Add an observation with `POST /api/v1/villages/{villageId}/population` and a
   JSON body such as `{"population":900,"referenceYear":2020,"sourceId":1}`.
3. Read observations with `GET /api/v1/villages/{villageId}/population`. Different
   numbers for the same village and year produce `conflictingValues: true`.
   The API retains every observation and marks unsourced observations with
   `missingSource: true`. If the number is unknown, leave the observation absent.
   Zero denotes a known population of zero.
4. A reviewer selects a sourced observation with
   `PUT /api/v1/villages/{villageId}/population/{recordId}/verification`.
   This replaces the previous selection for that year. Differing observations
   remain visible and the conflict marker continues to indicate disagreement.

The population API exposes the source ID, title, and URL. Village creation and
updates and alternate-name creation also accept an optional `sourceId`. The
citation is stored with the audit event for that specific change. Look up a
registered citation with `GET /api/v1/sources/{id}`. If an older year already
had several verified observations, migration returns them to manual review.

## Audit history

PostgreSQL records inserts, updates, and deletes on villages, alternate names,
sources, and population records in the same transaction as each change.
Reviewers can read the latest 100 events at `GET /api/v1/audit`. Each event
contains its timestamp, actor, record ID, operation, and available before/after
snapshots as JSON strings. Background changes are attributed to `system`.
Flyway does not invent history for records that predate the audit migration.
