# Village geography

- `GET /api/v1/villages/{id}/location` retrieves the saved location.
- `POST /api/v1/villages/{id}/location/geocode?query=...` searches and saves a location.
  An Editor or Reviewer bearer token is required. URL-encode the query.
- A missing village or a provider search without results returns 404.
  Invalid input returns 400, local provider throttling 429, and upstream
  failures 502. Successful writes appear in the reviewer audit history.

The location row stores coordinates, an optional governorate, a display
description, and provider provenance. Geocoding preserves existing nearby
places, elevation, and area. The scalar nearby-places field does not
model relationships or expose an editing endpoint.

Set `GEOCODING_BASE_URL` to change the Nominatim-compatible endpoint and
`GEOCODING_USER_AGENT` to a project-specific identifier. The adapter has a
three-second connection timeout and five-second read timeout, caches up to
256 recent queries for an hour, and limits outbound starts to one per second
per application instance. See ADR-002 for trade-offs.

## Nearby villages

`GET /api/v1/villages/{villageId}/location/nearby` returns village IDs, Arabic
and English names, and straight-line distances in kilometers. Results exclude
the origin and records without coordinates, and are sorted by distance then ID.
Saved location coordinates take precedence over the village's coordinates.

Use `radiusKm` (default 10, greater than 0 and at most 100) and `limit` (default
20, from 1 to 100). An unknown village returns HTTP 404. Invalid bounds return
HTTP 400. An existing village without coordinates returns an empty list.
