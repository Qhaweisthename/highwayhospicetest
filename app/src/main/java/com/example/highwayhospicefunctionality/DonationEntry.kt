package com.example.highwayhospicefunctionality


import com.google.firebase.Timestamp

data class DonationEntry(
    val donorName: String = "",
    val donorEmail: String = "",
    val donationType: String = "One time",
    val amount: Double = 0.0,
    val reference: String = "",
    val donationConfirmed: Boolean = false,
    val dateSubmitted: Timestamp? = null
)