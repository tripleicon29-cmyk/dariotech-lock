package com.dariotech.lock

import android.os.Bundle
import android.app.Activity
import android.app.AlertDialog
import android.widget.*
import android.view.Gravity
import android.graphics.Color
import android.content.Context

class MainActivity : Activity() {
    private lateinit var prefs: android.content.SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("dariotech", Context.MODE_PRIVATE)
        showLockScreen()
    }

    private fun showLockScreen() {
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

        val phone = prefs.getString("phone", "") ?: ""
        val accountView = TextView(this)
        accountView.textSize = 18f
        accountView.setTextColor(Color.YELLOW)
        accountView.gravity = Gravity.CENTER
        accountView.text = if (phone.isEmpty()) "Account: - weka namba yako -" else "Account: $phone"

        val payView = TextView(this)
        payView.text = "\nKifaa chako kimefungwa kwa muda\n\nKiasi: KSh 92\nPaybill: 1530248\n\nLipa kupitia M-Pesa kwa kutumia\nAccount Number iliyo hapo juu"
        payView.textSize = 18f
        payView.setTextColor(Color.WHITE)
        payView.gravity = Gravity.CENTER

        layout.addView(title)
        layout.addView(accountView)
        layout.addView(payView)

        if (phone.isEmpty()) {
            val phoneInput = EditText(this)
            phoneInput.hint = "Weka namba yako ya simu 07XX..."
            phoneInput.setTextColor(Color.WHITE)
            phoneInput.setHintTextColor(Color.GRAY)
            val saveBtn = Button(this)
            saveBtn.text = "HIFADHI NAMBA YANGU"
            saveBtn.setOnClickListener {
                val p = phoneInput.text.toString().trim()
                if (p.length < 10) { Toast.makeText(this, "Weka namba sahihi", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                prefs.edit().putString("phone", p).apply()
                showLockScreen()
            }
            layout.addView(phoneInput)
            layout.addView(saveBtn)
        } else {
            val mpesaInput = EditText(this)
            mpesaInput.hint = "Weka M-Pesa Code mfano QK7X..."
            mpesaInput.setTextColor(Color.WHITE)
            mpesaInput.setHintTextColor(Color.GRAY)

            val paidBtn = Button(this)
            paidBtn.text = "NIMELIPA - PATA UNLOCK CODE"
            paidBtn.setOnClickListener {
                val code = mpesaInput.text.toString().trim()
                if (code.length < 8) { Toast.makeText(this, "Weka M-Pesa Code sahihi", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                // Tengeneza Unlock Code ya tarakimu 6 kutokana na M-Pesa Code
                val unlock = (Math.abs(code.hashCode()) % 900000 + 100000).toString()
                prefs.edit().putString("unlock_code", unlock).apply()
                AlertDialog.Builder(this)
                    .setTitle("✅ Unlock Code Yako")
                    .setMessage("Unlock Code yako ni:\n\n$unlock\n\nAccount: $phone\n\nIandike hapo chini ili kufungua kifaa.")
                    .setPositiveButton("SAWA", null)
                    .show()
            }

            val unlockInput = EditText(this)
            unlockInput.hint = "Weka Unlock Code hapa"
            unlockInput.setTextColor(Color.WHITE)
            unlockInput.setHintTextColor(Color.GRAY)

            val unlockBtn = Button(this)
            unlockBtn.text = "FUNGUA KIFAA"
            unlockBtn.setOnClickListener {
                val entered = unlockInput.text.toString().trim()
                val saved = prefs.getString("unlock_code", "") ?: ""
                if (entered.isNotEmpty() && entered == saved) {
                    prefs.edit().putBoolean("unlocked", true).apply()
                    Toast.makeText(this, "Kifaa kimefunguliwa!", Toast.LENGTH_LONG).show()
                    showUnlockedScreen()
                } else {
                    Toast.makeText(this, "Unlock Code sio sahihi", Toast.LENGTH_SHORT).show()
                }
            }
            layout.addView(mpesaInput)
            layout.addView(paidBtn)
            layout.addView(unlockInput)
            layout.addView(unlockBtn)
        }

        val help = TextView(this)
        help.text = "\nMsaada: 0185842768"
        help.setTextColor(Color.GRAY)
        help.gravity = Gravity.CENTER
        layout.addView(help)
        setContentView(layout)
    }

    private fun showUnlockedScreen() {
        val tv = TextView(this)
        tv.text = "✅ Kifaa Kimefunguliwa\n\nAsante kwa kulipa!"
        tv.textSize = 22f
        tv.setTextColor(Color.WHITE)
        tv.gravity = Gravity.CENTER
        setContentView(tv)
    }

    override fun onBackPressed() {}
}
