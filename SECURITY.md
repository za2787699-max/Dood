# Security Policy

## Status
Dood is an experimental project and is **not yet approved for production use with confidential client information**.

## Reporting a vulnerability
Please do not publish exploit details, credentials, access tokens, private messages, or personal data in a public issue. Use GitHub's private vulnerability reporting feature for this repository if it is enabled. Otherwise, contact the repository owner privately through their GitHub profile and provide a concise description and safe reproduction steps.

## Current security and privacy limitations
- The repository is public. Never commit API keys, Dood access codes, signing keys, passwords, or customer data.
- The browser assistant routes AI requests through a Cloudflare Worker. The Worker implementation and its authentication, rate limits, logging, CORS, and secret handling must be audited separately before release.
- Browser localStorage is not a secure vault. A browser PIN screen is not equivalent to device-grade encryption or account authentication.
- The Android notification listener can read WhatsApp notification content and send message text to the configured AI Worker for scam analysis. This is highly privacy-sensitive. It must remain opt-in, clearly disclosed, minimized, and tested before any distribution; do not use it with private conversations during development.
- Dood Radar currently stores client notes and commitments in localStorage on the current browser only. It is not encrypted or synced. Use synthetic/test data only.

## Supported versions
No production version is currently designated as supported. Security fixes will be applied to the active development branch while the project remains experimental.
