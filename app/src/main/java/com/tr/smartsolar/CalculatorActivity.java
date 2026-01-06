package com.tr.smartsolar;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.NumberFormat;
import java.util.Locale;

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
        etTV = findViewById(R.id.etTV); // This was the missing line!

        tvTotalLoad = findViewById(R.id.tvTotalLoad);
        tvInverter = findViewById(R.id.tvInverter);
        tvBattery = findViewById(R.id.tvBattery);
        tvCost = findViewById(R.id.tvCost);
        resultCard = findViewById(R.id.resultCard);

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculateSolar());
    }

    private void calculateSolar() {
        int qtyFan = getQty(etFans);
        int qtyLight = getQty(etLights);
        int qtyFridge = getQty(etFridge);
        int qtyAC = getQty(etAC);
        int qtyTV = getQty(etTV);

        int totalWatts = (qtyFan * W_FAN) + (qtyLight * W_LIGHT) + (qtyFridge * W_FRIDGE) + (qtyAC * W_AC) + (qtyTV * W_TV);

        if (totalWatts == 0) {
            Toast.makeText(this, "Please enter at least one item.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Logic: Inverter Sizing (Load + 25% Safety Margin)
        double requiredCapacity = totalWatts * 1.25;
        double inverterKW = Math.ceil(requiredCapacity / 1000.0);
        if (inverterKW < 1) inverterKW = 1;

        // Logic: Battery Sizing (Watts * 2 Hours / 12V)
        int batteryAh = (int) ((totalWatts * 2) / 12);

        // Logic: Cost Estimation
        long estimatedCost = calculateCost(inverterKW);

        // Display Results with cleaned-up strings
        tvTotalLoad.setText("Total Load: " + totalWatts + " Watts");
        tvInverter.setText("Required System: " + (int)inverterKW + " kW");
        tvBattery.setText("Battery Bank: ~" + batteryAh + " Ah");

        // Formatted Currency for PKR
        tvCost.setText("PKR " + NumberFormat.getNumberInstance(Locale.US).format(estimatedCost));

        // PREMIUM TOUCH: Smooth Fade-In Animation
        if (resultCard.getVisibility() == View.GONE) {
            resultCard.setAlpha(0f);
            resultCard.setVisibility(View.VISIBLE);
            resultCard.animate()
                    .alpha(1f)
                    .setDuration(600)
                    .setListener(null);
        }
    }

    private long calculateCost(double kw) {
        if (kw <= 1) return 180000;
        if (kw <= 3) return 450000;
        if (kw <= 5) return 850000;
        if (kw <= 10) return 1600000;
        return (long) (kw * 150000);
    }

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