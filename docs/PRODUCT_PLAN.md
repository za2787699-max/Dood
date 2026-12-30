# Dood Radar — Product and delivery plan

## Product direction
**Target first customer:** independent freelancers and small client-service operators.

**Promise:** Dood Radar helps a freelancer remember client context, capture commitments, and follow up at the right time. It should reduce dropped promises and forgotten follow-ups rather than become another generic chatbot or a full project-management suite.

## MVP workflow
1. **Smart Capture:** save a client message, meeting note, or thought with an optional client and category.
2. **Client Memory:** keep a compact client profile and useful working context.
3. **Promise Tracker:** record what was promised, who owns it, and when it is due.
4. **Follow-up Intelligence:** surface overdue and due-today items. The current prototype uses deterministic date rules; AI-based extraction and suggested follow-up drafts are not implemented yet.
5. **Daily Radar:** show open loops and recent captures in one overview.

## Current implementation
- `radar.html` is a standalone, local-first prototype.
- Manual client, capture, and promise entry works in the browser.
- JSON export/import provides a manual backup path.
- No account system, cloud database, cross-device sync, team sharing, email sending, calendar integration, or automated WhatsApp ingestion is implemented.
- The existing assistant in `index.html` remains separate to avoid disrupting the current working app.

## Critical production requirements
- Authentication and per-user data isolation.
- Server-side database and encrypted transport; define retention and deletion behavior.
- Row-level access controls and authorization tests before any multi-user release.
- Server-side AI gateway with secret storage, request limits, abuse monitoring, and strict input/output validation.
- Explicit consent before importing messages or connecting Gmail/Calendar/WhatsApp.
- No auto-send of client messages. Drafts must require user approval.
- Audit trail for edits and exports; reliable backups and restore tests.
- Mobile and desktop usability, accessibility, error states, and automated regression tests.
- Clear pricing, onboarding, support channel, terms, and privacy policy before selling.

## Release gates
### Gate A — Prototype validation
Test with synthetic data only. Verify adding/editing clients, captures, promises, due-date states, export/import, mobile layout, and empty states.

### Gate B — Private pilot
Add authentication, database, per-user isolation, server-side backups, and a privacy/security review. Pilot with a small number of consenting freelancers using non-sensitive test data first.

### Gate C — Paid release
Only after security review, data deletion/export, service monitoring, clear legal/privacy documents, support, billing, and restore tests are complete.

## Out of scope for first MVP
Accounting, invoicing, full project management, video meetings, broad integrations, autonomous email sending, and multi-agent complexity. Prioritize reliable client memory and promise follow-through first.
