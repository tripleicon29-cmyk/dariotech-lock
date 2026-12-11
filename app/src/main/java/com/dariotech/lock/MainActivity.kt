package com.dariotech.lock

import android.os.Bundle
import android.app.Activity
import android.widget.TextView
import android.widget.LinearLayout
import android.view.Gravity
import android.graphics.Color

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(Color.BLACK)
        layout.gravity = Gravity.CENTER
        layout.setPadding(40, 40, 40, 40)

        val title = TextView(this)
        title.text = "🔒 DARIOTECH"
        title.textSize = 32f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER

        val msg = TextView(this)
        msg.text = "\nKifaa chako kimefungwa kwa muda.\n\nTafadhali lipa KSh 92\nili kuendelea kutumia kifaa chako.\n\nLIPA KWA M-PESA:\nPaybill: 1530248\nAccount: Namba yako\n\nKwa msaada: 0185842768"
        msg.textSize = 18f
        msg.setTextColor(Color.WHITE)
        msg.gravity = Gravity.CENTER

        layout.addView(title)
        layout.addView(msg)
        setContentView(layout)
    }
    override fun onBackPressed() {
    }
}
