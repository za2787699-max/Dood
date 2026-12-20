package com.dood.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(48, 48, 48, 48)

        val title = TextView(this)
        title.text = "Dood"
        title.textSize = 32f
        title.gravity = Gravity.CENTER

        val info = TextView(this)
        info.text = "Neeche wala button dabao, phir list mein Dood ko ON karo."
        info.textSize = 18f
        info.gravity = Gravity.CENTER
        info.setPadding(0, 32, 0, 32)

        val button = Button(this)
        button.text = "Notification access ON karo"
        button.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(button)
        setContentView(layout)
    }
}
