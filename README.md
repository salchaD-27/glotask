# Glotask – Polyglot Task Manager

**Glotask** is a full-stack task management web application built with a **polyglot microservices architecture**. It separates authentication and task operations into independent services, each using a different backend stack, unified via an **NGINX API Gateway** and accessed via a single **Next.js** frontend.

---
## What Makes Glotask Unique

- **Polyglot Microservices**: Express + Spring Boot working together
- **Unified API via NGINX Gateway**
- **JWT Auth across Services**
- **Database-backed Persistence**
- **User-Scoped Data** – only see your own tasks
- **Scalable Architecture** ready for real-time enhancements

---

## 📦 Project Structure

```
/project-root
├── frontend # React / Next.js app
├── auth-service # Express.js + JWT Auth Service
├── task-service # Spring Boot + Hibernate Task Service
├── nginx # NGINX config for API Gateway
└── docker-compose.yml
```


---

## Live Components Overview

### Frontend – Next.js + React
- Login/signup flow with JWT
- Create, view, edit, delete tasks
- Real-time updates (optional via WebSockets/SSE)
- Interacts via unified API routes `/api/*`

### Auth Service – Express.js + JWT
- Endpoints: `/auth/signup`, `/auth/login`, `/auth/me`
- Password hashing via `bcrypt`
- JWT generation and validation
- User identity and role management

### Task Service – Spring Boot + Hibernate
- RESTful CRUD endpoints: `/api/tasks`, `/api/tasks/:id`
- JWT-based user authentication
- Each task linked to a user ID
- PostgreSQL + Spring Data JPA

### API Gateway – NGINX
- Routes:
  - `/auth/*` → Express server
  - `/api/*` → Spring Boot server
- Manages CORS, security headers, optional rate limiting

---

## Task Service Directory Structure
```
/task-service
├── src
│ ├── main/java/com/glotask/taskservice
│ │ ├── TaskServiceApplication.java # Entry point
│ │ ├── config/ # JWT filters & security
│ │ ├── controller/ # REST endpoints
│ │ ├── model/ # Entities (e.g., Task.java)
│ │ ├── repository/ # JPA Repositories
│ │ └── service/ # Business logic
│ └── resources/
│ ├── application.properties
│ └── schema.sql / data.sql # Optional DB init
├── test/java/com/glotask/taskservice/
│ └── TaskServiceApplicationTests.java
└── pom.xml OR build.gradle
```

---

##  Development Phases

###  Phase 1: Initialization
- Setup polyglot architecture
- Define Docker services for all components
- Wire API Gateway routing

###  Phase 2: Auth Service (Express.js)
- `/auth/signup`, `/auth/login`, `/auth/me`
- JWT-based session handling
- PostgreSQL or MongoDB storage
- `bcrypt` for secure password hashing

###  Phase 3: Task Service (Spring Boot)
- CRUD endpoints for task management
- Spring Security + JWT validation
- PostgreSQL + Hibernate ORM

###  Phase 4: API Gateway (NGINX)
- Route `/auth/*` to Express server
- Route `/api/*` to Spring Boot service
- Set CORS and security headers

---

## Authentication Flow

1. **Sign Up:** New account with email & password → hashed and stored.
2. **Login:** Valid credentials return a signed JWT.
3. **Session:** JWT stored in HTTP-only cookie or local storage.
4. **Auth Check:** `/auth/me` returns user details using token.
5. **Logout:** Frontend clears JWT; server remains stateless.

---

## Task Management Logic

### Core Operations:
- Create task (title, description, due date, priority, status)
- Read user-specific tasks
- Update task details or status
- Delete tasks

### Status Lifecycle:
```
To-Do → In Progress → Blocked → Completed → Archived
```

### Optional Enhancements:
- **Dependencies:** Tasks can't proceed until prerequisites complete
- **Real-Time:** Add WebSockets or SSE for live updates
- **Auto Transitions:** e.g., overdue detection

---
