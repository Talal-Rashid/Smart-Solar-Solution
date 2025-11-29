package com.example.myapplication;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile); // This line will stop being red now

        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);
        TextView tvPhone = findViewById(R.id.tvProfilePhone);
        TextView tvAddress = findViewById(R.id.tvProfileAddress);

        // Retrieve the email we saved during Login
        String email = getSharedPreferences("UserSession", MODE_PRIVATE)
                .getString("email", "");

        if (email.isEmpty()) {
            // Safety check: If no email found, go back to login
            android.widget.Toast.makeText(this, "Session Expired", android.widget.Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        FirebaseFirestore.getInstance().collection("pending_users")
                .whereEqualTo("email", email)
                .get()
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        com.google.firebase.firestore.DocumentSnapshot doc = snap.getDocuments().get(0);
                        tvName.setText(doc.getString("firstName") + " " + doc.getString("lastName"));
                        tvEmail.setText(doc.getString("email"));
                        tvPhone.setText(doc.getString("phone"));
                        tvAddress.setText(doc.getString("address") + ", " + doc.getString("city"));
                    }
                });
    }
}