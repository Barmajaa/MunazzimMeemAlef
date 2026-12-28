# Global search performance profile

## Workload and method

Run the repeatable JVM profile with:

```powershell
.\gradlew.bat :shared:jvmTest --tests 'com.barmajaa.munazzimmeemalef.presentation.screens.GlobalSearchPerformanceTest'
```

The test seeds a temporary on-disk SQLite database with 1,000 companies, 1,000 tasks, 1,000 ideas, and 1,000 jobs (4,000 records total). Tasks and jobs reference the seeded companies; records include representative descriptions, statuses, categories, links, and dates. It closes the seeded connection, opens a new connection, and records the first service pass separately from warm passes. The operating-system file cache is not flushed, so this first-connection sample is not a guaranteed cold-disk measurement.

Each pass measures the four production `SearchService` calls separately from production result mapping and global sorting on `Dispatchers.Default`. Five warm-up passes are followed by 30 measured passes. The test reports first-connection timing and warm p50/p95. The p95 is the nearest-rank value (`ceil(0.95 * n)`).

For first-page rendering, the test uses the warm 4,000-result model, applies the real blank-query/all-types filter and first-page selection, then composes the production result-list and card components in a 1,000 × 700 dp English/light theme. Five warm-up compositions precede 30 measured keyed compositions; each sample ends after Compose is idle and the first card is visible in the semantics tree.

The test prints OS, architecture, Java version, and available processor count with the timing record. Gradle captures the line in the JUnit XML `system-out` at `shared/build/test-results/jvmTest/TEST-com.barmajaa.munazzimmeemalef.presentation.screens.GlobalSearchPerformanceTest.xml`. JVM/desktop Compose semantics timing is a repeatable regression signal, not a substitute for profiling a packaged build on each supported device.

## Budgets

For this 4,000-record workload, enforce these warm p95 limits:

| Measure | Budget |
| --- | ---: |
| Search loading: four service reads + mapping/global sort | ≤ 1,000 ms |
| First-page Compose render: 40 cards to first visible card after idle | ≤ 250 ms |

The test asserts both budgets so a future regression fails the targeted profile run.

## Reference run

Recorded on 1448-07-18, Windows 11 x64, Java 25.0.5, 20 logical processors; 30 warm samples:

| Measure | First connection | Warm p50 | Warm p95 | Budget |
| --- | ---: | ---: | ---: | ---: |
| Four service reads | 31.10 ms | 14.29 ms | 19.63 ms | — |
| Mapping + global sort | 9.00 ms | 2.11 ms | 6.76 ms | — |
| Total search load | 40.10 ms | 16.98 ms | 22.50 ms | 1,000 ms p95 |
| First-page render | — | 12.85 ms | 23.57 ms | 250 ms p95 |

The measured warm p95s were below their budgets. These are one host's reference values; use the test's assertions and output when evaluating other machines.