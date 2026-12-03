# Village history, landmarks and cultural heritage

All paths are relative to `/api/v1/villages/{villageId}`. Reads are public. Writes use the application's current HTTP Basic authentication.

| Method and path | Request body | Successful response |
| --- | --- | --- |
| `GET /history` | None | `200` with village ID, overview and its source ID when present, and a list of events |
| `PUT /history` | `overview` and optional `sourceId` | `200` with the updated history |
| `POST /history/events` | `title`, optional `description`, `eventYear`, `period`, and `sourceId` | `201` with the created event and its ID |
| `GET /landmarks` | None | `200` with a list of landmarks |
| `POST /landmarks` | `name`, `type`, optional `description` and `sourceId` | `201` with the created landmark |
| `GET /heritage` | None | `200` with a list of cultural heritage items |
| `POST /heritage` | `name`, `type`, optional `description` and `sourceId` | `201` with the created cultural heritage item |

Titles and names are limited to 255 characters, landmark and heritage types to 50, and an event's period to 100. Types are text labels. Use `period` for approximate dates and omit unknown fields. Separate historical claims can be recorded as separate events with their own sources. The overview is a single editorial summary. A PUT replaces it and clears the source association when `sourceId` is omitted.

Invalid request bodies return `400`, unauthenticated writes return `401`, and a missing village or supplied source returns `404`. A village without recorded history returns an empty events array. The feature records the authenticated actor and timestamp of successful writes in the same database transaction as the change.
