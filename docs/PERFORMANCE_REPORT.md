# Performance report

Status: scripts prepared; execution and optimization evidence pending.

Read workload: ramp to 20 then 50 virtual users over 60 seconds. Write workload: 10 virtual users for 30 seconds, authenticated creates in a disposable database. Proposed thresholds: read p95 <500 ms and errors <1%; write p95 <800 ms and errors <5%. These are test targets, not measured results.

| Metric | Read before | Read after | Write before | Write after |
|---|---|---|---|---|
| Average latency (ms) | Pending | Pending | Pending | Pending |
| p95 latency (ms) | Pending | Pending | Pending | Pending |
| Throughput (req/s) | Pending | Pending | Pending | Pending |
| Error rate (%) | Pending | Pending | Pending | Pending |

## Evidence-based optimization
1. Record commit, machine, database size, configuration and workload. Run baseline tests and retain JSON summaries.
2. Check application logs, database query timings and EXPLAIN ANALYZE for slow read queries. Inspect repeated queries and connection saturation. These are hypotheses, not identified bottlenecks.
3. Choose one change supported by evidence (e.g. an index matching a slow query predicate). Verify existing indexes and coordinate the next Flyway migration number before adding SQL. Record query plan before and after.
4. Repeat with identical workload, data snapshot and environment. Compare latency, throughput and errors; explain tradeoffs, including write overhead of indexes.

Observed bottleneck, root cause, actual optimization and results: pending execution. No performance improvement is claimed.
