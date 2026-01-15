package com.tr.smartsolar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import com.google.firebase.firestore.FirebaseFirestore;

public class ServicesActivity extends BaseActivity {

    private Spinner spinnerServiceType, spinnerLocation;
    private EditText etDate, etAddress, etSystemSize;
    private TextView tvPriceDisplay, tvTierDisplay;
    private Button btnAddToCart;
    private FirebaseFirestore db;
    private double calculatedPrice = 0;
    private String currentTier = "Unknown";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        db = FirebaseFirestore.getInstance();
        initViews();

        etSystemSize.addTextChangedListener(new TextWatcher() {
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { calculatePrice(); }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        btnAddToCart.setOnClickListener(v -> validateAndAdd());
    }

    private void calculatePrice() {
        String input = etSystemSize.getText().toString();
        if (input.isEmpty()) return;

        double kw = Double.parseDouble(input);
        if (kw <= 10) { currentTier = "Small Residential"; calculatedPrice = 2500; }
        else if (kw <= 50) { currentTier = "Commercial"; calculatedPrice = 12000; }
        else { currentTier = "Industrial"; calculatedPrice = 35000; }

        tvPriceDisplay.setText("Price: PKR " + calculatedPrice);
        tvTierDisplay.setText("Tier: " + currentTier);
    }

    private void validateAndAdd() {
        String date = etDate.getText().toString();
        if (date.isEmpty() || calculatedPrice == 0) {
            Toast.makeText(this, "Fill all details", Toast.LENGTH_SHORT).show();
            return;
        }
        addServiceToCart(spinnerServiceType.getSelectedItem().toString(), calculatedPrice);
    }

    private void addServiceToCart(String type, double price) {
        showLoading();
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        Map<String, Object> serviceItem = new HashMap<>();
        serviceItem.put("userEmail", email);
        serviceItem.put("productName", type + " (" + currentTier + ")");
        serviceItem.put("price", price);
        serviceItem.put("category", "Service");
        serviceItem.put("date", etDate.getText().toString());
        serviceItem.put("timestamp", System.currentTimeMillis());

        db.collection("cart").add(serviceItem).addOnSuccessListener(ref -> {
            hideLoading();
            Toast.makeText(this, "Service added to Cart!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void initViews() {
        spinnerServiceType = findViewById(R.id.spinnerServiceType);
        etSystemSize = findViewById(R.id.etSystemSize);
        etDate = findViewById(R.id.etDate);
        tvPriceDisplay = findViewById(R.id.tvPriceDisplay);
        tvTierDisplay = findViewById(R.id.tvTierDisplay);
        btnAddToCart = findViewById(R.id.btnSubmitRequest);

        String[] services = {"Inverter Repair", "Panel Cleaning", "Site Survey"};
        spinnerServiceType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, services));
    }
}