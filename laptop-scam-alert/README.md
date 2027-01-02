# Dood Scam Alert for laptop (experimental MVP)

This is an unpacked Chrome/Chromium extension for WhatsApp Web.

## What it does
- Watches newly displayed WhatsApp Web message bubbles locally in the browser tab.
- Uses simple keyword-pattern checks for high-risk combinations (for example, asking for OTP/password, urgent payment language, or prize claims linked to money/links).
- Shows a visible warning and, after the user clicks **Enable siren**, plays three short warning bursts.
- Does not send message text, contact names, or phone numbers to any server.

## Install for a local test
1. Download/clone this repository on the laptop.
2. Open `chrome://extensions` in Chrome.
3. Turn on **Developer mode**.
4. Choose **Load unpacked** and select the `laptop-scam-alert` folder.
5. Open or refresh `https://web.whatsapp.com`.
6. Click **Enable siren** in the Dood Scam Alert panel once.

## Important limitations
- Experimental heuristic only; false positives and missed scams are possible. A green/no-alert state does not mean a message is safe.
- The WhatsApp Web page structure can change and break message detection.
- It only scans messages rendered in the open WhatsApp Web tab; it is not a system-wide laptop monitor.
- Sound depends on browser and operating-system audio settings.
- This is not a verified release. Test with harmless sample messages before relying on it.
