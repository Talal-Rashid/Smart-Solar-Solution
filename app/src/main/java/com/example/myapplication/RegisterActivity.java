package com.example.myapplication;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private RadioGroup userType; // Added missing declaration

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        db = FirebaseFirestore.getInstance();

        // Initialize RadioGroup
        userType = findViewById(R.id.userType);

        findViewById(R.id.registerButton).setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        // 1. Collect form data
        String mail = ((EditText)findViewById(R.id.email)).getText().toString().trim();
        String firstName = ((EditText)findViewById(R.id.firstName)).getText().toString().trim();
        String lastName = ((EditText)findViewById(R.id.lastName)).getText().toString().trim();
        String mobile = ((EditText)findViewById(R.id.mobile)).getText().toString().trim();
        String pinInput = ((EditText)findViewById(R.id.pin)).getText().toString().trim();
        String address = ((EditText)findViewById(R.id.address)).getText().toString().trim();
        String city = ((EditText)findViewById(R.id.city)).getText().toString().trim();

        if (mail.isEmpty() || pinInput.isEmpty() || firstName.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check user type
        int selectedId = userType.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Select user type", Toast.LENGTH_SHORT).show();
            return;
        }
        String type = ((RadioButton)findViewById(selectedId)).getText().toString();

        // 2. Create a Map to ensure EXACT field names
        // This fixes the "pin" vs "pinCode" and the missing "status" issues
        java.util.Map<String, Object> userMap = new java.util.HashMap<>();
        userMap.put("firstName", firstName);
        userMap.put("lastName", lastName);
        userMap.put("email", mail);
        userMap.put("phone", mobile);
        userMap.put("address", address);
        userMap.put("city", city);
        userMap.put("type", type);

        // ⚠️ CRITICAL FIXES HERE:
        userMap.put("pinCode", pinInput);   // Saved as "pinCode" to match LoginActivity
        userMap.put("status", "pending");   // Saved as "pending" so Admin Panel sees it

        // 3. Save to Firestore
        db.collection("pending_users").document(mail)
                .set(userMap)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registration submitted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}