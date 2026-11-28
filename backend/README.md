# Backend starter

Requires Node.js 20+. Set `AI_PROVIDER_API_KEY`, `AI_PROVIDER_URL` (HTTPS chat-completions-compatible endpoint), and `AI_MODEL` on the server. Run `npm install && npm start`. Health endpoint: `GET /health`; rewrite endpoint: `POST /api/humanize` with JSON `{ "text": "...", "style": "Friendly" }`.

Never commit provider credentials. Before public deployment, add authentication, rate limiting, request retention controls, and a privacy policy. The service returns 503 until a provider is configured.