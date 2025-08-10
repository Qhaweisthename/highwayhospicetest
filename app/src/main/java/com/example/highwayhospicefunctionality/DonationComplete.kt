package com.example.highwayhospicefunctionality

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class DonationComplete : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_donation_complete)

        val status = intent.getStringExtra("paymentStatus") ?: "UNKNOWN"
        val ref = intent.getStringExtra("reference") ?: ""
        val pfId = intent.getStringExtra("pfPaymentId") ?: ""

        // Set headline text
        findViewById<TextView>(R.id.textSuccess)?.text =
            if (status.equals("COMPLETE", true)) "Donation successful!"
            else "Donation not completed"

        // (Optional) If your layout has these TextViews, show details:
        findViewById<TextView?>(R.id.textBody)?.let { tv ->
            val details = buildString {
                appendLine("Status: $status")
                if (ref.isNotBlank()) appendLine("Reference: $ref")
                if (pfId.isNotBlank()) appendLine("PayFast ID: $pfId")
            }.trim()
            if (details.isNotEmpty()) tv.text = details
        }

        // You can also wire up buttons here, e.g.:
        // findViewById<Button>(R.id.btnDone)?.setOnClickListener { finish() }
        // findViewById<Button>(R.id.btnReceipt)?.setOnClickListener { /* generate or open receipt */ }
    }
}
