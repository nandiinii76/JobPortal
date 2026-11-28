# Job Portal

Local development instructions for the Spring Boot API and React client. This project is not deployed by these steps.

## Requirements

- Java 21 and Maven 3.8+
- Node.js 18 or newer and npm
- A local MySQL server

## Configure MySQL and the backend

Create a local database named `jobportal` in MySQL. In `job-backend`, copy `.env.example` to `.env` and set `DB_USERNAME`, `DB_PASSWORD`, and a private `JWT_SECRET` of at least 32 characters. Add mail credentials only if you want to test email delivery. Keep `.env` private; it is ignored by Git.

In a macOS/Linux terminal:

```sh
cd job-backend
cp .env.example .env
# Edit .env and set local values.
set -a
source .env
set +a
mvn spring-boot:run
```

The default API address is `http://localhost:8080`. `DDL_AUTO=update` lets Hibernate initialize or update the local schema; use a disposable local database for that setting. To check an existing schema without modifying it, use `DDL_AUTO=validate`.

## Configure and start the frontend

In a second terminal:

```sh
cd job-frontend
cp .env.example .env
npm ci
npm start
```

The client opens at `http://localhost:3000` and uses `REACT_APP_API_URL` from its `.env` file. The default is `http://localhost:8080`.

## Local verification

```sh
# Backend compile, package, and test
cd job-backend
mvn clean verify

# Frontend tests and production bundle
cd ../job-frontend
npm test -- --watchAll=false
npm run build
```

## Environment variables

Backend variables are listed in [`job-backend/.env.example`](job-backend/.env.example). `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` are required for a usable local backend. Email settings are optional unless email delivery is being exercised. Frontend configuration is listed in [`job-frontend/.env.example`](job-frontend/.env.example).

## Deployment-readiness checklist

- [ ] Set deployment-specific database, JWT, email, CORS, upload, and logging values outside the repository.
- [ ] Replace the local database account with a least-privilege account and choose a reviewed schema migration process.
- [ ] Configure HTTPS, allowed origins, upload storage, backups, and monitoring for the chosen hosting environment.
- [ ] Run the complete API, database, authorization, and browser workflow checks against that environment.
- [ ] Review dependency audit findings and the remaining frontend lint warnings.
- [ ] Build and deploy manually using the hosting provider's documented process.

No deployment or cloud resources are configured by this project guidance.
