# Dood

Dood is an experimental AI assistant project. The repository currently contains:
- A browser/PWA assistant in `index.html` with an animated orb, Groq-compatible chat routed through a Cloudflare Worker, speech input/output, and user-confirmed Android actions.
- An early client-workflow prototype in `radar.html` (Dood Radar).
- An Android WebView wrapper under `android/`.

## Dood Radar MVP

Open `radar.html` on GitHub Pages to try the local-first prototype. It includes:
- Daily Radar: due and overdue follow-ups, open promises, active clients.
- Client memory: client/company context.
- Smart Capture: save message and meeting notes.
- Promise Tracker: record commitments, owners, and due dates.
- JSON export/import for a manual backup.

**Important:** this is a prototype, not a production SaaS. Radar data is currently stored in the browser's localStorage on one device. It is not encrypted, synced, multi-user, or backed by an authenticated server. Do not store passwords, payment details, private client credentials, or other sensitive information. Production use requires authentication, server-side storage, access controls, backups, and a privacy review.

## Development

The browser app is static HTML/CSS/JavaScript. The Android wrapper is a Gradle project in `android/`. The existing assistant and the Radar prototype are intentionally separate while the new workflow is validated, so the current assistant entry point is not replaced.

## Current release status

Dood is not ready for paid customer deployment yet. See [Product plan](docs/PRODUCT_PLAN.md) and [Security policy](SECURITY.md) for known gaps and next steps.
