package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.slider.RangeSlider;
import com.google.android.material.slider.Slider;
import java.util.HashMap;
import java.util.List;

public class FilterActivity extends AppCompatActivity {
    private Spinner spinnerCategory;
    private LinearLayout specContainer;
    private HashMap<String, Object> selectedFilters = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        spinnerCategory = findViewById(R.id.spinnerFilterCategory);
        specContainer = findViewById(R.id.specContainer);

        String[] categories = {"Select Category", "Panels", "Inverters", "Batteries", "Stands"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                generateDynamicFilters(categories[pos]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });

        findViewById(R.id.btnApplyFinalFilter).setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.putExtra("category", spinnerCategory.getSelectedItem().toString());
            intent.putExtra("specs", selectedFilters);
            setResult(RESULT_OK, intent);
            finish();
        });
    }

    private void generateDynamicFilters(String category) {
        specContainer.removeAllViews();
        selectedFilters.clear();

        if (category.equals("Select Category")) return;

        // Added Brand Filter for all categories
        addBrandSpinner();

        if (category.equals("Panels")) {
            addRangeSlider("Wattage (W)", 300f, 700f);
            addSingleSlider("Min Efficiency (%)", 15f, 25f);
        } else if (category.equals("Inverters")) {
            addSingleSlider("Capacity (kW)", 1f, 50f);
        } else if (category.equals("Batteries")) {
            addSingleSlider("Voltage (V)", 12f, 48f);
            addSingleSlider("Capacity (Ah)", 50f, 300f);
        } else if (category.equals("Stands")) {
            addBrandSpinner(); // Specific brands for stands
        }
    }

    private void addBrandSpinner() {
        TextView label = new TextView(this);
        label.setText("Brand Selection");
        label.setTextColor(android.graphics.Color.WHITE);
        label.setPadding(0, 30, 0, 10);

        Spinner brandSpinner = new Spinner(this);
        String[] brands = {"All", "Longi", "Jinko", "Inverex", "Huawei", "Tesla", "Generic"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, brands);
        brandSpinner.setAdapter(adapter);

        brandSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                selectedFilters.put("brand", brands[pos]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });

        specContainer.addView(label);
        specContainer.addView(brandSpinner);
    }

    private void addRangeSlider(String labelText, float min, float max) {
        TextView label = new TextView(this);
        label.setText(labelText + " Range");
        label.setTextColor(android.graphics.Color.WHITE);
        label.setPadding(0, 30, 0, 10);

        RangeSlider rangeSlider = new RangeSlider(this);
        rangeSlider.setValueFrom(min);
        rangeSlider.setValueTo(max);
        rangeSlider.setValues(min, max);
        rangeSlider.setStepSize(10f);

        rangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            List<Float> values = slider.getValues();
            selectedFilters.put(labelText + "_min", values.get(0));
            selectedFilters.put(labelText + "_max", values.get(1));
        });

        specContainer.addView(label);
        specContainer.addView(rangeSlider);
    }

    private void addSingleSlider(String labelText, float min, float max) {
        TextView label = new TextView(this);
        label.setText(labelText);
        label.setTextColor(android.graphics.Color.WHITE);
        label.setPadding(0, 30, 0, 10);

        Slider slider = new Slider(this);
        slider.setValueFrom(min);
        slider.setValueTo(max);
        slider.setValue(min);

        slider.addOnChangeListener((s, value, fromUser) -> selectedFilters.put(labelText, value));

        specContainer.addView(label);
        specContainer.addView(slider);
    }
}