# 🚀 AROGYA — Setup & Run Guide

Complete step-by-step instructions to run the AROGYA Mental Health Support System locally or via Docker.

---

## 📋 Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| Java | 21+ | https://adoptium.net |
| Maven | 3.9+ | https://maven.apache.org |
| Node.js | 18+ | https://nodejs.org |
| MySQL | 8.0+ | https://dev.mysql.com/downloads |
| Docker (optional) | 24+ | https://docker.com |

---

## ⚡ Option 1 — Docker (Fastest, Recommended)

```bash
# 1. Clone / open the project
cd arogya

# 2. Build and start all containers (MySQL + Backend + Frontend)
docker-compose up --build

# 3. Wait ~2 minutes for all services to start, then open:
#    Frontend:  http://localhost:3000
#    Backend:   http://localhost:8080
#    Swagger:   http://localhost:8080/swagger-ui/index.html
```

To stop:
```bash
docker-compose down
# To also remove the database volume:
docker-compose down -v
```

---

## 🛠️ Option 2 — Manual Setup

### Step 1 — MySQL Database

```sql
-- Run in MySQL Workbench or CLI:
CREATE DATABASE IF NOT EXISTS arogya_db;
```

Or run the schema file:
```bash
mysql -u root -p < sql/arogya_schema.sql
```

### Step 2 — Configure Backend

Edit `arogya-backend/src/main/resources/application.properties`:

```properties
# Update these with your MySQL credentials:
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

# Optional: update with your Gmail for email notifications:
spring.mail.username=your-email@gmail.com
spring.mail.password=your-gmail-app-password
```

> **Gmail App Password**: Go to Google Account → Security → 2-Step Verification → App Passwords

### Step 3 — Run Backend

```bash
cd arogya-backend
mvn clean install -DskipTests
mvn spring-boot:run
```

Backend starts at: **http://localhost:8080**
Swagger UI: **http://localhost:8080/swagger-ui/index.html**

### Step 4 — Configure Frontend

Edit `arogya-frontend/.env`:
```env
REACT_APP_API_BASE_URL=http://localhost:8080

# Optional: Add OpenAI key for AI chatbot
REACT_APP_OPENAI_API_KEY=sk-...
```

### Step 5 — Run Frontend

```bash
cd arogya-frontend
npm install
npm start
```

Frontend starts at: **http://localhost:3000**

---

## 🧪 Running Tests

### Backend Tests
```bash
cd arogya-backend
mvn test
```

Tests use H2 in-memory database — no MySQL needed.

### What's tested:
- `AuthServiceTest` — register, login, duplicate email
- `MoodServiceTest` — add mood, history, analytics, stress interpretation
- `AssessmentServiceTest` — all score boundary conditions (0-5, 6-10, 11-15)
- `SentimentServiceTest` — positive/negative/critical text detection
- `AuthControllerTest` — HTTP layer, validation, status codes
- `MoodControllerTest` — authenticated endpoints, 401 without token

---

## 👤 First-Time Setup (Create Admin)

After starting the backend, register an admin user:

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Admin",
    "email": "admin@arogya.com",
    "password": "admin123",
    "role": "ADMIN"
  }'
```

Or use the SQL seed in `sql/arogya_schema.sql` (password: `admin123`).

---

## 🔑 Test Flow (Postman)

1. Import `postman/AROGYA.postman_collection.json` into Postman
2. Run **Register User** → copy `token` from response
3. The **Login** request auto-saves the token to `{{token}}` variable
4. All other requests use `Bearer {{token}}` automatically

---

## 📡 Key API Endpoints

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| `/auth/register` | POST | Public | Register new user |
| `/auth/login` | POST | Public | Login, get JWT |
| `/auth/forgot-password` | POST | Public | Reset password via email |
| `/mood/add` | POST | USER | Log daily mood |
| `/mood/history` | GET | USER | Get mood history |
| `/mood/analytics` | GET | USER | Mood + stress analytics |
| `/assessment/submit` | POST | USER | Submit assessment |
| `/assessment/history` | GET | USER | Assessment history |
| `/appointment/book` | POST | USER | Book appointment |
| `/appointment/approve/{id}` | PUT | COUNSELOR | Approve appointment |
| `/appointment/reject/{id}` | PUT | COUNSELOR | Reject appointment |
| `/counselor/all` | GET | Auth | List all counselors |
| `/counselor/add` | POST | ADMIN | Add counselor profile |
| `/community/post` | POST | Auth | Create community post |
| `/community/all` | GET | Auth | Get all posts |
| `/wellness/all` | GET | Public | Get wellness content |
| `/wellness/add` | POST | ADMIN | Add wellness content |
| `/sentiment/analyse` | POST | Auth | Analyse text sentiment |
| `/admin/stats` | GET | ADMIN | Dashboard statistics |
| `/admin/users` | GET | ADMIN | All users |
| `/admin/reported-posts` | GET | ADMIN | Reported posts |
| `/user/me` | GET | Auth | Current user profile |

---

## 🌐 Application URLs

| Service | URL |
|---------|-----|
| React Frontend | http://localhost:3000 |
| Spring Boot API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| API Docs JSON | http://localhost:8080/api-docs |
| Health Check | http://localhost:8080/actuator/health |

---

## 🗂️ Project Structure

```
arogya/
├── arogya-backend/                  # Spring Boot (Java 21)
│   ├── src/main/java/com/arogya/
│   │   ├── ArogyaApplication.java   # Entry point
│   │   ├── controller/              # 10 REST controllers
│   │   ├── service/                 # 9 service interfaces
│   │   │   └── impl/                # 9 implementations
│   │   ├── repository/              # 8 JPA repositories
│   │   ├── entity/                  # 8 entities + 6 enums
│   │   ├── dto/                     # 22 DTOs
│   │   ├── security/jwt/            # JwtService + JwtAuthFilter
│   │   ├── security/config/         # SecurityConfig + UserDetailsService
│   │   ├── exception/               # GlobalExceptionHandler + 4 exceptions
│   │   ├── config/                  # SwaggerConfig + DataSeeder
│   │   └── util/                    # SecurityUtils + AppConstants
│   └── src/test/                    # 4 service tests + 2 controller tests
│
├── arogya-frontend/                 # React 18
│   └── src/
│       ├── pages/                   # 16 pages
│       ├── components/              # Layout, Navbar, Sidebar, etc.
│       ├── services/api.js          # All Axios API calls
│       ├── context/AuthContext.js   # JWT auth state
│       ├── routes/ProtectedRoute.js # Role-based routing
│       └── styles/global.css        # Calm mental health theme
│
├── postman/                         # Postman collection
├── sql/                             # SQL schema + seed data
├── docker-compose.yml               # Full stack Docker setup
├── README.md                        # Project overview
└── SETUP.md                         # This file
```

---

## 🐛 Troubleshooting

**MySQL connection refused**
```bash
# Check MySQL is running:
mysql -u root -p -e "SHOW DATABASES;"
# Ensure arogya_db exists:
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS arogya_db;"
```

**Port 8080 already in use**
```bash
# Windows:
netstat -ano | findstr :8080
taskkill /PID <PID> /F
# Linux/Mac:
lsof -ti:8080 | xargs kill
```

**Frontend can't reach backend (CORS)**
- Ensure backend is running on port 8080
- Check `arogya-frontend/.env` has correct `REACT_APP_API_BASE_URL`
- The `"proxy": "http://localhost:8080"` in `package.json` handles dev proxying

**JWT token expired**
- Tokens expire after 24 hours (configurable via `jwt.expiration`)
- The frontend auto-redirects to `/login` on 401 responses

**Email not sending**
- Gmail requires an App Password (not your regular password)
- Go to: Google Account → Security → 2-Step Verification → App Passwords
- Or set `spring.mail.host=localhost` to disable email in development
