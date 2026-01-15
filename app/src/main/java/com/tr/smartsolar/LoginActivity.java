package com.tr.smartsolar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;

public class LoginActivity extends AppCompatActivity {
    private EditText email, pin;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        pin = findViewById(R.id.pin);
        db = FirebaseFirestore.getInstance();

        findViewById(R.id.loginBtn).setOnClickListener(view -> attemptLogin());
        findViewById(R.id.registerBtn).setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));

        // Social listeners
        View.OnClickListener socialRedirectListener = v -> {
            String url = v.getId() == R.id.btnGoogle ?
                    "https://accounts.google.com/ServiceLogin" : "https://www.facebook.com/login/";
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        };
        findViewById(R.id.btnGoogle).setOnClickListener(socialRedirectListener);
        findViewById(R.id.btnFacebook).setOnClickListener(socialRedirectListener);
    }

    private void attemptLogin() {
        String mail = email.getText().toString().trim();
        String pinCode = pin.getText().toString().trim();

        if (mail.equals("admin@gmail.com") && pinCode.equals("1234")) {
            startActivity(new Intent(this, AdminActivity.class));
            finish();
            return;
        }
        authenticateUser(mail, pinCode);
    }

    private void authenticateUser(String mail, String pinCode) {
        db.collection("pending_users").document(mail).get().addOnSuccessListener(doc -> {
            if (!doc.exists()) {
                Toast.makeText(this, "Account not found", Toast.LENGTH_SHORT).show();
                return;
            }

            String status = doc.getString("status");
            String role = doc.getString("type");

            if (!pinCode.equals(doc.getString("pinCode"))) {
                Toast.makeText(this, "Invalid PIN", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("approved".equalsIgnoreCase(status)) {
                getSharedPreferences("UserSession", MODE_PRIVATE).edit().putString("email", mail).apply();

                // ROLE-BASED DASHBOARD ROUTING
                Intent intent;
                if ("Vendor".equalsIgnoreCase(role)) {
                    intent = new Intent(this, VendorActivity.class);
                } else if ("Technician".equalsIgnoreCase(role)) {
                    intent = new Intent(this, TechnicianActivity.class);
                } else {
                    intent = new Intent(this, HomeActivity.class);
                }
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Approval Pending by Admin", Toast.LENGTH_LONG).show();
            }
        });
    }
}