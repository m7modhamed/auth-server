# Auth Server

Simple authentication and authorization server built with Spring Boot.

This project provides:
- OAuth2 Authorization Code + PKCE flow
- JWT access tokens
- Login page for user authentication
- Protected user management APIs

## Tech Stack

- Java 17
- Spring Boot 3.4.x
- Spring Security + Spring Authorization Server
- Spring Data JPA
- H2 in-memory database
- Maven Wrapper (`mvnw`, `mvnw.cmd`)

## Basic Setup

### 1) Prerequisites

- JDK 17 installed
- Internet connection (first run downloads Maven dependencies)

### 2) Run the app

From the project root (`auth-server`):

```powershell
.\mvnw.cmd spring-boot:run
```

The server starts on:
- `http://localhost:8080`

### 3) Stop the app

- Press `Ctrl + C` in the terminal.

## Default Local Configuration

From `src/main/resources/application.yaml`:
- App port: `8080`
- H2 console: `http://localhost:8080/h2-console`
- Access token validity: `30` minutes
- SQL init mode: `always` (schema/data loaded automatically)

H2 datasource defaults:
- JDBC URL: `jdbc:h2:mem:authserver;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- Username: `sa`
- Password: *(empty)*

## Seed Users (Local)

Seed data is loaded from `src/main/resources/data.sql`.

Sample users:
- `superadmin` / `Password123!`
- `adminview` / `Password123!`
- `member1` to `member5` / `Password123!`

## OAuth2 Clients (In-Memory)

Defined in `src/main/java/com/livin/journey/authserver/security/AuthorizationServerConfig.java`:

- `angular-spa`
  - Public client (no client secret)
  - Redirect URI: `http://localhost:4200/login/oauth2/code/angular-spa`
  - PKCE required

## Quick Test (Simple)

### Browser login
1. Open:
   - `http://localhost:8080/oauth2/authorize?response_type=code&client_id=angular-spa&scope=openid%20profile%20email&redirect_uri=http://localhost:4200/login/oauth2/code/angular-spa&code_challenge=test&code_challenge_method=plain`
2. Login with `superadmin` / `Password123!`.
3. You should be redirected with an authorization `code` in the URL.

## Useful Commands

Run tests:

```powershell
.\mvnw.cmd test
```

Build jar:

```powershell
.\mvnw.cmd clean package
```

## Project Structure (Short)

- `src/main/java/.../security`: Spring Security, OAuth2, JWT config
- `src/main/java/.../user`: user domain, APIs, services
- `src/main/resources/application.yaml`: app configuration
- `src/main/resources/schema.sql`, `data.sql`: database schema and seed data

## Notes

- This project uses an in-memory database, so data resets every restart.
- Registered OAuth2 client is in-memory and recreated on each startup.