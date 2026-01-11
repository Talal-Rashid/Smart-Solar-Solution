package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;

public class LoginActivity extends AppCompatActivity {
    private EditText email, pin;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Forces the app to ignore system dark mode for consistent UI
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_login);

        // Initialize views
        email = findViewById(R.id.email);
        pin = findViewById(R.id.pin);
        db = FirebaseFirestore.getInstance();

        // --- ENTRANCE ANIMATION START ---
        View loginContainer = findViewById(R.id.loginContainer);
        if (loginContainer != null) {
            loginContainer.setAlpha(0f);
            loginContainer.setTranslationY(70f);
            loginContainer.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(800)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
        // --- ENTRANCE ANIMATION END ---

        // Set click listeners
        findViewById(R.id.loginBtn).setOnClickListener(view -> attemptLogin());
        findViewById(R.id.registerBtn).setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String mail = email.getText().toString().trim();
        String pinCode = pin.getText().toString().trim();

        if (mail.isEmpty() || pinCode.isEmpty()) {
            Toast.makeText(this, "Enter email and PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        // Admin login override
        if (mail.equals("admin@gmail.com") && pinCode.equals("1234")) {
            startActivity(new Intent(this, AdminActivity.class).putExtra("email", mail));
            finish();
            return;
        }

        authenticateUser(mail, pinCode);
    }

    private void authenticateUser(String mail, String pinCode) {
        db.collection("pending_users")
                .whereEqualTo("email", mail)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);
                    String storedPin = doc.getString("pinCode");
                    String status = doc.getString("status");

                    if (!pinCode.equals(storedPin)) {
                        Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if ("approved".equals(status)) {
                        // 1. SAVE USER EMAIL TO SESSION
                        getSharedPreferences("UserSession", MODE_PRIVATE)
                                .edit()
                                .putString("email", mail)
                                .apply();

                        // 2. GET USER TYPE AND ROUTE
                        String role = doc.getString("type");

                        // FIXED: Using "Vendor" to match your RadioButton text
                        if ("Vendor".equalsIgnoreCase(role)) {
                            startActivity(new Intent(LoginActivity.this, VendorActivity.class));
                        } else {
                            startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        }
                        finish();

                    } else {
                        Toast.makeText(this, "Pending approval", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Login error", Toast.LENGTH_SHORT).show());
    }
}