# Deployment

The application runs as a Docker container on Render. The image is built by GitHub Actions and published to Docker Hub.
It is reachable via HTTPS at the Render URL (see `docs/memory.md` for the current URL).

## Requirements

- Docker Hub account with a repository for the image and an access token
- Render account
- MongoDB Atlas cluster with a production database and a database user with `readWrite` on it;
  Network Access must allow connections from Render
- GitHub OAuth App for production with the callback URL `https://<render-url>/login/oauth2/code/github`
- OpenAI API key with a monthly usage limit
- VAPID key pair for Web Push
- GitHub repository secrets: `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN`, `RENDER_DEPLOY_HOOK`, `SONAR_TOKEN`

## Build locally

```bash
docker build -t rootine-plants .
docker run --env-file .env -p 8080:8080 rootine-plants
# open http://localhost:8080
```

## First deployment

1. Merge to `main`; GitHub Actions builds the image and pushes it to Docker Hub.
2. Render → New → Web Service → "Deploy an existing image" → `<dockerhub-user>/rootine-plants:latest`.
3. Set the environment variables on Render (all variables from `.env.example`, with production values;
   `FRONTEND_URL` = the Render URL).
4. Deploy and check the logs until Spring Boot reports `Started ... Application`.
5. Copy the service's deploy hook URL into the GitHub secret `RENDER_DEPLOY_HOOK`.
6. Open the URL, log in with GitHub, and add a test plant.
7. On the iPhone: open the URL in Safari → Share → "Add to Home Screen", then enable reminders.

## Updates

- Every merge to `main` builds a new image and triggers the deploy hook; Render pulls the new image and restarts.
- New environment variables must be added on Render before merging code that needs them.

## Operation

| Task | Where |
|---|---|
| Status and logs | Render dashboard → service → Logs |
| Restart | Render dashboard → Manual Deploy → Restart |
| Roll back | Render dashboard → Events → redeploy an earlier image |
| Database | MongoDB Atlas dashboard |
| AI costs | OpenAI dashboard → Usage |

## Notes

- Sessions are stored in memory; after a restart users have to log in again.
- On a free Render plan the service may sleep when unused; the first request is then slow, and scheduled
  reminders may be missed (see Jira RP-35).
- Back up the production database regularly (Atlas snapshots or `mongodump`).
