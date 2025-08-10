package com.example.highwayhospicefunctionality

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.highwayhospicefunctionality.databinding.ActivityMainMenuBinding
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlin.jvm.java

class MainMenu : AppCompatActivity() {

    private lateinit var binding: ActivityMainMenuBinding
    private val db by lazy { FirebaseFirestore.getInstance() }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainMenuBinding.inflate(layoutInflater)
        val view = binding.root
        enableEdgeToEdge()
        setContentView(binding.root)


        // Load MainMenuFragment once
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, MainMenuFragment()) // ✅ load fragment
                .commit()
        }



        Firebase.firestore.collection("debug_donations_test")
            .add(mapOf("when" to Timestamp.now(), "from" to "app-start"))
            .addOnSuccessListener { d -> android.util.Log.d("FB", "Debug write ok id=${d.id}") }
            .addOnFailureListener { e -> android.util.Log.e("FB", "Debug write failed", e) }


//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }


//        binding.btnDonate.setOnClickListener {
//            supportFragmentManager
//                .beginTransaction()
//                .replace(R.id.fragmentContainer, Donation())
//                .addToBackStack(null)   // so back button returns to previous screen
//                .commit()
//        }


        intent?.data?.let { handlePayFastDeepLink(it) }


    }


    // NOTE: non-null Intent parameter is required here
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Update the Activity's intent so subsequent intent?.data checks reflect the latest one
        setIntent(intent)
        intent.data?.let { handlePayFastDeepLink(it) }
    }

    // MainMenu.kt (only the handler shown; keep your other code)
    private fun handlePayFastDeepLink(uri: Uri) {
        val host = uri.host ?: return  // "payfast-return" or "payfast-cancel"
        val params = uri.queryParameterNames.associateWith { uri.getQueryParameter(it) ?: "" }

        // Read the Firestore doc id back from PayFast
        val docId = params["custom_str1"].orEmpty()
        if (docId.isBlank()) {
            android.util.Log.e("PayFast", "Missing custom_str1 (doc id) in return URL: $uri")
            return
        }

        val updates = mutableMapOf<String, Any>(
            "merchantPaymentId" to (params["m_payment_id"] ?: ""),
            "pfPaymentId" to (params["pf_payment_id"] ?: ""),
            "paymentStatus" to (params["payment_status"]
                ?: if (host == "payfast-cancel") "CANCELED" else "UNKNOWN"),
            "transactionDate" to com.google.firebase.Timestamp.now()
        )

        // In sandbox, treat return with no status as COMPLETE
        if (host == "payfast-return" && (updates["paymentStatus"] as String).isBlank()) {
            updates["paymentStatus"] = "COMPLETE"
        }

        FirebaseFirestore.getInstance().collection("donations").document(docId)
            .update(updates)
            .addOnSuccessListener {
                val status = updates["paymentStatus"] as? String ?: "UNKNOWN"
                val intent = Intent(this, DonationComplete::class.java).apply {
                    putExtra("paymentStatus", status)
                    putExtra("reference", params["m_payment_id"] ?: "")
                    putExtra("pfPaymentId", params["pf_payment_id"] ?: "")
                }
                startActivity(intent)
            }
            .addOnFailureListener {
                startActivity(Intent(this, DonationComplete::class.java).apply {
                    putExtra("paymentStatus", "UPDATE_FAILED")
                })
            }
    }


}


// adb shell am start -a android.intent.action.VIEW \
//  -d "highwayhospice://payfast-return?m_payment_id=HH-TEST&pf_payment_id=PF123&payment_status=COMPLETE&custom_str1=e3X3cjnQVIss6LdooJ8O"


//& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" shell am start -a android.intent.action.VIEW -d "highwayhospice://payfast-return?m_payment_id=HH-TEST&pf_payment_id=PF123&payment_status=COMPLETE&custom_str1=e3X3cjnQVIss6LdooJ8O"
