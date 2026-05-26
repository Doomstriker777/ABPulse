# ⚡ ABPulse — Real-Time Service Monitoring & Observability Platform

<div align="center">

**A production-grade observability dashboard for monitoring microservice health, tracking incidents, managing alerts, and visualizing infrastructure metrics.**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?style=for-the-badge&logo=spring-boot)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-47A248?style=for-the-badge&logo=mongodb)](https://www.mongodb.com/atlas)
[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![Chart.js](https://img.shields.io/badge/Chart.js-4.4-FF6384?style=for-the-badge&logo=chart.js)](https://www.chartjs.org/)
[![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

</div>

---

## 🏗️ Architecture

```
┌──────────────────────┐     ┌──────────────────────┐     ┌──────────────────────┐
│   Frontend (Netlify) │────▶│  Backend (Render)     │────▶│  MongoDB Atlas       │
│   HTML/CSS/JS        │     │  Spring Boot 3.2      │     │  Document Database   │
│   Chart.js           │     │  Java 17              │     │  6 Collections       │
│   SPA Router         │     │  REST API v1          │     │  Aggregation Pipelines│
└──────────────────────┘     └──────────────────────┘     └──────────────────────┘
```

## ✨ Features

### Backend (Spring Boot + MongoDB)
- 🏛️ **Clean Architecture** — Controller → Service → Repository layered design
- 📡 **RESTful API** — 30+ endpoints with proper HTTP methods and status codes
- 📊 **MongoDB Aggregation Pipelines** — Complex analytics queries for dashboard data
- ⏱️ **Scheduled Tasks** — `@Scheduled` health check simulation
- 🛡️ **Global Exception Handling** — `@ControllerAdvice` with standardized error responses
- ✅ **Bean Validation** — `@Valid` annotations with custom error messages
- 🔍 **Custom Queries** — `@Query` with regex search and indexed fields
- 🌐 **CORS Configuration** — Production-ready cross-origin setup
- 🐳 **Docker Support** — Multi-stage Dockerfile for optimized builds
- 🌱 **Data Seeder** — Realistic demo data on startup (idempotent)

### Frontend (Vanilla JS + CSS + Chart.js)
- 🎨 **Dark Theme Dashboard** — Premium glassmorphism design with gradient accents
- 📈 **10+ Interactive Charts** — Line, bar, doughnut, radar, area charts
- 🔄 **SPA Router** — Hash-based client-side routing
- 🔔 **Toast Notifications** — Auto-dismissing feedback messages
- 💫 **Modal System** — Form modals for CRUD operations
- 📱 **Fully Responsive** — Mobile-first design with sidebar toggle
- ⚡ **Micro-animations** — Hover effects, pulse indicators, page transitions
- 🔍 **Global Search** — Debounced search across services

### Pages
| Page | Description |
|------|-------------|
| **Dashboard** | KPI cards, response time trends, service health grid, recent incidents, request volume |
| **Services** | Service monitoring cards with environment filters, health stats, resource usage bars |
| **Incidents** | Incident lifecycle management with timeline visualization, severity classification |
| **Alerts** | Alert rule management with toggle switches, threshold conditions, channel configuration |
| **Teams** | Engineering team management with member avatars, roles, department grouping |
| **Analytics** | 7 chart visualizations: response time distribution, error rates, CPU/memory, radar, traffic, throughput, uptime leaderboard |

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 17, Spring Boot 3.2, Spring Data MongoDB |
| **Database** | MongoDB (Atlas free tier) |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript |
| **Charts** | Chart.js 4.4 |
| **Fonts** | Inter (Google Fonts) |
| **Deployment** | Render (backend), Netlify (frontend) |

## 📁 Project Structure

```
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   ├── render.yaml
│   └── src/main/java/com/abpulse/
│       ├── ABPulseApplication.java
│       ├── model/          # 6 MongoDB documents + enums
│       ├── repository/     # Spring Data repos with custom queries
│       ├── service/        # Business logic + aggregation pipelines
│       ├── controller/     # 7 REST controllers (30+ endpoints)
│       ├── dto/            # API response wrappers
│       ├── exception/      # Global error handling
│       └── config/         # CORS, data seeder
│
├── frontend/
│   ├── index.html
│   ├── _redirects
│   ├── css/style.css       # 900+ line design system
│   └── js/
│       ├── app.js           # SPA router
│       ├── utils/api.js     # API client
│       ├── components/      # Charts, modals, toasts
│       └── pages/           # 6 page modules
│
├── DEPLOYMENT.md
└── README.md
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- MongoDB (local or Atlas)

### Run Backend
```bash
cd backend
mvn spring-boot:run
```
The API starts at `http://localhost:8080` and auto-seeds demo data.

### Run Frontend
```bash
cd frontend
# Use any static server:
npx serve .
# Or simply open index.html in a browser
```

## 🌐 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/dashboard/overview` | Aggregated dashboard metrics |
| `GET` | `/api/v1/dashboard/response-time-trends` | Response time trend data |
| `GET/POST/PUT/DELETE` | `/api/v1/services` | Service CRUD |
| `GET` | `/api/v1/services/search?query=` | Search services |
| `GET` | `/api/v1/services/health-map` | Service health summary |
| `GET` | `/api/v1/health-checks/service/{id}/stats` | Health check analytics |
| `GET/POST` | `/api/v1/incidents` | Incident management |
| `PUT` | `/api/v1/incidents/{id}/resolve` | Resolve incident |
| `POST` | `/api/v1/incidents/{id}/timeline` | Add timeline event |
| `GET/POST/PUT/DELETE` | `/api/v1/alerts` | Alert rule management |
| `PUT` | `/api/v1/alerts/{id}/toggle` | Toggle alert on/off |
| `GET/POST/PUT/DELETE` | `/api/v1/teams` | Team management |
| `POST/DELETE` | `/api/v1/teams/{id}/members` | Team member management |
| `GET` | `/api/v1/metrics/aggregated` | Cross-service analytics |
| `GET` | `/api/v1/metrics/service/{id}/resources` | Resource trends |

## 📦 Deployment

See [DEPLOYMENT.md](DEPLOYMENT.md) for complete step-by-step instructions to deploy on:
- **MongoDB Atlas** (free tier database)
- **Render** (free tier backend hosting)
- **Netlify** (free tier frontend hosting)

## 📄 License

This project is open source under the [MIT License](LICENSE).

---

<div align="center">
<b>Built with ❤️ using Spring Boot + MongoDB + Chart.js</b>
</div>
