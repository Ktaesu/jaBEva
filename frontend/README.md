# Quiz PWA frontend

Next.js 16 PWA for the quiz app (study by category/keyword, answers stored locally in IndexedDB via Dexie).
The browser calls `/api/*`; Next rewrites that to the Spring Boot backend (see `../backend`).

## Commands

```bash
npm ci
npm test          # Vitest
npm run lint
npm run build
npm run start     # serve the production build
```

## BACKEND_URL

`BACKEND_URL` (see `.env.example`) is the target of the `/api/*` rewrite. It is read at **build** time:
the rewrite is baked into the routes manifest, so changing it requires a rebuild
(on Vercel: set it as an environment variable before the build).

## Observation about `next dev` on Windows

On the Windows machine used for development, `next dev` failed with a `.next` filesystem error.
The path that was verified there was `next build` followed by `next start`. This is an observation, not a diagnosed fix.
