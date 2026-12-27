package com.dood.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var button: Button
    private lateinit var web: WebView
    private var tts: TextToSpeech? = null
    private var ears: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var quiet: Runnable? = null

    private val bridgeJs = """
        (function(){
          if(window.__dn) return; window.__dn=1;
          function R(){ this.lang="hi-IN"; }
          R.prototype.start=function(){ window.__rec=this; DoodNative.listen(this.lang); };
          R.prototype.abort=R.prototype.stop=function(){ DoodNative.stopListen(); };
          window.SpeechRecognition=R; window.webkitSpeechRecognition=R;
          window.__sr=function(t,d){
            var r=window.__rec; if(!r) return;
            if(t==="start"&&r.onstart) r.onstart();
            if(t==="result"&&r.onresult) r.onresult({results:[[{transcript:d}]]});
            if(t==="error"&&r.onerror) r.onerror({error:d});
            if(t==="end"){ window.__rec=null; if(r.onend) r.onend(); }
          };
          window.SpeechSynthesisUtterance=function(t){ this.text=t; this.lang="hi-IN"; };
          var s={speaking:false,
            speak:function(u){ window.__u=u; s.speaking=true; DoodNative.speak(u.text,u.lang||"hi-IN"); },
            cancel:function(){ window.__u=null; s.speaking=false; DoodNative.stopSpeak(); }};
          Object.defineProperty(window,"speechSynthesis",{value:s,configurable:true});
          window.__tts=function(t){
            var u=window.__u; if(!u) return;
            if(t==="start"&&u.onstart) u.onstart();
            if(t==="end"){ s.speaking=false; window.__u=null; if(u.onend) u.onend(); }
          };
        })();
    """

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.fitsSystemWindows = true

        button = Button(this)
        button.text = "Notification access ON karo"
        button.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        tts = TextToSpeech(this) { }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { js("window.__tts&&__tts('start')") }
            override fun onDone(utteranceId: String?) { js("window.__tts&&__tts('end')") }
            override fun onError(utteranceId: String?) { js("window.__tts&&__tts('end')") }
        })

        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Bridge(), "DoodNative")
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                view.evaluateJavascript(bridgeJs, null)
                saveCode()
            }
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.host == "za2787699-max.github.io") return false
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, request.url))
                } catch (e: Exception) {
                }
                return true
            }
        }
        web.loadUrl("https://za2787699-max.github.io/Dood/")

        layout.addView(button)
        layout.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(layout)
    }

    override fun onPause() {
        super.onPause()
        saveCode()
    }

    private fun saveCode() {
        web.evaluateJavascript("localStorage.getItem('doodCode')") { v ->
            if (v != null && v != "null") {
                getSharedPreferences("dood", MODE_PRIVATE).edit()
                    .putString("code", v.trim('"')).apply()
            }
        }
    }

    private fun js(code: String) {
        runOnUiThread { web.evaluateJavascript(code, null) }
    }

    private fun event(type: String, data: String = "") {
        js("window.__sr&&__sr('$type',${JSONObject.quote(data)})")
    }

    private fun closeEars() {
        quiet?.let { handler.removeCallbacks(it) }
        quiet = null
        ears?.destroy()
        ears = null
    }

    inner class Bridge {
        @JavascriptInterface
        fun listen(lang: String) { runOnUiThread { startEars(lang) } }

        @JavascriptInterface
        fun stopListen() {
            runOnUiThread {
                closeEars()
                event("end")
            }
        }

        @JavascriptInterface
        fun speak(text: String, lang: String) { runOnUiThread { talk(text, lang) } }

        @JavascriptInterface
        fun stopSpeak() { runOnUiThread { tts?.stop() } }
    }

    private fun talk(text: String, lang: String) {
        val t = text.replace("*", "").replace("#", "")
        val low = t.lowercase()
        var pitch = 1.0f
        var speed = 1.1f
        if (listOf("sorry", "afsos", "maaf", "dukh").any { low.contains(it) }) {
            pitch = 0.85f
            speed = 0.95f
        } else if (listOf("!", "zabardast", "mubarak", "shabash", "great").any { low.contains(it) }) {
            pitch = 1.2f
            speed = 1.15f
        } else if (low.contains("?")) {
            pitch = 1.1f
        }
        tts?.setLanguage(Locale.forLanguageTag(lang))
        tts?.setPitch(pitch)
        tts?.setSpeechRate(speed)
        tts?.speak(t, TextToSpeech.QUEUE_FLUSH, null, "dood")
    }

    private fun startEars(lang: String) {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
            event("error", "Allow dabao, phir Mic dobara dabao")
            event("end")
            return
        }
        closeEars()
        val mine = SpeechRecognizer.createSpeechRecognizer(this)
        ears = mine
        var heard = ""

        fun finish(text: String, problem: String = "") {
            if (ears !== mine) return
            closeEars()
            if (text.isNotBlank()) event("result", text)
            else if (problem.isNotEmpty()) event("error", problem)
            event("end")
        }

        val done = Runnable { finish(heard) }
        quiet = done

        mine.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { event("start") }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onPartialResults(partialResults: Bundle?) {
                if (ears !== mine) return
                val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                if (text.isNotBlank() && text != heard) {
                    heard = text
                    handler.removeCallbacks(done)
                    handler.postDelayed(done, 1000)
                }
            }
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: heard
                finish(text)
            }
            override fun onError(error: Int) {
                val name = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "no-speech"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "not-allowed"
                    else -> "code $error"
                }
                finish(heard, name)
            }
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        mine.startListening(intent)
    }

    override fun onResume() {
        super.onResume()
        val list = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: ""
        button.visibility = if (list.contains("$packageName/")) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        closeEars()
        tts?.shutdown()
        super.onDestroy()
    }
}
