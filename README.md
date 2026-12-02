# EcoBike AI

A full-stack bike data and analysis app. Browse over 26,000 bikes from India and global datasets, compare them side by side, chat with an AI assistant about any bike, and save your favourites.

**Live app:** https://eco-bike-ai-wv3n.vercel.app
**Backend API:** https://ecobikeai.onrender.com/api/health

> The backend runs on a free host, so the first request after idle time can take up to a minute.

## Features

- **Bike explorer:** pick a brand, model and variant, with India and Global datasets
- **Brand CO₂ overview:** bar chart of CO₂ emissions by model
- **Side-by-side comparison:** compare two bikes on mileage, CO₂, power, weight and price
- **AI analysis:** Gemini-powered suggestions for any bike
- **AI chat:** ask follow-up questions about the bike you're viewing
- **Accounts:** sign up with email and password, or with Google
- **Favourites and saved comparisons:** save bikes and comparisons to your account
- **Profile page:** account details, sign-in methods and recently viewed bikes
- **Login notifications:** an email is sent each time someone signs in

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite, Recharts |
| Backend | Java 21, Spring Boot 4, Spring Security, JWT, JPA/Hibernate, JdbcTemplate |
| Auth | BCrypt passwords, JWT, Google OAuth 2.0 |
| Database | PostgreSQL (Neon) |
| AI | Google Gemini API |
| Email | Resend |
| Hosting | Vercel (frontend), Render (backend, Docker) |

## Project structure

```
ecobike/
├── backend/     Spring Boot API (Dockerfile included)
└── frontend/    React + Vite app
```

## Run it locally

### Prerequisites
- Java 21
- Node.js 20+
- PostgreSQL 18

### 1. Create the database
```sql
CREATE DATABASE ecobike;
```

### 2. Set environment variables

| Variable | Purpose |
|---|---|
| `DB_PASSWORD` | Your local PostgreSQL password |
| `JWT_SECRET` | Secret for signing login tokens (at least 32 characters) |
| `GEMINI_API_KEY` | Google Gemini API key (optional, for AI features) |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Google sign-in (optional) |
| `RESEND_API_KEY` | Login notification emails (optional) |
| `GMAIL_ADDRESS` | Notification recipient (optional) |

### 3. Start the backend
```bash
cd backend
./mvnw spring-boot:run      # Windows: .\mvnw spring-boot:run
```
On the first run it loads about 26,000 bikes from the CSV files in `src/main/resources/data/`.

### 4. Start the frontend
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173.

## API overview

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/bikes/brands?region=INDIA` | List brands |
| GET | `/api/bikes/models?region=&brand=` | List models for a brand |
| GET | `/api/bikes?region=&brand=&model=` | Bike variants |
| GET | `/api/stats/brand?region=&brand=` | CO₂ statistics for a brand |
| POST | `/api/auth/register` / `/api/auth/login` | Account sign-up and sign-in |
| GET | `/api/auth/me` | Current user |
| POST | `/api/ai/analyze` | AI analysis of a bike |
| POST | `/api/chat` | AI chat about a bike |
| GET / POST / DELETE | `/api/favorites` | Favourites |
| GET / POST / DELETE | `/api/comparisons` | Saved comparisons |
| POST / GET | `/api/history` | Recently viewed bikes |
| GET | `/api/profile` | Profile summary |

## Data sources

- India dataset: bikes with mileage, engine and price data. CO₂ values are estimated from mileage.
- Global dataset: bikes with tailpipe CO₂ values, with electric bikes shown as zero tailpipe emissions.

## Author

**Bhuvan S**