package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ensure Light Mode for the Glassmorphism effect
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_profile);

        // 1. Bind Views
        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);
        TextView tvPhone = findViewById(R.id.tvProfilePhone);
        TextView tvAddress = findViewById(R.id.tvProfileAddress);
        View profileCard = findViewById(R.id.profileCard);

        // 2. Heart of the Project: Entrance Animation
        // The card will fade in and slide up slightly for a high-end feel
        profileCard.setAlpha(0f);
        profileCard.setTranslationY(60f);
        profileCard.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(700)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // 3. Retrieve Session Data
        String email = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getString("email", "");

        if (email.isEmpty()) {
            Toast.makeText(this, "Session Expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 4. Fetch User Details from Firestore
        FirebaseFirestore.getInstance().collection("pending_users")
                .whereEqualTo("email", email)
                .get()
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        com.google.firebase.firestore.DocumentSnapshot doc = snap.getDocuments().get(0);

                        // Set text using our clean design hierarchy
                        String fullName = doc.getString("firstName") + " " + doc.getString("lastName");
                        tvName.setText(fullName);
                        tvEmail.setText(doc.getString("email"));
                        tvPhone.setText(doc.getString("phone"));

                        String fullAddress = doc.getString("address") + ", " + doc.getString("city");
                        tvAddress.setText(fullAddress);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show()
                );
    }
}