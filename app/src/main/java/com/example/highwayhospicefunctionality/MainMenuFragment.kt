package com.example.highwayhospicefunctionality

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore




class MainMenuFragment : Fragment(R.layout.fragment_main_menu) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)




        val donateBtn: Button = view.findViewById(R.id.btnDonate)
        donateBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, DonationFragment()) // or DonationFragment() if you renamed it
                .addToBackStack(null)
                .commit()
        }
    }
}
