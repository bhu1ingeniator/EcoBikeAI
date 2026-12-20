<p align="center">
  <img src="D:\projects\ecobike\frontend\src" width="96" alt="EcoBike AI logo" />
</p>

<h1 align="center">EcoBike AI</h1>

<p align="center">
  Explore bikes, compare mileage and CO₂ emissions, and get AI-written suggestions.
</p>

<p align="center">
  <a href="https://eco-bike-ai-wv3n.vercel.app"><strong>Open the live app</strong></a>
</p>

---

## Screenshots

| Landing page | Dashboard |
|---|---|
| ![Landing page](docs/screenshots/landing.png) | ![Dashboard](docs/screenshots/dashboard.png) |
| ![Compare two bikes](docs/screenshots/compare.png) | ![Profile page](docs/screenshots/profile.png) |

> To add an image: save it in `docs/screenshots/` and add a line like `![Description](docs/screenshots/your-image.png)` where you want it to appear.

---

## What you can do

- **Browse bikes** by brand, model and variant, using the India or Global dataset (over 26,000 records).
- **See the specs:** mileage, CO₂ emissions, engine, power, weight, fuel tank, fuel type, transmission, category and price.
- **Fill in missing specs from the web.** If the database has no value, a signed-in user opening the bike triggers a lookup. Each value is labelled **From web** or **AI estimate**, so you always know where it came from.
- **Compare two bikes** side by side and save the comparison.
- **See a brand's CO₂ chart**, with its models ranked from lowest to highest emissions.
- **Get an AI analysis** of any bike, and ask follow-up questions in a chat.
- **Sign in** with Google or with an email and password.
- **Save favourites** and see your recently viewed bikes on your profile.
- **See bike photos** from Wikimedia Commons.
- **Admin page** for the project owner, showing registered users and their sign-in times.

---

## How it works

1. The **frontend** (React) asks the **backend** (Spring Boot) for bike data.
2. The backend reads the bike data from **PostgreSQL**. It also adds any specs found on the web, which are saved in a separate table so they only need to be looked up once.
3. For a bike with missing specs, the backend asks **Google Gemini** to search the web. If the free search quota is used up, it asks Gemini from its own knowledge instead.
4. Bikes where nothing was found are remembered for **7 days**, so the same lookup isn't repeated every time someone opens them.
5. **Nightly jobs** (Asia/Kolkata time) fetch missing photos at 2:00 AM and refresh specs for recently viewed bikes at 2:30 AM.
6. Each Google sign-in can send an **email alert** to the project owner.

---

## Tech stack

| Part | Tools |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Security with JWT, Spring Data JPA, JDBC |
| Database | PostgreSQL (Neon in production) |
| Frontend | React, Vite, Recharts |
| AI | Google Gemini (with Google Search) |
| Email | Resend (login alerts) |
| Hosting | Render (backend), Vercel (frontend), UptimeRobot (keeps the backend awake) |

---

## Project structure

```
ecobike/
├── backend/                 Spring Boot API (Java 21)
│   └── src/main/java/com/ecobike/ecobike_backend/
├── frontend/                React app (Vite)
│   └── src/
└── docs/                    Logo and screenshots for this README
```

---

## Main API areas

| Path | What it does | Sign-in needed? |
|---|---|---|
| `/api/bikes/...` | Brands, models, bikes, bike photos | No |
| `/api/stats/...` | Brand CO₂ statistics | No |
| `/api/auth/...` | Register, log in, current user | No (for these routes) |
| `/api/ai/...` | Bike analysis, chat, web lookups | Yes |
| `/api/favorites`, `/api/comparisons`, `/api/history`, `/api/profile` | Your saved data | Yes |
| `/api/admin/users` | User list (project owner only) | Yes, admin only |

---

## Known limitations

- **Free AI quota:** Gemini's free plan has daily limits. When they run out, some lookups fall back to AI estimates.
- **Estimates can be wrong.** They are always labelled, so check important numbers against the manufacturer.
- **Some bikes have no web data** or no photo, especially new or rare models.
- **Free hosting limits:** the database and hosting plans have monthly usage limits. When a limit is reached, the live site may stop working until it resets or the plan is upgraded.
- **Free hosting** can take about a minute to wake up after a quiet period.

---

## Deployment

- **Backend:** Render
- **Frontend:** Vercel
- **Database:** Neon (PostgreSQL)
- **Uptime checks:** UptimeRobot pings the backend so it stays awake

---