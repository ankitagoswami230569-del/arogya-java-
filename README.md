# 🌿 AROGYA — Mental Health Support System

A complete full-stack mental health support web application built with **Spring Boot** (Java 21) and **React.js**.

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.2, Spring Security, JWT |
| Database | MySQL 8, Hibernate/JPA |
| Frontend | React 18, Axios, React Router, Bootstrap 5, Chart.js |
| Docs | Swagger / OpenAPI 3 |
| DevOps | Docker, Docker Compose |

---

## 📁 Project Structure

```
arogya/
├── arogya-backend/          # Spring Boot backend
│   ├── src/main/java/com/arogya/
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Service interfaces
│   │   │   └── impl/        # Service implementations
│   │   ├── repository/      # JPA repositories
│   │   ├── entity/          # JPA entities + enums
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── security/        # JWT + Spring Security config
│   │   ├── exception/       # Global exception handling
│   │   └── config/          # Swagger, DataSeeder
│   └── Dockerfile
├── arogya-frontend/         # React frontend
│   ├── src/
│   │   ├── pages/           # All page components
│   │   ├── components/      # Shared components (Navbar, Sidebar)
│   │   ├── services/        # Axios API calls
│   │   ├── context/         # AuthContext (JWT state)
│   │   ├── routes/          # ProtectedRoute
│   │   └── styles/          # Global CSS
│   └── Dockerfile
├── docker-compose.yml
└── README.md
```

---

## 🚀 Quick Start

### Option 1: Docker (Recommended)

```bash
# Start everything with one command
docker-compose up --build

# Access:
# Frontend:  http://localhost:3000
# Backend:   http://localhost:8080
# Swagger:   http://localhost:8080/swagger-ui/index.html
```

### Option 2: Manual Setup

#### Backend

1. Install Java 21 and Maven
2. Create MySQL database: `arogya_db`
3. Update `application.properties` with your DB credentials
4. Run:

```bash
cd arogya-backend
mvn spring-boot:run
```

#### Frontend

```bash
cd arogya-frontend
npm install
npm start
```

---

## 🔑 Default Test Accounts

Register via `/auth/register` with these roles:

| Role | Description |
|------|-------------|
| `USER` | Patient — track mood, take assessments, book appointments |
| `COUNSELOR` | Therapist — manage appointments, view patient data |
| `ADMIN` | Administrator — full system access |

---

## 📡 API Endpoints

| Module | Endpoint | Method | Auth |
|--------|----------|--------|------|
| Auth | `/auth/register` | POST | Public |
| Auth | `/auth/login` | POST | Public |
| Auth | `/auth/forgot-password` | POST | Public |
| Mood | `/mood/add` | POST | USER |
| Mood | `/mood/history` | GET | USER |
| Mood | `/mood/analytics` | GET | USER |
| Assessment | `/assessment/submit` | POST | USER |
| Assessment | `/assessment/history` | GET | USER |
| Appointment | `/appointment/book` | POST | USER |
| Appointment | `/appointment/approve/{id}` | PUT | COUNSELOR |
| Appointment | `/appointment/reject/{id}` | PUT | COUNSELOR |
| Counselor | `/counselor/all` | GET | Authenticated |
| Counselor | `/counselor/add` | POST | ADMIN |
| Community | `/community/post` | POST | Authenticated |
| Community | `/community/all` | GET | Authenticated |
| Wellness | `/wellness/all` | GET | Public |
| Admin | `/admin/stats` | GET | ADMIN |

Full docs: **http://localhost:8080/swagger-ui/index.html**

---

## ✨ Features

- 🔐 JWT Authentication with role-based access (USER / COUNSELOR / ADMIN)
- 😊 Daily Mood Tracker with stress level analytics and Chart.js visualizations
- 📋 Mental Health Assessments (Anxiety / Depression / Stress) with scoring
- 📅 Appointment Booking system with counselor approval workflow
- 💬 Anonymous Community Forum with likes, comments, and abuse reporting
- 🌿 Wellness Content (Meditation, Breathing, Motivation, Sleep tips)
- 📊 Admin Dashboard with statistics and moderation tools
- 📧 Email notifications for registration and appointments
- 🐳 Full Docker support

---

## 🔒 Security

- Passwords hashed with BCrypt
- JWT tokens with configurable expiration
- CORS configured for React frontend
- Role-based endpoint protection with `@PreAuthorize`
- Global exception handling with proper HTTP status codes

---

## 📬 Postman Collection

Import the collection from `postman/AROGYA.postman_collection.json`.

Steps:
1. Register a user → copy the `token` from response
2. Set `Authorization: Bearer <token>` header
3. Test all endpoints

---

## 🛠️ Environment Variables (Docker)

| Variable | Default |
|----------|---------|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://mysql:3306/arogya_db` |
| `SPRING_DATASOURCE_USERNAME` | `root` |
| `SPRING_DATASOURCE_PASSWORD` | `root` |
| `JWT_SECRET` | (set in docker-compose.yml) |
| `JWT_EXPIRATION` | `86400000` (24 hours) |
