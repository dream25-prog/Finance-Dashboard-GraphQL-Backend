# Finance Dashboard GraphQL Backend

I built this project as a Java 21 backend for a finance dashboard system using Spring Boot and GraphQL. I used a single local SQLite database file for persistence and included JWT authentication, role-based access control, pagination, search, soft delete, dashboard summary analytics, and a small browser UI for quick testing.

## Stack

- Java 21
- Spring Boot 3
- Spring GraphQL
- Spring Data JPA
- Spring Security
- SQLite
- JWT
- Maven
- JUnit 5
- Mockito

## Core Features

- I exposed a GraphQL API for authentication, users, records, and dashboard summary
- I implemented JWT-based authentication
- I enforced role-based authorization for `VIEWER`, `ANALYST`, and `ADMIN`
- I added record creation, update, retrieval, filtering, and soft delete
- I supported pagination and search for record listing
- I added dashboard summary data with totals, trends, and recent activity
- I built a browser-based frontend at `/` for manual testing
- I wrote unit tests for services and GraphQL resolvers

## Project Structure

- `src/main/java/com/financedashboard/resolver`
  GraphQL resolver layer
- `src/main/java/com/financedashboard/infrastructure/graphql`
  request context, runtime wiring, gateways, validation, and execution support
- `src/main/java/com/financedashboard/service`
  business logic and access control
- `src/main/java/com/financedashboard/repository`
  persistence layer
- `src/main/java/com/financedashboard/domain`
  JPA entities and enums
- `src/main/resources/graphql/schema.graphqls`
  GraphQL SDL schema
- `src/main/resources/static/index.html`
  lightweight frontend for testing the backend

## Database

I use a single file-based SQLite database.

Database file:

- `data/finance-dashboard.db`

Datasource:

```text
jdbc:sqlite:./data/finance-dashboard.db
```

I chose this setup so the project can run without a separate database server.

## Run The Project

Build the project:

```powershell
mvn clean package
```

Run the application:

```powershell
mvn spring-boot:run
```

Open these URLs:

- Frontend: `http://localhost:8080/`
- GraphQL endpoint: `http://localhost:8080/graphql`
- GraphiQL: `http://localhost:8080/graphiql`

## Seed Users

When the database is empty, I seed these default users:

- `admin@finance.local / Admin@123`
- `analyst@finance.local / Analyst@123`
- `viewer@finance.local / Viewer@123`

## Role Behavior

- `VIEWER`
  can access dashboard summary and self information
- `ANALYST`
  can access dashboard summary, self information, and record queries
- `ADMIN`
  can manage records, view users, and create users

## Frontend

I added a browser UI at `http://localhost:8080/` that supports:

- login with seeded accounts
- JWT storage in the browser
- fetching `me`
- loading dashboard summary
- record queries with pagination and search
- listing users as admin
- creating records as admin
- inspecting raw GraphQL responses

## Example GraphQL Mutation

```graphql
mutation {
  login(input: {
    email: "admin@finance.local",
    password: "Admin@123"
  }) {
    token
    user {
      id
      name
      role
    }
  }
}
```

## Main GraphQL Operations

Queries:

- `me`
- `users`
- `records(filter: RecordFilterInput)`
- `record(id: ID!)`
- `dashboardSummary`

Mutations:

- `login`
- `registerUser`
- `createRecord`
- `updateRecord`
- `deleteRecord`

## Testing

Run tests with:

```powershell
mvn test
```

My current automated coverage includes:

- service tests for auth, access control, and record behavior
- resolver tests for GraphQL delegation, validation, and cache invalidation

Test files:

- `src/test/java/com/financedashboard/service`
- `src/test/java/com/financedashboard/resolver`

## Notes

- I use SQLite as the only active database
- Existing data remains in `data/finance-dashboard.db` until that file is deleted
- If the database file is removed, the app seeds fresh default data on next startup
