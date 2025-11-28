package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.NumberFormat;

public class CalculatorActivity extends AppCompatActivity {

    private EditText etFans, etLights, etFridge, etAC, etTV;
    private TextView tvTotalLoad, tvInverter, tvBattery, tvCost;
    private CardView resultCard;

    // Standard Power Ratings (in Watts)
    private final int W_FAN = 80;
    private final int W_LIGHT = 20;
    private final int W_FRIDGE = 350;
    private final int W_AC = 1800; // 1.5 Ton
    private final int W_TV = 150;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        // Bind Views
        etFans = findViewById(R.id.etFans);
        etLights = findViewById(R.id.etLights);
        etFridge = findViewById(R.id.etFridge);
        etAC = findViewById(R.id.etAC);
        etTV = findViewById(R.id.etTV);

        tvTotalLoad = findViewById(R.id.tvTotalLoad);
        tvInverter = findViewById(R.id.tvInverter);
        tvBattery = findViewById(R.id.tvBattery);
        tvCost = findViewById(R.id.tvCost);
        resultCard = findViewById(R.id.resultCard);

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculateSolar());
    }

    private void calculateSolar() {
        // 1. Get User Input (helper method handles empty strings)
        int qtyFan = getQty(etFans);
        int qtyLight = getQty(etLights);
        int qtyFridge = getQty(etFridge);
        int qtyAC = getQty(etAC);
        int qtyTV = getQty(etTV);

        // 2. Calculate Total Load (Watts)
        int totalWatts = (qtyFan * W_FAN) + (qtyLight * W_LIGHT) + (qtyFridge * W_FRIDGE) + (qtyAC * W_AC) + (qtyTV * W_TV);

        if (totalWatts == 0) {
            Toast.makeText(this, "Please enter at least one item.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Logic: Inverter Sizing (Load + 25% Safety Margin)
        // Example: 1000W load -> 1250W needed -> Round up to next kW size
        double requiredCapacity = totalWatts * 1.25;
        double inverterKW = Math.ceil(requiredCapacity / 1000.0);

        // Ensure minimum 1kW
        if (inverterKW < 1) inverterKW = 1;

        // 4. Logic: Battery Sizing (Assuming 2 Hour Backup on Batteries)
        // Formula: (Watts * Hours) / 12V System = Ah
        // Realistically, ACs run on Hybrid inverters, but this is a general estimate
        int batteryAh = (int) ((totalWatts * 2) / 12);

        // 5. Logic: Cost Estimation (PKR Market Rates - Nov 2025 Estimates)
        long estimatedCost = calculateCost(inverterKW);

        // 6. Display Results
        tvTotalLoad.setText("Total Load: " + totalWatts + " Watts");
        tvInverter.setText("Required System: " + inverterKW + " kW");
        tvBattery.setText("Battery Bank: ~" + batteryAh + " Ah (for 2hr backup)");
        tvCost.setText("Est. Cost: PKR " + NumberFormat.getIntegerInstance().format(estimatedCost));

        // Show the hidden card
        resultCard.setVisibility(View.VISIBLE);
    }

    // Helper: Rough Cost Logic
    private long calculateCost(double kw) {
        if (kw <= 1) return 180000;      // 1kW System
        if (kw <= 3) return 450000;      // 3kW System
        if (kw <= 5) return 850000;      // 5kW System
        if (kw <= 10) return 1600000;    // 10kW System
        return (long) (kw * 150000);     // General multiplier for larger systems
    }

    // Helper: Parse Integer safely
    private int getQty(EditText et) {
        String val = et.getText().toString();
        if (val.isEmpty()) return 0;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}