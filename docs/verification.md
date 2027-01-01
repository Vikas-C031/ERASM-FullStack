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

The release JAR ran on JDK 25 and MySQL 9.7. The driver warmed 1,000 HTTP connections and dispatched each release burst in 7–13 ms. Each employee logged in, read their profile, skills, assignments and timesheets in rotation, saved a workday and verified it. Both configurations completed 7,000 measured requests each without errors. Times are milliseconds from burst start.

| Burst | Platform threads p95 | Virtual threads median | Virtual threads p95 | Virtual threads maximum |
|---|---:|---:|---:|---:|
| Login | 10485 | 6134 | 11489 | 12014 |
| Mixed reads 1 | 365 | 325 | 436 | 449 |
| Mixed reads 2 | 381 | 238 | 355 | 366 |
| Mixed reads 3 | 258 | 221 | 328 | 338 |
| Mixed reads 4 | 230 | 250 | 361 | 434 |
| Timesheet writes | 347 | 239 | 313 | 321 |
| Verify saved entries | 198 | 216 | 291 | 296 |

A separate signed-in client requested its profile during the burst with 300 ms between responses and the next request. With platform threads it completed six probes and waited up to 8,892 ms. With virtual threads it completed 32 probes and waited at most 279 ms. The server emitted 1,001 successful login messages at INFO, including the probe account, without user details.

Virtual threads kept existing sessions responsive in this comparison. They did not accelerate password verification. Login p95 increased by about one second in this pair of runs. The two-second target remains unmet for simultaneous password logins. The machine completed roughly 83 logins per second over the burst. Completing 1,000 in two seconds requires at least 500 per second. Retest on higher CPU capacity with the same BCrypt settings. These short local bursts exclude sustained traffic, large histories, dashboard load and browser rendering.

### Repeat with disposable data only

Use an isolated local MySQL server with an empty erasm_qa_load database. Start the JAR with SPRING_DATASOURCE_URL pointing to that schema, SERVER_ADDRESS=127.0.0.1 and SERVER_PORT=18124. After startup, run `QA_MYSQL_SOCKET=/path/to/test/mysql.sock node scripts/load.mjs` with the mysql client on PATH and root credentials configured for the isolated socket. The script creates accounts, audit records and timesheets. Each run adds data. Confirm the application and socket both point to the disposable instance.
