(() => {
  "use strict";

  // Privacy-first MVP: message text is checked locally in this tab.
  // No WhatsApp message content is sent to Dood or any external server.
  if (window.__doodScamAlertLoaded) return;
  window.__doodScamAlertLoaded = true;

  const seen = new WeakSet();
  let sirenEnabled = false;
  let audioContext = null;
  let lastAlertAt = 0;

  const style = document.createElement("style");
  style.textContent = `
    #dood-scam-control{position:fixed;right:16px;bottom:16px;z-index:2147483647;
      font:13px Arial,sans-serif;color:#fff;background:#172033;border:1px solid #52617c;
      border-radius:12px;padding:10px 12px;box-shadow:0 4px 18px #0005;max-width:250px}
    #dood-scam-control button{margin-top:7px;border:0;border-radius:8px;padding:7px 10px;
      font-weight:700;cursor:pointer;background:#f5c451;color:#171717}
    #dood-scam-toast{position:fixed;top:16px;right:16px;z-index:2147483647;
      max-width:340px;background:#7f1d1d;color:white;padding:14px 16px;border-radius:12px;
      box-shadow:0 5px 22px #0006;font:14px/1.4 Arial,sans-serif}
  `;
  document.documentElement.appendChild(style);

  const panel = document.createElement("div");
  panel.id = "dood-scam-control";
  panel.innerHTML = '<strong>Dood Scam Alert</strong><div id="dood-scam-state">Local scan is on · siren is off</div><button type="button" id="dood-scam-enable">Enable siren</button>';
  document.documentElement.appendChild(panel);

  panel.querySelector("#dood-scam-enable").addEventListener("click", async () => {
    try {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) throw new Error("Audio unavailable");
      audioContext = audioContext || new Ctx();
      await audioContext.resume();
      sirenEnabled = true;
      panel.querySelector("#dood-scam-state").textContent = "Local scan and siren are on";
      panel.querySelector("#dood-scam-enable").textContent = "Siren enabled";
      panel.querySelector("#dood-scam-enable").disabled = true;
    } catch (_) {
      panel.querySelector("#dood-scam-state").textContent = "Could not enable sound. Check browser sound settings.";
    }
  });

  const has = (text, pattern) => pattern.test(text);
  function assess(raw) {
    const t = raw.toLowerCase();
    const asksCode = has(t, /\b(otp|one[- ]time password|verification code|atm pin|pin code|cvv|password)\b/) &&
      has(t, /\b(send|share|tell|batao|btao|bhejo|bhej do|provide|confirm)\b/);
    const prize = has(t, /\b(prize|lottery|you won|you have won|lucky draw|inaam|inam|mubarak|winner)\b/);
    const money = has(t, /\b(fee|payment|transfer|money|rupees|rs\.?|easypaisa|jazzcash|bank account|paise|paisa)\b/);
    const urgency = has(t, /\b(urgent|immediately|right now|within.*hours|foran|fauran|jaldi|account.*block|blocked)\b/);
    const link = /https?:\/\/|www\.|bit\.ly|tinyurl|t\.co/i.test(t);
    const suspiciousLink = /bit\.ly|tinyurl|t\.co|cutt\.ly|rb\.gy/i.test(t);
    let score = 0;
    const reasons = [];
    if (asksCode) { score += 8; reasons.push("asks for a private code or password"); }
    if (prize && (money || link)) { score += 5; reasons.push("unexpected prize linked to money or a link"); }
    if (money && urgency) { score += 4; reasons.push("urgent payment language"); }
    if (suspiciousLink) { score += 3; reasons.push("shortened link"); }
    if (link && urgency) { score += 2; reasons.push("urgent message contains a link"); }
    return score >= 7 ? { score: Math.min(10, score), reasons } : null;
  }

  function playSiren() {
    if (!sirenEnabled || !audioContext) return;
    const start = audioContext.currentTime;
    for (let i = 0; i < 3; i++) {
      const osc = audioContext.createOscillator();
      const gain = audioContext.createGain();
      osc.type = "sawtooth";
      osc.frequency.setValueAtTime(780, start + i * 0.48);
      osc.frequency.linearRampToValueAtTime(520, start + i * 0.48 + 0.22);
      gain.gain.setValueAtTime(0.0001, start + i * 0.48);
      gain.gain.exponentialRampToValueAtTime(0.16, start + i * 0.48 + 0.025);
      gain.gain.setValueAtTime(0.16, start + i * 0.48 + 0.22);
      gain.gain.exponentialRampToValueAtTime(0.0001, start + i * 0.48 + 0.3);
      osc.connect(gain).connect(audioContext.destination);
      osc.start(start + i * 0.48);
      osc.stop(start + i * 0.48 + 0.32);
    }
  }

  function alertUser(result) {
    const now = Date.now();
    if (now - lastAlertAt < 8000) return;
    lastAlertAt = now;
    const old = document.getElementById("dood-scam-toast");
    if (old) old.remove();
    const toast = document.createElement("div");
    toast.id = "dood-scam-toast";
    const heading = document.createElement("strong");
    heading.textContent = "⚠ Possible scam detected · " + result.score + "/10";
    const detail = document.createElement("div");
    detail.textContent = result.reasons.join("; ") + ". Do not share codes or send money until verified.";
    toast.append(heading, detail);
    document.documentElement.appendChild(toast);
    playSiren();
    window.setTimeout(() => toast.remove(), 9000);
  }

  function scan() {
    document.querySelectorAll("[data-pre-plain-text]").forEach(node => {
      if (seen.has(node)) return;
      seen.add(node);
      const text = (node.innerText || node.textContent || "").trim();
      if (!text) return;
      const result = assess(text);
      if (result) alertUser(result);
    });
  }

  scan();
  const observer = new MutationObserver(() => scan());
  observer.observe(document.body, { childList: true, subtree: true });
  window.addEventListener("pagehide", () => observer.disconnect(), { once: true });
})();
