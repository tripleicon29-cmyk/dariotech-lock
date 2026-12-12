package com.dariotech.lock

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("DariotechLock", MODE_PRIVATE)

        val accountText = findViewById<TextView>(R.id.accountText)
        val statusText = findViewById<TextView>(R.id.statusText)
        val phoneInput = findViewById<EditText>(R.id.phoneInput)
        val savePhoneBtn = findViewById<Button>(R.id.savePhoneBtn)
        val mpesaInput = findViewById<EditText>(R.id.mpesaInput)
        val nimelipaBtn = findViewById<Button>(R.id.nimelipaBtn)
        val unlockInput = findViewById<EditText>(R.id.unlockInput)
        val funguaBtn = findViewById<Button>(R.id.funguaBtn)

        // --- CHECK EXPIRY: SIKU 1 ---
        val unlockUntil = prefs.getLong("unlockUntil", 0)
        var isUnlocked = prefs.getBoolean("unlocked", false) && System.currentTimeMillis() < unlockUntil

        // Kama muda umeisha, funga tena
        if (prefs.getBoolean("unlocked", false) && System.currentTimeMillis() >= unlockUntil) {
            prefs.edit().putBoolean("unlocked", false).apply()
            isUnlocked = false
            Toast.makeText(this, "Muda wa siku 1 umeisha. Lipa tena kuendelea.", Toast.LENGTH_LONG).show()
        }

        val savedPhone = prefs.getString("phone", "")

        if (savedPhone.isNullOrEmpty()) {
            // HAJAWEKA NAMBA
            accountText.text = "- weka namba yako -"
            accountText.setTextColor(android.graphics.Color.BLACK)
            phoneInput.visibility = android.view.View.VISIBLE
            savePhoneBtn.visibility = android.view.View.VISIBLE
            mpesaInput.visibility = android.view.View.GONE
            nimelipaBtn.visibility = android.view.View.GONE
            unlockInput.visibility = android.view.View.GONE
            funguaBtn.visibility = android.view.View.GONE

            savePhoneBtn.setOnClickListener {
                val phone = phoneInput.text.toString().trim()
                if (phone.length < 10) {
                    Toast.makeText(this, "Weka namba sahihi 07XX...", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putString("phone", phone).apply()
                    recreate()
                }
            }
        } else {
            // AMESHAWEKA NAMBA
            accountText.text = savedPhone
            accountText.setTextColor(android.graphics.Color.BLACK)
            phoneInput.visibility = android.view.View.GONE
            savePhoneBtn.visibility = android.view.View.GONE

            if (isUnlocked) {
                // KIFAA KIMEFUNGULIWA - FIX RANGI: NYEUSI
                statusText.setTextColor(android.graphics.Color.BLACK)
                val remainingHours = (unlockUntil - System.currentTimeMillis()) / (60 * 60 * 1000)
                statusText.text = "✅ Kifaa Kimefunguliwa\nAsante kwa kulipa!\nItafungwa tena baada ya masaa $remainingHours"
                mpesaInput.visibility = android.view.View.GONE
                nimelipaBtn.visibility = android.view.View.GONE
                unlockInput.visibility = android.view.View.GONE
                funguaBtn.visibility = android.view.View.GONE
            } else {
                // KIFAA KIMEFUNGWA
                statusText.setTextColor(android.graphics.Color.RED)
                statusText.text = "🔒 Kifaa Kimefungwa\nLipa KSh 92\nPaybill: 1530248\nAccount: $savedPhone"
                mpesaInput.visibility = android.view.View.VISIBLE
                nimelipaBtn.visibility = android.view.View.VISIBLE
                unlockInput.visibility = android.view.View.VISIBLE
                funguaBtn.visibility = android.view.View.VISIBLE

                nimelipaBtn.setOnClickListener {
                    val mpesaCode = mpesaInput.text.toString().trim().uppercase()
                    if (mpesaCode.length < 6) {
                        Toast.makeText(this, "Weka M-Pesa Code sahihi", Toast.LENGTH_SHORT).show()
                    } else {
                        // Tengeneza Unlock Code kutoka M-Pesa Code
                        val unlockCode = "DT-" + mpesaCode.takeLast(4) + "-" + savedPhone.takeLast(4)
                        prefs.edit().putString("expectedUnlock", unlockCode).apply()
                        Toast.makeText(this, "Unlock Code yako ni: $unlockCode\nIandike chini na bonyeza FUNGUA KIFAA", Toast.LENGTH_LONG).show()
                        unlockInput.setText(unlockCode)
                    }
                }

                funguaBtn.setOnClickListener {
                    val entered = unlockInput.text.toString().trim().uppercase()
                    val expected = prefs.getString("expectedUnlock", "")
                    if (entered.isEmpty()) {
                        Toast.makeText(this, "Weka Unlock Code kwanza", Toast.LENGTH_SHORT).show()
                    } else if (entered == expected) {
                        // FUNGUA KWA SIKU 1
                        val until = System.currentTimeMillis() + 24 * 60 * 60 * 1000
                        prefs.edit()
                            .putBoolean("unlocked", true)
                            .putLong("unlockUntil", until)
                            .apply()
                        recreate()
                    } else {
                        Toast.makeText(this, "Unlock Code si sahihi. Bonyeza NIMELIPA kwanza.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
