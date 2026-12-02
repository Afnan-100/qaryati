# REST API documentation

Expected base prefix: `/api/v1`. Candidate routes from the project discussion (verify against controllers): GET `/villages?page=0&size=20`, POST `/villages`. Read and write scripts allow overriding paths. The example write body uses nameAr, nameEn and governorate; verify required fields against CreateVillageRequest.

If Springdoc is enabled, export the actual OpenAPI contract:

```powershell
Invoke-WebRequest http://localhost:8080/v3/api-docs -OutFile docs/openapi.json
```

Import that JSON into API-Dog. If unavailable, generate the contract from the merged controllers and DTOs, or ask the team to enable Springdoc. Do not publish guessed schemas as actual contracts.

For each operation document method, path, parameters, request and response schemas, authorization, validation and error examples. Verify 400, 401, 403, 404 and conflict behavior against GlobalExceptionHandler and security configuration. Never publish real credentials or tokens.

## Agriculture, economy, and public facilities

- GET /api/v1/villages/{villageId}/community lists the village records. Optionally filter with ?category=AGRICULTURE, ECONOMY, or FACILITY.
- POST /api/v1/villages/{villageId}/community adds a record. Use an EDITOR or REVIEWER bearer token and send JSON with category, name, optional description, and optional sourceId. Example: {"category":"AGRICULTURE","name":"Olives","sourceId":1}.
- Successful creation returns 201 and the item ID, category, name, description, source ID and creation timestamp. Unauthenticated writes return 401, insufficient roles 403, invalid input 400, and unknown villages or sources 404.
- The shared audit log records the actor, source, and created item. Source details are available at GET /api/v1/sources/{id}.
- Non-test startup imports cited examples for Battir. The clinic record reflects the PCBS community profile and does not assert current operating status.

Startup also loads cited sample details for the existing Nablus, Ramallah,
Hebron, Bethlehem, and Jericho records. The PCBS population entries for 2017
and 2020 are locality-level mid-year projections. The location entries copy
existing project coordinates and identify them as such. Existing saved
locations and historical overviews take precedence.
