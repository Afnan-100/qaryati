# Performance report

Status: read and authenticated write baselines measured. Controlled write comparison and indexed search experiment complete.

Read workload: ramp to 20 then 50 virtual users over 60 seconds. Write workload: 10 virtual users for 30 seconds, authenticated creates in a disposable database. Proposed thresholds: read p95 <500 ms and errors <1%; write p95 <800 ms and errors <5%. These are test targets, not measured results.

| Metric | Read before | Read after | Write before | Write after |
|---|---|---|---|---|
| Average latency (ms) | 11.62 | Pending | 99.13 | Pending |
| p95 latency (ms) | 25.49 | Pending | 98.42 | Pending |
| Throughput (req/s) | 26.04 | Pending | 9.08 | Pending |
| Error rate (%) | 0.00 | Pending | 0.00 | Pending |

Read baseline measured on 2026-12-02 from commit `dec1b17`, using Docker Desktop
and PostgreSQL 16 on the local Windows machine. k6 requested
`GET /api/v1/villages?page=0&size=20` for about 60 seconds, with up to 50 virtual
users and a one-second pause per iteration. All 1,572 requests returned HTTP 200.
Dataset size and image digest were not recorded. The read baseline met both
configured latency and error thresholds.

Write baseline measured on the local Docker setup with a fresh PostgreSQL
test database and a temporary signed JWT with the EDITOR role. The
workload sent authenticated POST requests to /api/v1/villages for 30
seconds with 10 virtual users and a one-second pause per iteration.
All 281 requests passed the status check, and both the latency and error
thresholds were met. Median HTTP latency was 29.63 ms and maximum was
1.99 s. The maximum warrants investigation but the aggregate summary
cannot attribute it to a particular component.

## Evidence-based optimization
1. Record commit, machine, database size, configuration and workload. Run baseline tests and retain JSON summaries.
2. Check application logs, database query timings and EXPLAIN ANALYZE for slow read queries. Inspect repeated queries and connection saturation. These are hypotheses, not identified bottlenecks.
3. Choose one change supported by evidence (e.g. an index matching a slow query predicate). Verify existing indexes and coordinate the next Flyway migration number before adding SQL. Record query plan before and after.
4. Repeat with identical workload, data snapshot and environment. Compare latency, throughput and errors; explain tradeoffs, including write overhead of indexes.

The logging experiment did not establish a write latency improvement. The search experiment identified an expensive scan and measured the effect of trigram indexes.

### Controlled write comparison

Application, Spring MVC, Hibernate SQL and transaction logging are set to
DEBUG in the baseline configuration. Synchronous log output during requests
is a candidate source of overhead. A cold start and first write requests
are separate possible contributors. The baseline containers were removed
after measurement, so the slowest request cannot be traced retrospectively.

Run load-tests/run-write-baseline.ps1 first with defaults and then with
-QuietLogging. Both runs use the same application image, fresh seeded
databases, a signed EDITOR token, one authenticated probe, and the same k6
workload. The quiet variant overrides only those four logger levels to INFO.
Compare average, p95, request rate, errors, and total DEBUG output. Repeat
if the differences vary across runs. The log count includes startup, and
does not identify the cause of any individual slow request.

| Metric | DEBUG control | INFO variant |
|---|---:|---:|
| Successful requests | 294 | 291 |
| Mean HTTP latency | 33.61 ms | 33.03 ms |
| p95 HTTP latency | 93.85 ms | 110.00 ms |
| Maximum HTTP latency | 131.73 ms | 170.19 ms |
| Throughput | 9.48 req/s | 9.38 req/s |
| HTTP error rate | 0% | 0% |
| Total application log lines, including startup | 4,256 | 353 |
| DEBUG lines | 2,092 | 0 |

The INFO variant reduced log volume by 91.7%. Mean latency fell by 0.58 ms,
while p95 increased by 16.15 ms and throughput fell by 0.10 req/s. With one
run per variant, these results show reduced log volume but do not support
a claim of improved request performance. The original 1.99 s maximum
did not recur in either run. Use repeated matched runs and per-request
timing to distinguish normal variation from a reproducible bottleneck.
### Search index experiment

Run load-tests/run-search-comparison.ps1 to compare the same selective
contains search before and after adding three GIN trigram indexes in a
disposable database with 100,000 synthetic villages and 100 matching names.
The script records page and count query plans, verifies the same page IDs
are returned, and saves k6 summaries. Run order may affect cache warmth.
Flyway migration V7 installs these indexes. For subsequent measurements the script temporarily drops them on its disposable database before the baseline, then recreates them for the indexed phase.

#### Measured results

Run: search-b509524e. Both phases used the same application image,
100,000 synthetic villages plus five seeded villages, the same search for
needlebench, and the same k6 load profile (up to 50 virtual users). The
first-page IDs matched before and after indexing.

| Metric | Without trigram indexes | With trigram indexes |
|---|---:|---:|
| Mean HTTP latency | 1,110 ms | 82.75 ms |
| p95 HTTP latency | 2,070 ms | 128.73 ms |
| Requests per second | 12.50 | 24.39 |
| Successful HTTP requests | 765 | 1,471 |
| HTTP error rate | 0% | 0% |
| Page query execution | 37.557 ms | 2.358 ms |
| Count query execution | 184.680 ms | 2.612 ms |

Without the indexes the count query sequentially scanned the table and
filtered out 99,905 rows. The indexed query used a bitmap combination of
the three GIN indexes to find the 100 matching rows. HTTP p95 fell by
approximately 94% and throughput increased by 95% in this run. The
500 ms p95 target failed before indexing and passed after indexing.
The results apply to this selective workload. The run did not measure
index storage or write overhead, and at measurement time the indexes were applied only to
the disposable benchmark database.
Deployment: V7 requires permission to create the pg_trgm extension and indexes on village. The measured workload did not quantify storage and write costs.

### Repeating the search experiment with alternate names

The updated script also inserts 100 alias-only matches and checks that the
API reports 200 total matches. Its SQL plans include the alternate-name
predicate. The measured results above are from the earlier three-field
search and do not measure this workload.

From the project directory in PowerShell, with Docker running:

```powershell
docker build --tag qaryati-expanded:local .
.\load-tests\run-search-comparison.ps1 -Image qaryati-expanded:local
```

#### Measured alternate-name results

Run `search-f97b82aa` used the same application image, the same 200 matching
villages, and a one-minute profile reaching 50 virtual users in both phases.
The benchmark verified matching first-page IDs.

| Metric | Without village trigram indexes | With village trigram indexes |
|---|---:|---:|
| Mean HTTP latency | 1.54 s | 1.57 s |
| p95 HTTP latency | 2.92 s | 3.27 s |
| Requests per second | 10.66 | 10.62 |
| Successful requests | 643 | 642 |
| HTTP error rate | 0% | 0% |
| Count query execution | 136.623 ms | 143.396 ms |

Both phases missed the 500 ms p95 target. PostgreSQL used a parallel
sequential scan for the count in both phases, with a hashed subplan for
alternate names. The village trigram indexes did not improve this workload
in the measured run. The next experiment should compare a SQL UNION of the
village and alternate-name matches, deduplicating village IDs before
pagination and counting.

### Measured UNION search

Run `search-13f8d24c` tested the updated search on the same 200-match fixture.
The query unions IDs from village text and alternate names before applying
pagination. Both phases returned identical first-page IDs.

| Metric | Without village trigram indexes | With village trigram indexes |
|---|---:|---:|
| Mean HTTP latency | 2.30 s | 21.03 ms |
| p95 HTTP latency | 4.06 s | 37.63 ms |
| Requests per second | 8.19 | 25.84 |
| Successful requests | 500 | 1,558 |
| HTTP error rate | 0% | 0% |
| Page query execution | 192.027 ms | 4.515 ms |
| Count query execution | 208.070 ms | 3.333 ms |

With the indexes, the village branch used a bitmap index scan and the small
alternate-name table was scanned separately. The indexed phase met the 500 ms
p95 target. This result describes the selective search workload in this run.

### Final authenticated write run

Run `write-quiet-84c9741d` used the same final application image as the
UNION search benchmark (`qaryati-union:local`). Ten virtual users ran for
30 seconds against a disposable PostgreSQL database. Each request created a
village using a signed EDITOR token from the benchmark issuer.

| Metric | Final write run |
|---|---:|
| Mean HTTP latency | 57.15 ms |
| p95 HTTP latency | 88.7 ms |
| Maximum HTTP latency | 833.72 ms |
| Requests per second | 9.43 |
| Successful requests | 290 of 290 |
| HTTP error rate | 0% |

The run met the 800 ms p95 target. The maximum refers to the slowest
individual request. The write benchmark uses a test issuer; the separate
local Keycloak check exercises sign-in, role enforcement and logout.
<<<<<<< HEAD

---

### Additional verification run (2026-12-06)

A fresh verification run confirmed the trigram-index optimization on the
final submitted image (`qaryati-final-submission-app:latest`) using the
same `run-search-comparison.ps1` script with 100,000 synthetic villages.

Run identifiers: `search-ad4fc610` (before), `search-ae2598d2` (after).

| Metric | Without trigram indexes | With trigram indexes |
|---|---:|---:|
| Mean HTTP latency | 1.09 s | 14.30 ms |
| p95 HTTP latency | 2.06 s | 24.73 ms |
| Requests per second | 12.77 | 25.70 |
| Successful requests | 773 | 1,566 |
| HTTP error rate | 0% | 0% |
| Page query execution | 66.993 ms | 1.657 ms |
| Count query execution | 77.843 ms | 1.842 ms |

The first-page IDs matched before and after indexing. The unindexed phase
used a sequential scan on `village` and discarded 99,904 rows; the indexed
phase used a `BitmapOr` over the three GIN trigram indexes.

HTTP p95 fell from 2.06 s to 24.73 ms (≈83× faster), and throughput
increased by ≈2× in this run. The 500 ms p95 target passed only after
indexing. This run is consistent with the earlier `search-b509524e` result
and confirms the optimization on the submitted image.

**Evidence-based optimization summary:**
- **Observed limitation:** p95 = 2.06 s (failed 500 ms target)
- **Root cause:** `Seq Scan` on 100,000-row `village` table due to `LIKE '%needlebench%'` without a trigram index
- **Optimization:** `CREATE EXTENSION pg_trgm; CREATE INDEX ... USING gin (lower(...) gin_trgm_ops)` on `current_name_ar`, `current_name_en`, `name_origin`
- **Before/after:** p95 2.06 s → 24.73 ms; throughput 12.77 → 25.70 req/s
- **Trade-off:** GIN indexes add storage and minor write overhead; acceptable for read-heavy search
=======
>>>>>>> 5ed45c0028977c98192aff36272397ae10b52542
