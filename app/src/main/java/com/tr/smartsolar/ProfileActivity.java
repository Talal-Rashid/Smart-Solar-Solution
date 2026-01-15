package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {
    // These names must be consistent throughout the class
    private EditText etName, etPhone, etAddress;
    private TextView tvEmail;
    private Button btnUpdate, btnLogout;
    private FloatingActionButton fabEdit;
    private FirebaseFirestore db;
    private String userEmail;
    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_profile);

        db = FirebaseFirestore.getInstance();

        // 1. Bind Views - Matching the IDs in your XML
        etName = findViewById(R.id.etProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        etPhone = findViewById(R.id.etProfilePhone);
        etAddress = findViewById(R.id.etProfileAddress);
        btnUpdate = findViewById(R.id.btnUpdateProfile);
        btnLogout = findViewById(R.id.btnProfileLogout);
        fabEdit = findViewById(R.id.fabEdit);
        View profileCard = findViewById(R.id.profileCard);

        // 2. Entrance Animation
        profileCard.setAlpha(0f);
        profileCard.setTranslationY(60f);
        profileCard.animate().alpha(1f).translationY(0f).setDuration(700).setInterpolator(new DecelerateInterpolator()).start();

        // 3. Retrieve Session
        userEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        if (userEmail.isEmpty()) {
            Toast.makeText(this, "Session Expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadProfileData();

        // 4. Edit Toggle
        fabEdit.setOnClickListener(v -> toggleEditMode());

        // 5. Update Database
        btnUpdate.setOnClickListener(v -> performUpdate());

        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply();
            finish();
        });
    }

    private void loadProfileData() {
        db.collection("pending_users")
                .whereEqualTo("email", userEmail)
                .get()
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        com.google.firebase.firestore.DocumentSnapshot doc = snap.getDocuments().get(0);
                        etName.setText(doc.getString("firstName") + " " + doc.getString("lastName"));
                        tvEmail.setText(doc.getString("email"));
                        etPhone.setText(doc.getString("phone"));
                        etAddress.setText(doc.getString("address"));
                    }
                });
    }

    private void toggleEditMode() {
        isEditing = !isEditing;
        etName.setEnabled(isEditing);
        etPhone.setEnabled(isEditing);
        etAddress.setEnabled(isEditing);

        btnUpdate.setVisibility(isEditing ? View.VISIBLE : View.GONE);

        if(isEditing) {
            etName.requestFocus();
            fabEdit.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            Toast.makeText(this, "Editing Enabled", Toast.LENGTH_SHORT).show();
        } else {
            fabEdit.setImageResource(android.R.drawable.ic_menu_edit);
            loadProfileData(); // Reset to original if cancelled
        }
    }

    private void performUpdate() {
        // FIXED: Using variables etName, etPhone, and etAddress as declared above
        String fullName = etName.getText().toString().trim();
        String newPhone = etPhone.getText().toString().trim();
        String newAddress = etAddress.getText().toString().trim();

        if (fullName.isEmpty() || newPhone.isEmpty() || newAddress.isEmpty()) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] nameParts = fullName.split(" ", 2);
        String fName = nameParts[0];
        String lName = (nameParts.length > 1) ? nameParts[1] : "";

        // Using userEmail as the document ID (matches your registration logic)
        db.collection("pending_users").document(userEmail)
                .update(
                        "firstName", fName,
                        "lastName", lName,
                        "phone", newPhone,
                        "address", newAddress
                )
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Profile Updated in Firebase", Toast.LENGTH_SHORT).show();
                    isEditing = false;
                    toggleEditMode(); // Reload and lock fields
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Update Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}