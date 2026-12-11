# Deploying GenEco Full-Stack on Vercel

Both the static frontend (`geneco/`) and the Spring Boot backend (`geneco/api/`) deploy natively on **Vercel**.

## Architecture

1. **`geneco-backend` (`geneco/api/`)**:
   - Uses `geneco/api/Dockerfile.vercel` (Vercel Container Runtime / Fluid Compute).
   - Builds the Spring Boot 3.4.5 JAR with Java 21 and listens on `${PORT:-80}`.
   - Connects to MongoDB Atlas via `MONGODB_URI` when configured, and safely falls back to a seeded in-memory dataset otherwise.
2. **`geneco-frontend` (`geneco/`)**:
   - Serves the static HTML/CSS/JS frontend via Vercel CDN.
   - `geneco/vercel.json` proxies `/api/:path*` to the live `geneco-backend` Vercel URL so browser API calls are same-origin.

---

## Step 1: Deploy the Backend (`geneco/api`)

```powershell
cd geneco\api
vercel link --yes --project geneco-backend
vercel --prod --yes
```

Optional environment variables in the Vercel project settings for `geneco-backend`:
- `MONGODB_URI`: Your MongoDB Atlas connection string (recommended for persistent storage across container scale-to-zero).
- `JWT_SECRET`: Secret key used to sign member session JWTs.
- `ALLOWED_ORIGINS`: Allowed CORS origins (defaults to `*`).

---

## Step 2: Point Frontend Rewrite to Backend URL & Deploy (`geneco`)

Ensure `geneco/vercel.json` routes `/api/:path*` to your deployed `geneco-backend` production URL, then deploy from `geneco/`:

```powershell
cd ..\
vercel link --yes --project geneco-frontend
vercel --prod --yes
```

## Notes on Vercel Container Functions

Vercel Container Functions automatically scale to zero when idle. `geneco/js/api.js` handles cold-start wakeups smoothly with an automatic retry and status banner.
