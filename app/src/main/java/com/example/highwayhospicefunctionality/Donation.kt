package com.example.highwayhospicefunctionality

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment

class Donation : Fragment(R.layout.fragment_donation) {

    private var selectedFrequency: String = "One time" // default
    private var selectedPresetAmount: String? = null   // R200/R400/R800 or null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ---- Views ----
        val backButton: ImageView? = view.findViewById(R.id.backButton)

        val btnOneTime: Button? = view.findViewById(R.id.btnOneTime)
        val btnMonthly: Button? = view.findViewById(R.id.btnMonthly)

        val btnR200: Button? = view.findViewById(R.id.btnR200)
        val btnR400: Button? = view.findViewById(R.id.btnR400)
        val btnR800: Button? = view.findViewById(R.id.btnR800)

        val amountInput: EditText? = view.findViewById(R.id.editTextCustomAmount)

        // Support either id in your layout: btnDonateNow (fragment) or btnDonate (older)
        val donateBtn: Button? =
            view.findViewById(R.id.btnDonateNow) ?: view.findViewById(R.id.btnDonate)

        // ---- Back button ----
        backButton?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // ---- Frequency toggle ----
        fun styleSelected(b: Button?) {
            b ?: return
            b.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EF5B25"))
            b.setTextColor(Color.WHITE)
        }
        fun styleUnselected(b: Button?) {
            b ?: return
            b.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EEEEEE"))
            b.setTextColor(Color.BLACK)
        }

        btnOneTime?.setOnClickListener {
            selectedFrequency = "One time"
            styleSelected(btnOneTime); styleUnselected(btnMonthly)
        }
        btnMonthly?.setOnClickListener {
            selectedFrequency = "Monthly"
            styleSelected(btnMonthly); styleUnselected(btnOneTime)
        }
        // initial state
        styleSelected(btnOneTime); styleUnselected(btnMonthly)

        // ---- Amount preset buttons ----
        fun selectAmount(selectedBtn: Button?, others: List<Button?>, amount: String) {
            selectedPresetAmount = amount
            amountInput?.setText("") // clear custom if using preset

            styleSelected(selectedBtn)
            others.forEach { styleUnselected(it) }
        }

        btnR200?.setOnClickListener {
            selectAmount(btnR200, listOf(btnR400, btnR800), "200")
        }
        btnR400?.setOnClickListener {
            selectAmount(btnR400, listOf(btnR200, btnR800), "400")
        }
        btnR800?.setOnClickListener {
            selectAmount(btnR800, listOf(btnR200, btnR400), "800")
        }

        // If user focuses/edits custom amount, unselect presets
        amountInput?.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                selectedPresetAmount = null
                styleUnselected(btnR200); styleUnselected(btnR400); styleUnselected(btnR800)
            }
        }

        // ---- Donate click ----
        donateBtn?.setOnClickListener {
            val finalAmount = when {
                !amountInput?.text.isNullOrBlank() -> amountInput!!.text.toString().trim()
                !selectedPresetAmount.isNullOrBlank() -> selectedPresetAmount!!
                else -> ""
            }

            if (finalAmount.isBlank()) {
                Toast.makeText(requireContext(), "Please select or enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // TODO: Replace with your real donation flow
            Toast.makeText(
                requireContext(),
                "Donating R$finalAmount ($selectedFrequency)",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
