# Blow Nexus API · Members

Standalone implementation of the member read endpoints in `API.md`, configured to use PostgreSQL:

- `GET /`: API status landing page and endpoint hints.
- `GET /health`: machine-readable health check.

- `GET /api/v1/members`: page/limit, text search (`q` on name or student ID), department, role and status filters.
- `GET /api/v1/members/:id`: member profile, departments and attendance summary.

The member API uses the shared PostgreSQL tables `users`, `departments`, `department_members`, and `event_registrations`. Run `sql/schema.sql` in the target database to add the member search indexes. The router maps the shared database's Vietnamese role and MSSV column names to the API response format. It can also be mounted into the group's existing Express server with its shared `pool`, `authenticate`, and `requireAdmin` middleware.

## Run standalone

1. Set `DATABASE_URL` in `.env` to the PostgreSQL connection string for your database. For local PostgreSQL, use `postgresql://hthien:YOUR_PASSWORD@localhost:5432/blownexus` and URL-encode reserved characters in the password.
2. Set `JWT_SECRET` to the same secret used by the auth service.
3. Run `sql/schema.sql` in the target database to add the required indexes.
4. Install dependencies with `npm install`.
5. Start with `npm start`.
6. Import `../docs/postman/members.postman_collection.json`, set `baseUrl` and an owner/exec `adminToken`, then run the collection against the shared database. Seed at least 500 members to check the page/search response time.

The API server connects to PostgreSQL; Android must call the API server and must never receive the database URL/password. This change uses the existing API JWT authentication. All database values are parameterized. Page size is capped at 100, and stable ordering by name and ID prevents members from shifting unpredictably between pages.
