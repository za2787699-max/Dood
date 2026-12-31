# Dood Radar — competitor scan (31 December 2026)

## What the market already covers
- **HoneyBook** positions itself as an all-in-one client workflow for independent businesses: communication, proposals, contracts, invoices, scheduling, payments, and workflow automations. This is a broad business-management product, not a narrow memory-first tool. Source: https://www.honeybook.com/crm/freelancers
- **Dubsado** emphasizes configurable client workflows, forms, proposals, contracts, invoicing, and onboarding. Its own comparison describes it as distinct from full sales CRMs and internal project-management systems. Source: https://www.dubsado.com/llm-info
- **Bonsai** is commonly positioned as a freelancer suite combining client management with proposals, contracts, invoicing, time tracking, and tasks. A recent independent comparison highlights the breadth of its bundled workflow. Source: https://dev.to/jordanellisdev/bonsai-vs-honeybook-vs-dubsado-client-management-for-solo-freelancers-55i

## Pain signal to validate
A March 2026 discussion in r/freelancing describes client messages spread across email and spreadsheets, with follow-ups and client requests slipping through; replies also describe CRM tools as too heavy for small solo workflows. This is anecdotal, not market-size evidence, but it is a useful interview hypothesis. Source: https://www.reddit.com/r/freelancing/comments/1s0yash/how_are_you_all_tracking_clients_invoices_and/

## Positioning opportunity
Do **not** try to beat established suites at contracts, invoices, scheduling, portals, or accounting in the first release. Position Dood Radar as the lightweight layer that remembers what happened in client conversations and what must happen next.

Potential product promise:
> “Dood remembers every client commitment and shows you the next follow-up before it slips.”

Differentiation to test:
1. **Client Memory Graph:** a compact timeline of who said what, decisions, preferences, blockers, and linked promises.
2. **Silent Promise Detection:** identify a commitment hidden in a pasted message or meeting note (for example, “I'll send the revised files Friday”), suggest owner and date, show confidence, and require the freelancer to confirm before saving.
3. **Daily Radar:** one short, prioritized list of due/overdue promises and suggested follow-ups, rather than a large project board.
4. **Approval-first follow-up drafts:** draft a message but never send automatically.

## What the current prototype does not prove yet
The current `radar.html` only saves manually entered notes and promises in browser localStorage. It does not yet extract promises with AI, connect inboxes, sync across devices, or send follow-ups. The differentiating features above are product hypotheses until tested with real freelancer interviews and a working secure pilot.

## Validation plan before charging
- Interview 8–12 freelancers in 2–3 service categories; ask for examples of missed follow-ups, not whether they “like the idea.”
- Ask each person to walk through one recent client conversation and manually identify decisions, promises, owner, and next action.
- Run a one-week concierge test: capture synthetic or consented notes, then measure how often Radar surfaces a genuinely useful next action.
- Continue only if users return to the daily list without being reminded and say it prevented a real dropped commitment.
