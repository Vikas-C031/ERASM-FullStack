# Verification record

The [JUnit report](JUnit-report.md) lists individual cases. JaCoCo measured 1,682 covered lines and 169 missed lines (90.87%) across application classes. The submission archive includes the HTML coverage report in coverage/index.html.

## Installation and browser checks

- Imported sql/erasm.sql twice into a clean MySQL schema. Verified 12 tables and five roles.
- Started Spring against a copy of the original ten-table structure with a synthetic employee. Verified the employee survived and the added tables and roles appeared.
- Started the packaged JAR against a separate empty database. Used Chrome and API fixtures to create the first admin, verify role menus, staff two skill requirements, check saved hours and view reports. Checked a 390-pixel viewport.
- Matched 103 unique HTTP method and path pairs from Spring controller annotations against Postman examples. This checks route coverage. Individual Postman examples depend on seeded data and permissions.

## Local workload

MySQL 9.7 with 1,050 distinct synthetic accounts. Each row contains 1,050 requests. Latencies are milliseconds.

| Operation | Parallel requests | Median | p95 | Maximum | Failures |
|---|---:|---:|---:|---:|---:|
| Login | 6 | 78 | 88 | 190 | 0 |
| My profile | 32 | 8 | 25 | 116 | 0 |
| My skills | 32 | 8 | 28 | 75 | 0 |
| My assignments | 32 | 10 | 19 | 57 | 0 |
| My timesheets | 32 | 9 | 21 | 50 | 0 |

These local reads used small or empty employee histories.

## Synchronized load test

Each run used 1,000 distinct employees with one HTTP keep-alive agent each on loopback. After warming the connections, the driver dispatched each burst in 7–12 ms and waited for all responses before the next burst. Each user read their profile, skills, assignments and timesheets in rotation, saved a workday and checked its presence. Both runs completed 7,000 measured requests each with zero errors. Times below are milliseconds from the burst start.

| Burst | Baseline p95 | Updated median | Updated p95 | Updated maximum |
|---|---:|---:|---:|---:|
| Login | 11992 | 6278 | 11467 | 11992 |
| Mixed reads 1 | 464 | 325 | 426 | 427 |
| Mixed reads 2 | 308 | 172 | 322 | 323 |
| Mixed reads 3 | 290 | 377 | 383 | 383 |
| Mixed reads 4 | 286 | 169 | 277 | 285 |
| Timesheet writes | 354 | 371 | 378 | 378 |
| Verify saved entries | 311 | 251 | 320 | 327 |

The updated build reuses the JWT parser, limits concurrent login checks to the JVM processor count and removes redundant informational login logging. BCrypt strength and database auditing are unchanged. Some read and write percentiles rose between runs. This single comparison cannot establish a repeatable speedup. Login exceeds the two-second goal under a synchronized burst. Provision additional CPU and retest before claiming that target. These results cover short API bursts with small histories, excluding sustained traffic, dashboards and browser rendering.

### Repeat with disposable data only

Use an isolated local MySQL server with an empty erasm_qa_load database. Start the JAR with SPRING_DATASOURCE_URL pointing to that schema, SERVER_ADDRESS=127.0.0.1 and SERVER_PORT=18124. After startup, run `QA_MYSQL_SOCKET=/path/to/test/mysql.sock node scripts/load.mjs` with the mysql client on PATH and root credentials configured for the isolated socket. The script creates accounts, audit records and timesheets. Each run adds data. Confirm the application and socket both point to the disposable instance.
