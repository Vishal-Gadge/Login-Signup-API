# LoginRegisterApp

A Spring Boot authentication application with signup, email verification, login, password reset and an admin panel. Users authenticate with JWT, data is stored in MySQL, and Redis holds the forgot-password OTP and is used for caching.


## Features

- Signup with email verification, and a page to resend the verification email
- Login with JWT authentication, kept in a browser cookie
- Forgot-password flow with an OTP sent by email
- Two roles: `USER` and `ADMIN`
- Admin panel to list all users, list all admins and add a new admin
- Caching in the repository layer

## Tech stack

- Java 21 and Maven
- Spring Boot
- Spring Data JPA (Hibernate) with MySQL 8.0
- Redis 7-alpine
- JavaMailSender (Spring Mail) for sending emails
- JWT for authentication
- Spring Mail over SMTP
- Docker

## Architecture

The application has three layers:

- **Controllers** receive HTTP requests and call services and send response.
- **Services** hold the business logic: signup, verification, login, password reset and sending email.
- **Repositories** access the database through Spring Data JPA, and caching is applied at this layer.

It talks to three external systems:

- **MySQL** stores the permanent data: users, their roles and email verification status.
- **Redis** stores the forgot-password OTP, which expires on its own, and is used for caching.
- **JavaMailSender** sends verification and password-reset emails through the configured mail server.

## How it works

**Signup and verification:** a new user is saved with the `USER` role, together with a verification token in the database. The user gets an email with a link, and opening the link marks the account as verified. The token and the verified flag stay in the database, so the status can be checked at any time.

**Login:** the app checks the credentials and the user's roles, then issues a JWT that carries those roles. The JWT is kept in a browser cookie and is never stored on the server, so the server keeps no login sessions.

**Password reset:** the forgot-password page emails the user an OTP. The OTP is stored in a Redis hash with an expiry, so it disappears on its own and needs no cleanup.

**Roles:** roles are stored in a separate `user_roles` table, so a user can hold more than one role. They are read from the JWT, so a role granted later applies after the user logs in again. Admins can add other admins from the admin panel.

## Database

- `user_model`: the user accounts
- `user_roles`: one row per role a user has, with 2 roles `USER` & `ADMIN`
- `verify_user`: keeps track of user has verified email or not hence store verification token upto user verified


## Configuration

Nothing environment-specific is hardcoded. The database, Redis, mail server and JWT settings are read from environment variables(.env file). The schema mode defaults to `validate`, so the application never changes tables on its own unless asked to.

## Design notes

- Secrets and hostnames never live in the repository.
- Hibernate only validates the schema by default. `update` has to be requested explicitly.
- Open-in-view is disabled, so database access stays in the service layer and connections return to the pool quickly.
- Authentication is stateless: the JWT carries the identity and roles, and nothing about it is stored on the server.
- The forgot-password OTP lives in Redis with a TTL, so no cleanup job is needed.

## Running app - visit

- Docker image: https://hub.docker.com/r/dangerarmy/loginregister-app
- Setup repo: https://github.com/Vishal-Gadge/loginRegisterSetup

## Author

Built by [Vishal-Gadge](https://github.com/Vishal-Gadge).
