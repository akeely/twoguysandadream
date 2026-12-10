# Two Guys and a Dream

A fantasy sports auction website.

## Local development

The fastest way to run the application locally is with the `local` Spring profile. It uses Docker for MySQL and for
a mock OAuth provider (WireMock), so no Google credentials or deployment are needed.

Prerequisites: Docker with Compose, Java 25, Maven, and Node.js 20+.

1. Start MySQL and WireMock:

   ```sh
   docker compose up -d --wait
   ```

   - MySQL listens on `localhost:3306` with `root`/`root` and an empty `auction` database.
   - WireMock listens on `localhost:8081` and stands in for Google's OAuth endpoints.

2. Run the backend:

   ```sh
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

   Flyway creates the schema and seeds three demo users: `admin@example.com` (an administrator),
   `user@example.com`, and `second@example.com`.

3. Run the frontend from the `twoguysandadream-js` repository:

   ```sh
   npm install
   npm run dev
   ```

4. Open <http://localhost:3000/local/login> and choose a user.

The Vite dev server proxies `/api`, `/local`, `/oauth2`, `/login/oauth2`, and `/logout` to
`http://localhost:8080` (override with `VITE_DEV_API_TARGET`), so the browser, session cookie, and OAuth redirects
all stay on `localhost:3000`.

Signing in as `admin@example.com` shows the **Admin Tools** link and enables `/admin`. Sign in as a regular user to
confirm the link is hidden and the admin API returns 403. To make another user an administrator:

```sql
UPDATE passwd SET is_admin = TRUE WHERE email = 'user@example.com';
```

Stop the containers with `docker compose down` (add `-v` to delete the database volume). The `local` profile
disables CSRF because the Vite dev page ships a placeholder token; do not use that profile in production.

## Manual database setup

The following steps are only needed if you do not want to use Docker.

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
