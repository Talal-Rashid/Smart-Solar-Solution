package com.tr.smartsolar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;

public class ServicesActivity extends AppCompatActivity {

    private Spinner spinnerServiceType;
    private EditText etDate, etAddress, etNotes;
    private Button btnSubmit;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Force Light Mode for consistent Glassmorphism look
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_services);

        db = FirebaseFirestore.getInstance();

        // Bind Views
        spinnerServiceType = findViewById(R.id.spinnerServiceType);
        etDate = findViewById(R.id.etDate);
        etAddress = findViewById(R.id.etAddress);
        etNotes = findViewById(R.id.etNotes);
        btnSubmit = findViewById(R.id.btnSubmitRequest);
        View serviceCard = findViewById(R.id.serviceCard);

        // --- HEART ANIMATION ---
        // Staggered entrance for the main form
        playEntranceAnimation(serviceCard, 100);

        // --- 1. SETUP SPINNER ---
        String[] services = {"New Solar Installation", "Inverter Repair", "Panel Cleaning", "Battery Replacement", "Site Survey"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, services);
        spinnerServiceType.setAdapter(adapter);

        // --- 2. SETUP CALENDAR POPUP ---
        etDate.setFocusable(false);
        etDate.setClickable(true);
        etDate.setOnClickListener(v -> showDatePicker());

        // --- 3. SUBMIT BUTTON ---
        btnSubmit.setOnClickListener(v -> submitRequest());
    }

    private void playEntranceAnimation(View view, int delay) {
        view.setAlpha(0f);
        view.setTranslationY(100f);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(700)
                .setStartDelay(delay)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                    etDate.setText(selectedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void submitRequest() {
        String serviceType = spinnerServiceType.getSelectedItem().toString();
        String date = etDate.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (date.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Please fill date and address", Toast.LENGTH_SHORT).show();
            return;
        }

        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = prefs.getString("email", null);

        if (userEmail == null) {
            Toast.makeText(this, "Error: User session not found. Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }

        // --- DATA BINDING ---
        // Ensure your ServiceRequest class constructor is: (Type, Date, Status, Address, Email, Notes)
        ServiceRequest request = new ServiceRequest(serviceType, date, "Pending", address, userEmail, notes);

        db.collection("service_requests")
                .add(request)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Service Requested Successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}