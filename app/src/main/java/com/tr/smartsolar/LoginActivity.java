package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;

public class LoginActivity extends AppCompatActivity {
    private EditText email, pin;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {



        super.onCreate(savedInstanceState);
        // Forces the app to stay in Light Mode even if the phone is in Dark Mode
        // Add this line to force the app to ignore system dark mode
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_login);

        // Initialize views
        email = findViewById(R.id.email);
        pin = findViewById(R.id.pin);
        db = FirebaseFirestore.getInstance();

        // Set click listeners
        findViewById(R.id.loginBtn).setOnClickListener(view -> attemptLogin());
        findViewById(R.id.registerBtn).setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String mail = email.getText().toString().trim();
        String pinCode = pin.getText().toString().trim();

        // Validate inputs
        if (mail.isEmpty() || pinCode.isEmpty()) {
            Toast.makeText(this, "Enter email and PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        // Handle admin login
        if (mail.equals("admin@gmail.com") && pinCode.equals("1234")) {
            startActivity(new Intent(this, AdminActivity.class)
                    .putExtra("email", mail));
            finish();
            return;
        }

        // Authenticate regular user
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

                    // Check PIN match
                    if (!pinCode.equals(storedPin)) {
                        Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Check approval status
                    // Check approval status
                    if ("approved".equals(status)) {
                        // 1. SAVE USER EMAIL TO MEMORY
                        getSharedPreferences("UserSession", MODE_PRIVATE)
                                .edit()
                                .putString("email", mail) // 'mail' is the variable holding the input email
                                .apply();

                        // 2. Go to Home
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Pending approval", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Login error", Toast.LENGTH_SHORT).show());
    }
}