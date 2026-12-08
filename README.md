# Rootine

[![CI](https://github.com/NataliaDybina/rootine-plants/actions/workflows/ci.yml/badge.svg)](https://github.com/NataliaDybina/rootine-plants/actions/workflows/ci.yml)

| | Quality Gate | Coverage |
| --- | --- | --- |
| Backend | [![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=NataliaDybina_rootine-plants&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=NataliaDybina_rootine-plants) | [![Coverage](https://sonarcloud.io/api/project_badges/measure?project=NataliaDybina_rootine-plants&metric=coverage)](https://sonarcloud.io/summary/new_code?id=NataliaDybina_rootine-plants) |
| Frontend | [![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=nataliadybina_rootine-plants_frontend&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=nataliadybina_rootine-plants_frontend) | – |

Rootine is a mobile-first web app (PWA) that helps you care for your houseplants: it tracks watering schedules,
sends reminders, and gives AI-generated care advice based on each plant's species and location.

## Tech stack

- **Frontend:** React, TypeScript, Vite, React Router, Tailwind CSS v4, i18next (English, German, Russian), PWA with Web Push
- **Backend:** Java 25, Spring Boot 4, Spring Data MongoDB, Spring Security (GitHub login), OpenAI API
- **Infrastructure:** MongoDB Atlas, Docker, Render, GitHub Actions, SonarQube Cloud, JaCoCo

## Run locally

Requirements: Java 25, Node.js (LTS), a MongoDB database (e.g. MongoDB Atlas).

1. Copy `.env.example` to `.env` in the project root and fill in the values. `.env` is gitignored; never commit it.
2. Start the backend:
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
3. Start the frontend in a second terminal:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   The Vite dev server forwards `/api` requests to the backend.

## Commands

| Where | Command | What it does |
| --- | --- | --- |
| `backend/` | `./mvnw test` | Run the tests (embedded MongoDB, no `.env` needed) |
| `backend/` | `./mvnw clean verify` | Build with coverage report (`target/site/jacoco/index.html`) |
| `frontend/` | `npm run lint` | Lint |
| `frontend/` | `npm run build` | Type check and production build |

## Documentation

- [Requirements](docs/requirements.md)
- [Architecture](docs/architecture.md)
- [Design](docs/design.md)
- [Deployment](docs/deployment.md)
