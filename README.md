# Two Guys and a Dream

A fantasy sports auction website.

## Database Setup

- Install MySQL 8.
- Create the schema `auction`.
- Apply the database script `src/test/resources/database_dump.sql` to `auction`. This is the V1.0 schema.
- Database credentials are not checked in. The `dev` profile uses `root`/`root` for a local database; otherwise set
  `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.
- The remaining Flyway migrations run when the application starts. The first time, baseline Flyway at the dumped
  version: `mvn spring-boot:run -Dspring-boot.run.profiles=dev -Dspring-boot.run.arguments="--spring.flyway.baseline-on-migrate=true --spring.flyway.baseline-version=1.0"`.
- After that, build and run the application: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`.

## Tests

- Run the tests with `mvn test`.
- The database and application tests run against MySQL 8.4 using Testcontainers, so Docker (or Podman) must be
  running.
- For Podman, point Testcontainers at the Podman machine's socket, e.g. for a rootful machine:
  `DOCKER_HOST=unix://$(podman machine inspect --format '{{.ConnectionInfo.PodmanSocket.Path}}') TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/run/podman/podman.sock mvn test`.
