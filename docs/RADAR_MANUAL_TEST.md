# Dood Radar — Manual test checklist

Use the preview branch only. Do not enter real client data, passwords, payment details, or private messages.

## Open the prototype
1. Open the GitHub Pages preview URL for the branch, or open `radar.html` from the branch in a preview environment.
2. Confirm the page fits a phone screen and the four navigation tabs are visible.
3. Confirm the empty dashboard shows zero clients and zero promises.

## Client Memory
- Add a test client named `Demo Client`.
- Add a company and short test note.
- Search for the client by name and company.
- Edit the client and confirm the updated details appear.
- Tap the Promise shortcut and confirm the new promise is linked to that client.

## Smart Capture
- Save a short test note with no client.
- Save another note linked to Demo Client.
- Change the capture type and save a third note.
- Confirm recent captures appear on Today and in Saved Captures.
- Delete one test capture and confirm it disappears.

## Promise Tracker
- Add one promise due today.
- Add one promise due yesterday.
- Add one promise with no due date.
- Confirm Today counts due-today and overdue items correctly.
- Mark a promise Done, then Reopen it.
- Confirm completed promises no longer count as open.

## Backup
- Export a JSON backup.
- If possible, check that the file downloads and has a `.json` extension.
- Add one more test item, then import the earlier backup.
- Confirm the app asks before replacing current data and restores the earlier state.

## Important browser-storage check
- Refresh the page and confirm test data remains on the same browser/device.
- Do not assume data syncs to another phone or computer. Current prototype uses local browser storage only.
- Clearing browser site data may erase this prototype's saved records. Export a backup first.

## Report a problem
Send the exact screen/step, what you tapped, what happened, and what you expected. A screenshot is useful; hide personal details first.
