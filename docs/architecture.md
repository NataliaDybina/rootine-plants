# Architecture Decisions

Decisions that complement `requirements.md`. Update this file when a decision changes.

## Deployment

- The application runs as a single Docker container on Render; the image is published to Docker Hub.
- The Docker image is built with a multi-stage `Dockerfile`: the frontend is built with Node and copied into the
  backend's `static/` folder, so Spring Boot serves both the API (`/api/**`) and the frontend. No CORS in production.
- GitHub Actions builds and pushes the image on every push to `main` and triggers a redeploy on Render (deploy hook).
- Production uses its own MongoDB Atlas database, separate from development.
- HTTPS is provided by Render (required for OAuth, PWA installation, and Web Push).
- During local development, the Vite dev server proxies `/api`, `/oauth2`, and `/login/oauth2` to the backend (port 8080).
  Only `/login/oauth2`, not all of `/login`, so the React page `/login` still works.
- Open: whether the free Render plan keeps the backend awake for scheduled reminders (Jira RP-35).

## Configuration & Secrets

- Secrets are provided via environment variables.
- For local development, the backend loads the project-root `.env` (see `.env.example`, which lists all variables without real values).
- `.env` files and keys are never committed.
- Variables: `MONGODB_URI`, `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET`, `OPENAI_API_KEY`, `VAPID_PUBLIC_KEY`,
  `VAPID_PRIVATE_KEY`, `FRONTEND_URL` (redirect after login).
- Development and production use separate GitHub OAuth Apps (different callback URLs).
- Development OAuth App callback URL: `http://localhost:5173/login/oauth2/code/github`.
  The Vite proxy shorthand (`'/oauth2': 'http://localhost:8080'`) sets `changeOrigin: true`, so Spring sends GitHub a
  `redirect_uri` with port 8080. GitHub accepts a different port for loopback addresses (`localhost`), so a successful
  login returns to port 8080. A cancelled login returns to the registered URL on port 5173; the proxy forwards
  `/login/oauth2` to Spring, which then redirects to `FRONTEND_URL/login?error`.
  The session cookie works on both ports, because cookies for `localhost` do not depend on the port.

## Authentication

- Login only via GitHub (Spring Security OAuth2 Login, Authorization Code flow). No passwords are stored.
- Sessions use the standard Spring session cookie (`JSESSIONID`); sessions are lost on restart, users simply log in again.
- CSRF protection stays enabled (`csrf.spa()`): Spring writes the token to the readable `XSRF-TOKEN` cookie, and axios sends it
  in the `X-XSRF-TOKEN` header automatically. POST/PUT/DELETE without a valid token return 403.
- On the first login an `AppUser` document is created (GitHub id, username, avatar URL, `createdAt`). The GitHub id is the
  document's `_id`, so it is unique without an extra index. Username and avatar URL are updated on every login; `createdAt`
  is set once from the injected `Clock`.
- `CustomOAuth2UserService` (runs once per login) passes the GitHub user to `AppUserService.updateOrCreate`, so the logic
  can be unit-tested with Mockito.
- Endpoints: `GET /api/auth/me` (current user from the `AppUser` document, or 401 when there is no session or no stored user),
  `POST /api/auth/logout` (invalidates the session, deletes `JSESSIONID`, returns 200 instead of a redirect).
- Unauthenticated API calls return 401 (no redirect), so the frontend can show its login page.

## Authorization

- No roles and no admin area in the first version; every user has the same rights.
- Ownership is checked in the backend: every query filters by the logged-in user's id.
- Accessing another user's resource returns 404 (not 403), so the existence of other users' data is not revealed.

## Plants

- Collection `plants`: id, userId (indexed), name, species, location (`INDOOR`/`OUTDOOR`), room,
  windowDirection (`NORTH`/`EAST`/`SOUTH`/`WEST`), windowDistance (`AT_WINDOW`/`UNDER_1M`/`ONE_TO_TWO_M`/`OVER_2M`),
  potSize (`SMALL`/`MEDIUM`/`LARGE`), potMaterial (`PLASTIC`/`CERAMIC`/`TERRACOTTA`), nearHeater (Boolean),
  notes, wateringIntervalDays, lastWateredAt, nextWateringAt, carePlan (embedded), createdAt.
- `windowDistance` is not used for outdoor plants.
- `potSize`, `potMaterial` and `nearHeater` are optional (`null` = unknown); they are added with the AI care plan (epic 5).
  Existing plants need no migration: missing fields are read as `null`.
- No limit on the number of plants.

| Endpoint | Behavior |
|---|---|
| `GET /api/plants` | Own plants |
| `POST /api/plants` | Create (201), triggers the AI care plan |
| `GET /api/plants/{id}` | Details, 404 if not found or foreign |
| `PUT /api/plants/{id}` | Update |
| `DELETE /api/plants/{id}` | Delete incl. watering history (204) |

## Watering Schedule

- Collection `wateringEvents`: id, plantId, userId, wateredAt. Deleted together with the plant.
- `nextWateringAt = lastWateredAt + wateringIntervalDays` (plus weather adjustment for outdoor plants).
- Plants without `lastWateredAt` are due today.
- Dates are calculated in the time zone Europe/Berlin for now (single time zone in the first version).

| Endpoint | Behavior |
|---|---|
| `GET /api/watering/schedule` | Groups: overdue, today, next 7 days |
| `POST /api/plants/{id}/watering` | Mark as watered |
| `PATCH /api/plants/{id}/watering-interval` | Change interval (1–60 days) |

## AI Care Plan and Health Advice

- The OpenAI API is called through an `AiClient` interface; tests use a mock.
- A small, inexpensive model is used, with a timeout and a max token limit; the monthly limit is set in the OpenAI dashboard.
- The prompt contains the species, location details, pot details, notes, the current date (for the season) and the
  user's language.
- The AI returns JSON, which is parsed into a `CarePlan` record (watering interval, light, fertilizer, repotting).
- The care plan is stored in the plant document; the AI is only called when a plant is created or the user regenerates
  the plan or asks for health advice.
- If the AI fails, the plant is saved anyway and the user can set the interval manually.
- AI texts are generated in the user's interface language.

| Endpoint | Behavior |
|---|---|
| `POST /api/plants/{id}/care-plan` | Regenerate the care plan |
| `POST /api/plants/{id}/advice` | Health advice for a described problem (limited length) |

## Reminders (Web Push)

- The frontend is an installable PWA (`vite-plugin-pwa`); on iPhone, Web Push only works after "Add to Home Screen".
- Push subscriptions are stored per user (collection `pushSubscriptions`); VAPID keys come from environment variables.
- A `@Scheduled` job runs every 15 minutes and sends at most one notification per user and day
  (the last sent date is stored to avoid duplicates).
- Expired subscriptions (HTTP 404/410 from the push service) are deleted.

## Weather Adjustment

- Open-Meteo is used for geocoding (city → coordinates) and the forecast; no API key needed.
- Coordinates are stored in the user profile after the city is entered.
- Forecasts are cached for 3 hours.
- Simple rules adjust `nextWateringAt` for outdoor plants only (rain → later, heat → earlier); the reason is shown to the user.
- If the weather service is unavailable, the normal interval is used.

## Backend Package Structure

- Packages by layer (as in the course): `config`, `controller`, `service`, `repository`, `model`, `dto`.

## Frontend Conventions

- Styling with Tailwind CSS v4; theme colors (light and dark mode) are defined once with `@theme` in `frontend/src/index.css`,
  and components use these theme colors instead of hard-coded ones.
- Mobile-first: base classes target phones; larger screens use the `md:` breakpoint (768 px).
- Repeated class combinations are extracted into small React components (e.g. `Button`, `Card`), not copied.
- All UI texts come from translation files (`en.json`, `de.json`, `ru.json`); no hard-coded texts in components.
- Pages load data once and are refreshed manually (no polling).
- Destructive actions use a confirmation modal.

## Error Handling

- API errors use RFC 9457 `ProblemDetail`, created in one `@RestControllerAdvice`.
- Validation errors include an `errors` object (field name → message).
- Users see non-technical messages; technical details are only logged.

## Testing

- Backend unit tests mock the database and external services (Mockito).
- Integration tests (full context, MockMvc, repositories) use an embedded MongoDB started by Flapdoodle (course
  requirement); each test cleans the collections it uses.
- Tests never depend on `.env` or an external database, so they run the same locally and in CI.
- Controller and security behavior is tested with MockMvc against the full application context.
- Coverage is measured with JaCoCo and analysed in SonarQube Cloud on every push.
