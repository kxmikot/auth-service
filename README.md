# Auth Service

This is a small authentication service built for a test assignment.  
It supports basic user registration, login with JWT tokens, avatar upload and sending avatar update events over WebSocket.

The project is focused on simple and clear implementation instead of many features.  
I tried to keep the code easy to read and not too complicated.

---

## Technologies

- Java 21
- Spring Boot
- JWT
- WebSocket
- PostgreSQL
- Docker / Docker Compose

---

## How to run the project

The easiest way to start the service is with Docker Compose.

```docker-compose up --build```

Backend will start on:

http://localhost:8080


PostgreSQL will run inside Docker as well.

---

## API Documentation

Full API documentation is available in Apiary (Blueprint format):

https://authservice25.docs.apiary.io/

The documentation contains all REST endpoints and WebSocket description.

---

## Main Features

### ✔ Register a new user
Creates a user and returns a JWT token.

### ✔ Login
Returns a fresh token if the password is correct.

### ✔ Upload avatar
Accepts multipart upload.  
After uploading, the user receives a new avatar URL, and all WebSocket clients get a small update message.

### ✔ WebSocket endpoint
Clients can connect to `/avatar?token=...` and will receive `"avatarChanged"` events.

### ✔ Delete user
Removes the user + avatar file.  
All WebSocket connections of this user are closed on the server side.  
Old JWT tokens cannot be used anymore.

---

## Notes

Some parts can be improved or extended (token refresh, validation rules, better error handling, etc.),  
but for the assignment it covers the required functionality.

---

## How to test WebSocket in Postman

1. Get a JWT token through `/api/auth/login`
2. Open a new WebSocket request in Postman
3. Use this URL:

```ws://localhost:8080/avatar?token=YOUR_TOKEN_HERE```


4. Upload an avatar from another window → you will receive an update event.

---

## Project structure (short overview)

- `controller/` – REST endpoints
- `service/` – main business logic
- `websocket/` – WebSocket handler + JWT handshake
- `domain/` – JPA entities
- `repository/` – database access
- `config/` – security, JWT, WebSocket config

---

## Closing words

This project helped me better understand JWT flow, WebSocket handling and how to work with Docker in a simple Spring Boot setup.