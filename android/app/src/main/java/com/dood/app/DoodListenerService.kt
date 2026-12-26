package com.dood.app

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class DoodListenerService : NotificationListenerService(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var hindi = false
    private var lastKey = ""
    private var lastTime = 0L

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val r = tts?.setLanguage(Locale("hi", "IN"))
            hindi = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            if (!hindi) tts?.setLanguage(Locale.US)
            ttsReady = true
        }
    }

    private fun has(text: String, words: String): Boolean =
        Regex("\\b($words)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)

    private fun isScam(t: String): Boolean {
        val code = has(t, "otp|verification code|atm pin|pin code|password|cvv")
        val ask = has(t, "bhejo|bhej do|bhejen|bhejein|send|share|batao|btao|bataen|batayen")
        val prize = has(t, "inaam|inam|lottery|prize|you won|you have won|jeeto|jeet gaye|lucky draw")
        val money = has(t, "paise|paisa|payment|fee|jazzcash|easypaisa|transfer|rupay|rupees")
        val urgent = has(t, "foran|fauran|jaldi|urgent|immediately|block|blocked|band ho")
        val link = t.contains("http", true) || t.contains("bit.ly", true)
        return (code && ask) ||
            (prize && (money || link || ask)) ||
            (money && urgent && ask) ||
            (urgent && link)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName
        if (pkg != "com.whatsapp" && pkg != "com.whatsapp.w4b") return

        val n = sbn.notification ?: return
        if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = n.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: return

        if (title == "WhatsApp") return

        val key = title + "|" + text
        val now = System.currentTimeMillis()
        if (key == lastKey && now - lastTime < 3000) return
        lastKey = key
        lastTime = now

        if (!ttsReady) return
        if (isScam(text)) {
            val warn = if (hindi) "ख़बरदार! ये धोखा हो सकता है। पैसे या कोड मत भेजना।"
                       else "Warning! This may be a scam. Do not send money or codes."
            tts?.speak(warn, TextToSpeech.QUEUE_ADD, null, "scam")
        }
        tts?.speak(title + " ne kaha: " + text, TextToSpeech.QUEUE_ADD, null, "dood")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
