package com.tr.smartsolar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import com.google.firebase.auth.FirebaseAuth;

public class ServicesActivity extends AppCompatActivity {

    private Spinner spinnerServiceType;
    private EditText etDate, etAddress, etNotes;
    private Button btnSubmit;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        db = FirebaseFirestore.getInstance();

        // Init Views
        spinnerServiceType = findViewById(R.id.spinnerServiceType);
        etDate = findViewById(R.id.etDate);
        etAddress = findViewById(R.id.etAddress);
        etNotes = findViewById(R.id.etNotes);
        btnSubmit = findViewById(R.id.btnSubmitRequest);

        // --- 1. SETUP SPINNER ---
        String[] services = {"New Solar Installation", "Inverter Repair", "Panel Cleaning", "Battery Replacement", "Site Survey"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, services);
        spinnerServiceType.setAdapter(adapter);

        // --- 2. SETUP CALENDAR POPUP (New Feature) ---
        // Disable manual typing
        etDate.setFocusable(false);
        etDate.setClickable(true);

        // Show Calendar when clicked
        etDate.setOnClickListener(v -> showDatePicker());

        // --- 3. SUBMIT BUTTON ---
        btnSubmit.setOnClickListener(v -> submitRequest());
    }

    private void showDatePicker() {
        // Get Current Date as default
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        // Create the Popup
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    // Format: DD/MM/YYYY
                    // Note: Month is 0-indexed (Jan = 0), so we add +1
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

        // 1. Get the actual email from SharedPreferences (UserSession)
        android.content.SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userEmail = prefs.getString("email", null);

        if (userEmail == null) {
            Toast.makeText(this, "Error: User session not found. Please log in again.", Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Updated Constructor (Now with 6 parameters to include 'notes')
        ServiceRequest request = new ServiceRequest(serviceType, date, "Pending", address, userEmail, notes);

        // 3. Save to Firestore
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
} // This curly brace closes the CLASS. Nothing should be below this.