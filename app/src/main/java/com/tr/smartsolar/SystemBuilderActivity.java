package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.*;
import java.util.*;

public class SystemBuilderActivity extends AppCompatActivity {
    private Spinner spSystemType, spInverters, spPanels, spBatteries, spStands;
    private EditText etEnergyReq;
    private TextView tvSummary, tvTotal;
    private LinearLayout layoutBatterySelection;
    private FirebaseFirestore db;

    private List<Product> inverterList = new ArrayList<>();
    private double inverterUnitPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_system_builder);

        db = FirebaseFirestore.getInstance();
        initViews();

        spSystemType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                String selectedType = p.getItemAtPosition(pos).toString();
                layoutBatterySelection.setVisibility(selectedType.equals("On-Grid") ? View.GONE : View.VISIBLE);
                fetchCompatibleInverters(selectedType);
            }
            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });

        findViewById(R.id.btnCalculate).setOnClickListener(v -> runEngineeringLogic());

        // NEW: Add to Cart Listener
        findViewById(R.id.btnAddToOptions).setOnClickListener(v -> addCustomSystemToCart());
    }

    private void fetchCompatibleInverters(String type) {
        db.collection("products")
                .whereEqualTo("category", "Inverters")
                .get()
                .addOnSuccessListener(snap -> {
                    List<String> names = new ArrayList<>();
                    inverterList.clear();
                    for (DocumentSnapshot doc : snap) {
                        Map<String, String> specs = (Map<String, String>) doc.get("specsMap");
                        String invType = specs != null ? specs.get("Type (On-Grid/Off-Grid/Hybrid)") : "";

                        if (type.equalsIgnoreCase(invType)) {
                            String name = doc.getString("name");
                            double price = doc.getDouble("price") != null ? doc.getDouble("price") : 0.0;
                            names.add(name + " (PKR " + (long)price + ")");
                            inverterList.add(new Product(name, "", price, ""));
                        }
                    }
                    if (names.isEmpty()) names.add("No compatible inverters found");
                    spInverters.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
                });
    }

    private void runEngineeringLogic() {
        String input = etEnergyReq.getText().toString();
        if (input.isEmpty()) return;

        double dailyUnits = Double.parseDouble(input);
        double reqKw = dailyUnits / 4.0;
        int panelsNeeded = (int) Math.ceil((reqKw * 1000) / 550);

        if (!inverterList.isEmpty()) {
            inverterUnitPrice = inverterList.get(spInverters.getSelectedItemPosition()).getPrice();
        }

        double total = inverterUnitPrice + (panelsNeeded * 35000);
        if (layoutBatterySelection.getVisibility() == View.VISIBLE) total += 250000;

        tvSummary.setText("Engineering Report:\n- " + panelsNeeded + " x 550W Panels required\n- System Capacity: " + String.format("%.1f", reqKw) + " kW");
        tvTotal.setText("Estimated Total: PKR " + String.format("%,.0f", total));
    }

    private void addCustomSystemToCart() {
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");
        String summary = tvSummary.getText().toString();
        String totalStr = tvTotal.getText().toString().replaceAll("[^0-9]", "");

        if (summary.isEmpty() || totalStr.isEmpty()) {
            Toast.makeText(this, "Please calculate the system first", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> cartItem = new HashMap<>();
        cartItem.put("userEmail", email);
        cartItem.put("productName", "Custom Solar System (" + spSystemType.getSelectedItem().toString() + ")");
        cartItem.put("description", summary);
        cartItem.put("price", Double.parseDouble(totalStr));
        cartItem.put("category", "CustomSystem");
        cartItem.put("timestamp", System.currentTimeMillis());

        db.collection("cart").add(cartItem).addOnSuccessListener(ref -> {
            Toast.makeText(this, "Custom System added to Cart!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void initViews() {
        etEnergyReq = findViewById(R.id.etEnergyReq);
        spSystemType = findViewById(R.id.spSystemType);
        spInverters = findViewById(R.id.spInverters);
        tvSummary = findViewById(R.id.tvBuilderSummary);
        tvTotal = findViewById(R.id.tvBuilderTotal);
        layoutBatterySelection = findViewById(R.id.layoutBatterySelection);

        String[] types = {"On-Grid", "Off-Grid", "Hybrid"};
        spSystemType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
    }
}