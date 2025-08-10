// DonationFragment.kt
package com.example.highwayhospicefunctionality

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.highwayhospicefunctionality.databinding.FragmentDonationBinding
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.net.URLEncoder
import java.util.UUID

class DonationFragment : Fragment(R.layout.fragment_donation) {

    private var _binding: FragmentDonationBinding? = null
    private val binding get() = _binding!!

    private var selectedFrequency: String = "One time"
    private var selectedPresetAmount: Double? = null

    // Sandbox merchant (replace with your sandbox merchant if you have one)
    private val merchantId = "10000100"
    private val merchantKey = "46f0cd694581a"

    // Your hosted HTTPS bridge pages (already deployed)
    private val returnUrl = "https://qhaweisthename.github.io/payfast-links/pf-return.html"
    private val cancelUrl = "https://qhaweisthename.github.io/payfast-links/pf-cancel.html"

    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDonationBinding.bind(view)

        // Back
        binding.backButton.setOnClickListener { parentFragmentManager.popBackStack() }

        // Frequency toggle
        binding.btnOneTime.setOnClickListener { setFrequency(true) }
        binding.btnMonthly.setOnClickListener { setFrequency(false) }
        setFrequency(true)

        // Presets
        binding.btnR200.setOnClickListener { choosePreset(200.0) }
        binding.btnR400.setOnClickListener { choosePreset(400.0) }
        binding.btnR800.setOnClickListener { choosePreset(800.0) }
        binding.editTextCustomAmount.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) { selectedPresetAmount = null; stylePreset(null) }
        }

        // Donate → create pending doc → open PayFast
        binding.btnDonateNow.setOnClickListener {
            val amount = readAmountOrShowError() ?: return@setOnClickListener

            // Add your real donor fields later
            val donorName = "Anonymous"
            val donorEmail = "donor@example.com"

            val reference = "HH-${UUID.randomUUID().toString().take(8)}"
            val donationDoc = hashMapOf(
                "donationType" to selectedFrequency,
                "amount" to amount,
                "reference" to reference,
                "donationConfirmed" to false,
                "paymentStatus" to "INITIATED",
                "dateSubmitted" to Timestamp.now(),
                "donorName" to donorName,
                "donorEmail" to donorEmail
            )

            // 1) Create doc first, get its docId
            db.collection("donations")
                .add(donationDoc)
                .addOnSuccessListener { doc ->
                    val docId = doc.id
                    openPayFastCheckout(
                        reference = reference,
                        amount = amount,
                        buyerName = donorName,
                        buyerEmail = donorEmail,
                        donationDocId = docId     // 2) pass docId to PayFast via custom_str1
                    )
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Failed to start donation: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun openPayFastCheckout(
        reference: String,
        amount: Double,
        buyerName: String,
        buyerEmail: String,
        donationDocId: String
    ) {
        val base = "https://sandbox.payfast.co.za/eng/process"

        // IMPORTANT: use custom_str1 for the Firestore doc id
        val params = linkedMapOf(
            "merchant_id" to merchantId,
            "merchant_key" to merchantKey,
            "return_url" to returnUrl,
            "cancel_url" to cancelUrl,
            "m_payment_id" to reference,
            "amount" to String.format("%.2f", amount),
            "item_name" to "Highway Hospice Donation",
            "email_address" to buyerEmail,
            "name_first" to buyerName,
            "custom_str1" to donationDocId  // ← THIS is how the app knows which doc to update
        )

        val query = params.entries.joinToString("&") {
            "${it.key}=${URLEncoder.encode(it.value, "UTF-8")}"
        }
        val url = "$base?$query"
        android.util.Log.d("PayFast", "Opening URL: $url")

        try {
            androidx.browser.customtabs.CustomTabsIntent.Builder().build()
                .launchUrl(requireContext(), android.net.Uri.parse(url))
        } catch (_: Throwable) {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
    }

    // --- UI helpers ---
    private fun setFrequency(oneTime: Boolean) {
        selectedFrequency = if (oneTime) "One time" else "Monthly"
        tintFreq(binding.btnOneTime, oneTime)
        tintFreq(binding.btnMonthly, !oneTime)
    }
    private fun tintFreq(btn: androidx.appcompat.widget.AppCompatButton, selected: Boolean) {
        btn.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(if (selected) "#EF5B25" else "#EEEEEE"))
        btn.setTextColor(if (selected) android.graphics.Color.WHITE else android.graphics.Color.BLACK)
    }
    private fun choosePreset(v: Double) {
        selectedPresetAmount = v
        binding.editTextCustomAmount.text?.clear()
        stylePreset(v)
    }
    private fun stylePreset(v: Double?) {
        setPreset(binding.btnR200, v == 200.0)
        setPreset(binding.btnR400, v == 400.0)
        setPreset(binding.btnR800, v == 800.0)
    }
    private fun setPreset(btn: androidx.appcompat.widget.AppCompatButton, on: Boolean) {
        btn.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor(if (on) "#EF5B25" else "#DDDDDD"))
        btn.setTextColor(if (on) android.graphics.Color.WHITE else android.graphics.Color.BLACK)
    }
    private fun readAmountOrShowError(): Double? {
        val custom = binding.editTextCustomAmount.text?.toString()?.trim().orEmpty()
        val amount = if (custom.isNotBlank()) custom.toDoubleOrNull() else selectedPresetAmount
        return if (amount == null || amount <= 0.0) {
            Toast.makeText(requireContext(), "Please choose or enter a valid amount.", Toast.LENGTH_SHORT).show()
            null
        } else amount
    }

    override fun onDestroyView() { _binding = null; super.onDestroyView() }
}
