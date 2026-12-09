# Pathfinder 2e RPG Manager

Pathfinder 2e RPG Manager is a web application for creating and managing Pathfinder Second Edition characters. It provides account sign-in, character sheets, game statistics, skills, and equipment management in one place. The project is under active development.

## Current Features

- Register and sign in with email and password, or use Google sign-in.
- Create, view, and edit characters, including ancestry, background, class, attributes, level, and hit points.
- Review skill modifiers and proficiency and edit skill proficiency.
- Track carried equipment and Bulk, buy and equip armor, and see the character's Armor Class (AC) calculation.
- View the wallet's equivalent value in gold, silver, and copper pieces.

Combat encounter tracking, conditions, and multiplayer sessions are not implemented yet.

## Technology Stack

| Area | Technologies |
|---|---|
| Front end | Angular 21, TypeScript 5.9, Angular Material/CDK 21, RxJS 7.8 |
| Back end | Java 21, Spring Boot 4.0.5, Spring Web MVC, Spring Data JPA, Spring Security |
| Authentication | JWT access/refresh tokens, OAuth 2.0 resource server, Google ID token verification |
| Database | PostgreSQL 17, Hibernate ORM |
| Build tools | Maven, Angular CLI, npm |
| Containerization | Docker, Docker Compose |

## Architecture

The repository contains a single-page Angular client and a Spring Boot REST API. The client calls the API at `http://localhost:8080`; the API stores application data in PostgreSQL.

The backend follows a ports-and-adapters structure:

1. **Web adapters** expose REST endpoints and translate HTTP requests and responses.
2. **Application services and use-case ports** coordinate character, account, and authentication workflows.
3. **Domain objects and rules** contain the character model and game rules.
4. **Persistence adapters** map domain data to JPA entities and repositories backed by PostgreSQL.

```text
Browser
  +-- Angular application (localhost:4200)
        +-- REST API (Spring Boot, localhost:8080)
              +-- PostgreSQL (localhost:5432)
```

## Requirements

### Docker setup (recommended)

- Git
- Docker Desktop with Docker Compose V2, or Docker Engine with the Docker Compose plugin
- Internet access to download Docker images and application dependencies on the first build
- Ports `4200`, `8080`, and `5432` available on the host
- A Google OAuth client ID if you want to use Google sign-in. Email/password authentication does not require configuring Google OAuth.

Docker builds the Java API image and runs the Angular development server in a Node.js container. Java, Maven, Node.js, and npm do not need to be installed on the host for this setup.

### Local development without Docker

- Java Development Kit (JDK) 21
- Maven 3.9+ (or the included Maven wrapper)
- Node.js 22.12+ and npm 11
- PostgreSQL 17, with a database and user created for the application
- Ports `4200`, `8080`, and `5432` available
- A Google OAuth client ID if you want to use Google sign-in

## Run with Docker Compose

Run these commands from the repository root.

1. Clone the repository and enter the project directory:

   ```bash
   git clone https://github.com/Allan-de-Andrade/pathfinder2e-rpg-manager.git
   cd pathfinder2e-rpg-manager
   ```

2. Create a local environment file from the example:

   ```bash
   cp .env.example .env
   ```

   On PowerShell, use `Copy-Item .env.example .env` instead. Change `DB_PASSWORD` to a local password. Keep `.env` private; it is excluded from version control.

3. If using Google sign-in, set `GOOGLE_CLIENT_ID` in `.env` to your Google OAuth client ID. The ID must also match the `clientId` in `frontend/rpg-manager/src/app/services/authentication.ts`. In Google Cloud Console, authorize `http://localhost:4200` as a JavaScript origin and redirect URI.

4. Build and start the database, API, and front end:

   ```bash
   docker compose up --build
   ```

5. Open the application at [http://localhost:4200](http://localhost:4200). The API is available at `http://localhost:8080`.

Stop the application with `Ctrl+C`, then run `docker compose down`. PostgreSQL data is kept in a named Docker volume between runs.

## Run for Local Development

Start PostgreSQL first and create the database and user specified in your environment variables. Keep the database listening on `localhost:5432`.

1. From `backend/rpg-manager`, create a `.env` file using the values from the root `.env.example`. Set `DB_HOST=localhost`, `DB_PORT=5432`, and configure the database name, user, password, Google client ID, and JWT token lifetimes.
2. Start the API from `backend/rpg-manager`:

   ```bash
   ./mvnw spring-boot:run
   ```

   On Windows, run `mvnw.cmd spring-boot:run` in PowerShell. You can use an installed Maven instead with `mvn spring-boot:run`.

3. In a second terminal, install and start the Angular application:

   ```bash
   cd frontend/rpg-manager
   npm ci
   npm start
   ```

4. Open [http://localhost:4200](http://localhost:4200). The Angular development server reloads the client as source files change.

## Useful Commands

Run from `frontend/rpg-manager`:

```bash
npm start       # Start the Angular development server
npm run build   # Create a production build in dist/rpg-manager
npm test        # Run the configured unit tests
```

Run from `backend/rpg-manager`:

```bash
./mvnw spring-boot:run   # Start the API (PowerShell: mvnw.cmd spring-boot:run)
./mvnw package          # Package the API (PowerShell: mvnw.cmd package)
```

## Repository Layout

```text
pathfinder2e-rpg-manager/
|-- backend/
|   +-- rpg-manager/       # Spring Boot API, domain, persistence, and Docker build
|-- frontend/
|   +-- rpg-manager/       # Angular application
|-- .env.example           # Safe template for local configuration
|-- docker-compose.yml     # PostgreSQL, API, and front-end services
+-- README.md
```

## Project Status

This project is in development. Existing character, account, skills, and equipment features continue to evolve. Combat encounter management, conditions and effects, and multi-player session support are planned.

## Author

Created by [Allan Victor](https://github.com/Allan-de-Andrade).
