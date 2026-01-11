package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddProductActivity extends AppCompatActivity {

    private EditText name, price, desc, imageUrl;
    private EditText etWattage, etEfficiency, etCapacity, etVoltage;
    private LinearLayout layoutPanelSpecs, layoutBatterySpecs;
    private Spinner categorySpinner;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        db = FirebaseFirestore.getInstance();

        // 1. Initialize General Fields
        name = findViewById(R.id.etProductName);
        price = findViewById(R.id.etProductPrice);
        desc = findViewById(R.id.etProductDesc);
        imageUrl = findViewById(R.id.etProductImageUrl);
        categorySpinner = findViewById(R.id.spinnerCategory);

        // 2. Initialize Specific Spec Fields
        layoutPanelSpecs = findViewById(R.id.layoutPanelSpecs);
        layoutBatterySpecs = findViewById(R.id.layoutBatterySpecs);
        etWattage = findViewById(R.id.etWattage);
        etEfficiency = findViewById(R.id.etEfficiency);
        etCapacity = findViewById(R.id.etCapacity);
        etVoltage = findViewById(R.id.etVoltage);

        // Fix Clipboard focus issues
        imageUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                imageUrl.setSelection(imageUrl.getText().length());
            }
        });

        // 3. Setup Spinner
        String[] categories = {"Panels", "Inverters", "Batteries", "Accessories"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        categorySpinner.setAdapter(adapter);

        // 4. Dynamic UI Logic (Show/Hide spec fields based on category)
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = categories[position];
                layoutPanelSpecs.setVisibility(View.GONE);
                layoutBatterySpecs.setVisibility(View.GONE);

                if (selected.equals("Panels")) layoutPanelSpecs.setVisibility(View.VISIBLE);
                else if (selected.equals("Batteries")) layoutBatterySpecs.setVisibility(View.VISIBLE);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.btnUploadProduct).setOnClickListener(v -> uploadToFirestore());
    }

    private void uploadToFirestore() {
        String pName = name.getText().toString().trim();
        String pUrl = imageUrl.getText().toString().trim();
        String pCategory = categorySpinner.getSelectedItem().toString();

        // Get Vendor Email from Session
        String vendorEmail = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        if (pName.isEmpty() || pUrl.isEmpty()) {
            Toast.makeText(this, "Name and Image URL are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // 5. Build the Product Map
        Map<String, Object> product = new HashMap<>();
        product.put("name", pName);
        product.put("category", pCategory);
        product.put("price", "PKR " + price.getText().toString());
        product.put("description", desc.getText().toString());
        product.put("imageUrl", pUrl);
        product.put("vendorEmail", vendorEmail); // Linked to VendorActivity
        product.put("status", "available");

        // 6. Handle Dynamic Technical Specs
        Map<String, String> technicalSpecs = new HashMap<>();
        if (pCategory.equals("Panels")) {
            technicalSpecs.put("Wattage", etWattage.getText().toString());
            technicalSpecs.put("Efficiency", etEfficiency.getText().toString());
        } else if (pCategory.equals("Batteries")) {
            technicalSpecs.put("Capacity", etCapacity.getText().toString());
            technicalSpecs.put("Voltage", etVoltage.getText().toString());
        }
        product.put("specsMap", technicalSpecs);

        // 7. Save to Firestore
        db.collection("products").add(product)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Product Posted!", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to Vendor Panel
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}