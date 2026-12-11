# Project Instructions

## Project

Rootine is a mobile-first web application (PWA) that helps people care for their houseplants: it tracks watering
schedules, sends reminders, and gives AI-generated care advice based on each plant's species and location.
It is a capstone project and a portfolio piece, inspired by existing plant-care apps that are paid for more than five plants.

## Project Structure

- `/frontend` — React frontend application
- `/backend` — Spring Boot backend application
- `/docs` — project requirements and documentation
- `/.github/workflows` — CI/CD pipelines (GitHub Actions)

## Documentation

- `docs/requirements.md` — what the application should do. Read the relevant sections before implementing a feature.
- `docs/architecture.md` — architecture decisions and their reasons. Update it when a decision changes.
- `docs/deployment.md` — how to build, deploy, and operate the application.
- `docs/design.md` — the design prototype (link), colors, fonts, and screen layouts. Follow it when building the UI.
- `docs/memory.md` — local only (gitignored). Working agreements and a short, dated history of decisions.
- Tasks are managed in Jira (project key `RP`). Each task describes its steps, acceptance criteria, and branch.

If a requested change conflicts with these documents, point out the conflict before implementing it.

## Tech Stack

### Frontend

- React
- TypeScript
- Vite
- React Router
- axios (HTTP client; sends the CSRF token automatically)
- Tailwind CSS v4 (via the `@tailwindcss/vite` plugin)
- i18next / react-i18next (English, German, Russian)
- vite-plugin-pwa (installable PWA, Web Push)

### Backend

- Java 25
- Spring Boot 4 (use the current version from start.spring.io)
- Maven
- Lombok
- Spring Web
- Spring Data MongoDB
- Spring Security with OAuth2 Login (GitHub)
- Bean Validation
- OpenAI API (care plans and plant health advice)

### Testing

- JUnit 5, Mockito, MockMvc
- Flapdoodle embedded MongoDB for integration tests

### Infrastructure

- MongoDB Atlas
- Docker image published to Docker Hub
- Render (hosting of the Docker image)
- GitHub Actions (CI/CD)
- SonarQube Cloud and JaCoCo (code quality and test coverage)
- Open-Meteo (weather, no API key)

## Commands

### Backend (in `backend/`)

- Run tests: `./mvnw test`
- Build with coverage report: `./mvnw clean verify`
- Start locally: `./mvnw spring-boot:run`

### Frontend (in `frontend/`)

- Install dependencies: `npm install`
- Start dev server: `npm run dev`
- Lint: `npm run lint`
- Build (includes type check): `npm run build`

## Architecture

- Keep business logic outside controllers.
- Use Controller → Service → Repository where applicable.
- Use DTOs (Java records) for API requests and responses; do not expose MongoDB documents directly.
- Do not introduce layers or abstractions without a concrete reason.
- Frontend communicates with the backend through HTTP (`/api/...`).
- During local development, use the Vite development proxy to avoid unnecessary CORS configuration.
- Every user only sees and changes their own data: always filter by the logged-in user's id in the service layer.
- External services (OpenAI, Open-Meteo, Web Push) are accessed through small interfaces so they can be mocked in tests.
- Calls to the OpenAI API cost money: store AI results and only call the AI on explicit user actions.
- Inject `java.time.Clock` where code depends on the current date or time.

## Code Quality

- Code must not introduce SonarQube issues (bugs, vulnerabilities, code smells); check with SonarQube for IDE.
- New backend logic needs unit tests; keep the coverage measured by JaCoCo high, but do not write tests only for coverage.
- Code, comments, identifiers, and commit messages are in English.

## Development Principles

- Prefer simple solutions over unnecessary abstractions.
- Inspect the existing codebase before introducing new patterns or dependencies.
- Prefer existing project conventions over personal preferences.
- Preserve existing functionality unless a change explicitly requires modifying it.
- Avoid unnecessary refactoring.
- Prefer incremental changes over large rewrites.
- Keep changes focused on the requested task.
- Do not modify unrelated code.
- Do not introduce new frameworks without discussing it first.
- Do not add new dependencies without a concrete reason.
- This is a learning project: when implementing something, briefly explain the concepts behind it.
- The user is new to Tailwind CSS: when writing Tailwind classes, briefly explain what the less obvious ones do.
- Keep Tailwind markup readable: extract repeated class combinations into small React components instead of copying them.

## Security

- Never commit secrets, credentials, API keys, private keys, or `.env` files.
- Never print secrets or private keys in logs or command output.
- Never expose credentials in source code.
- Use environment variables or local configuration for secrets (see `.env.example`).

## Verification

After making changes:

- Run relevant frontend type checks, linting, and builds.
- Run relevant backend tests and builds.
- Verify both frontend and backend when a change affects their integration.
- Do not consider a task complete if relevant verification fails.

## Claude Code Workflow

- For non-trivial changes, first inspect the relevant code and propose an implementation plan.
- Wait for approval before implementing non-trivial changes.
- Small, obvious changes may be implemented directly when explicitly requested.
- Before implementing larger features, inspect the existing architecture, the relevant requirements, and the Jira task.
- Do not claim a task is complete without verifying the result.

## Git

- Setup phase: until the branch protection rule for `main` is active (Jira task RP-17), setup commits may go directly to `main`.
- After that, `main` is protected by a classic branch protection rule: never push to `main` directly. All changes go through
  a pull request that needs one approval from a classmate or coach and passing checks.
  Reviewers are not collaborators, so GitHub does not count their approval: the owner merges with the admin bypass,
  but only after an approval and green checks. This is a working agreement, not enforced by GitHub.
- Keep the number of pull requests small: one pull request per epic or larger feature (as planned in the Jira epic),
  not one per small task. Use several focused commits inside the branch instead.
- Branch names follow `<type>/<jira-key>-<short-description>`, e.g. `feature/RP-2-authentication`.
  Types: `feature`, `fix`, `refactor`, `docs`, `test`, `chore`. The branch name of each task is written in its Jira issue.
- Commit messages follow Conventional Commits in English, e.g. `feat(plants): add plant form`.
  Mention the Jira keys in the pull request title or description.
- Keep changes logically focused.
- Do not modify Git history unless explicitly requested.
- Never commit or push changes unless explicitly requested.
- Never commit secrets.

## Development Environment

- Local development host: macOS with IntelliJ IDEA.
- Claude may work in a separate environment (e.g. a cloud sandbox with access to the project folder).
- The application is deployed as a Docker image on Render.
- Do not assume that commands available on the development host are available inside the Claude environment.
- Prefer commands and tooling available within the current execution environment.
- When environment-specific behavior matters, explicitly distinguish between the development host, the Claude environment, and the deployment target.
