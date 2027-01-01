# ERASM · Enterprise Resource Allocation & Skill Management System

Vikas C · Computer Science Engineering · Vidyavardhaka College of Engineering · EK27

[Repository](https://github.com/Vikas-C031/ERASM-FullStack) · [Project report](docs/ERASM-Project-Report.pdf) · [Verification](docs/verification.md) · [JUnit cases](docs/JUnit-report.md)

Spring Boot 3.5 serves the web application and REST API on one port. MySQL stores all business data. The frontend needs no Node installation.

## Start locally

Use JDK 21 or newer for virtual threads (tested with JDK 25). Java 17 falls back to platform threads. Use a running MySQL 8+ server. From the ERASM-FullStack directory run the following in a private terminal for a fresh installation. The SQL file creates erasm_db, its tables and five roles. For an existing installation back up the database first and skip the SQL import. Hibernate updates the schema at startup, so the database user needs schema modification permissions.

```sh
mysql -u root -p < sql/erasm.sql
export SPRING_DATASOURCE_USERNAME=root
printf 'MySQL password: '
read -rs SPRING_DATASOURCE_PASSWORD
export SPRING_DATASOURCE_PASSWORD
export ERASM_SETUP_KEY="$(openssl rand -hex 32)"
printf '\nFirst admin key: %s\n' "$ERASM_SETUP_KEY"
./mvnw spring-boot:run
```

Alternatively run `java -jar erasm.jar` from the submission archive with the same environment. Use mvnw.cmd on Windows. The default URL is jdbc:mysql://localhost:3306/erasm_db. Override SPRING_DATASOURCE_URL for another instance. Keep credentials outside source control.

1. Open http://localhost:8080/ and select account creation. Enter the private setup key for the first administrator. This field appears only when the server has a key of at least 24 characters and no admin account exists.
2. Stop the server, run `unset ERASM_SETUP_KEY` and restart. Public registration creates an employee and a login together. Sign in with username and password. Employee IDs are generated automatically.
3. As administrator, edit employee roles in Employees to grant manager or auditor access. Use Users to link accounts to existing employee records. Sign in again after changing roles.
4. Add skills and employee experience. Create a project as a delivery manager, specify skill requirements and submit the request. As a resource manager review and approve it, then assign qualified staff to each requirement within project dates. Mark the request allocated once staffed.
5. Log daily hours in Timesheets. Check Reports for hours, capacity, skills and projects. Auditors can review reports and audit history.

The default signing key changes at restart. Logout revocation is held in one server process. Keep this configuration local to one application instance.

## Tests and API examples

Create a separate empty schema with `mysql -u root -p -e 'CREATE DATABASE erasm_qa_local'`. Use the same credentials as above with access to this test schema.

```sh
export ERASM_TEST_URL=jdbc:mysql://127.0.0.1:3306/erasm_qa_local
./mvnw test
./mvnw -DskipTests package
```

The MySQL tests require a local erasm_qa_ schema and are skipped without the test URL. See target/surefire-reports for results. Import the JSON in postman/ and set username and password privately. Run Login to obtain a bearer token. Adapt sample record IDs, dates, roles and request status to your own database. The collection includes write and delete operations. Use disposable data.
