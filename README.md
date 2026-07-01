# Chat & Friends App (RMI)

A JavaFX desktop app for registering, logging in, and chatting with friends, backed by a Java RMI server. University assignment for a Distributed Systems / Data Communications course.

## What it does

- Users can register, log in, change their password, and delete their account.
- Users can send, accept, and deny friend invites.
- Direct messaging between friends, with a login/register/profile UI built in JavaFX.
- The server exposes all of this through an RMI interface (`ServerInterface`) and stores data with a `DatabaseManager`. Passwords are hashed via `PasswordUtil`.

## Structure

- `server/` – RMI server, server-side state (`ServerState`), interface implementation.
- `client/` – RMI client, JavaFX controllers (login, register, profile) and services.
- `common/` – shared models (`User`, `Message`, `Friendship`, `FriendRequest`), interfaces, constants, security helpers, database access.

## Running it

```bash
./run.sh
```

or start the server and client through Gradle/your IDE (`Server.main` and `Client.main`).
