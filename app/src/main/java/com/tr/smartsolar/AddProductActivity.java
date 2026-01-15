package com.tr.smartsolar;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class AddProductActivity extends AppCompatActivity {

    private EditText name, price, desc, imageUrl, brand;
    private LinearLayout specsContainer;
    private Spinner categorySpinner;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        db = FirebaseFirestore.getInstance();
        name = findViewById(R.id.etProductName);
        brand = findViewById(R.id.etProductBrand);
        price = findViewById(R.id.etProductPrice);
        desc = findViewById(R.id.etProductDesc);
        imageUrl = findViewById(R.id.etProductImageUrl);
        categorySpinner = findViewById(R.id.spinnerCategory);
        specsContainer = findViewById(R.id.specsContainer);

        String[] categories = {"Panels", "Inverters", "Batteries", "Stands", "Accessories", "Bundles"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateSpecFields(categories[position]);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        findViewById(R.id.btnUploadProduct).setOnClickListener(v -> uploadToFirestore());
    }

    private void updateSpecFields(String category) {
        specsContainer.removeAllViews();
        if (category.equals("Panels")) {
            addInputField("Wattage (W)", "etWattage");
            addInputField("Efficiency (%)", "etEfficiency");
        } else if (category.equals("Inverters")) {
            addInputField("Capacity (kW)", "etCapacity");
            addInputField("Type (On-Grid/Off-Grid/Hybrid)", "etInverterType");
        } else if (category.equals("Bundles")) {
            addInputField("Items Included (List)", "etInclusions");
            addInputField("Warranty Period", "etWarranty");
        } else {
            addInputField("Technical Details", "etGeneral");
        }
    }

    private void addInputField(String hint, String tag) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setTag(tag);
        et.setHintTextColor(Color.GRAY);
        et.setTextColor(Color.WHITE);
        et.setPadding(20, 30, 20, 30);
        specsContainer.addView(et);
    }

    private void uploadToFirestore() {
        String pName = name.getText().toString().trim();
        String pPrice = price.getText().toString().trim();
        String pBrand = brand.getText().toString().trim();
        String pCategory = categorySpinner.getSelectedItem().toString();

        if (pName.isEmpty() || pPrice.isEmpty()) return;

        Map<String, Object> product = new HashMap<>();
        product.put("name", pName);
        product.put("brand", pBrand);
        product.put("price", Double.parseDouble(pPrice));
        product.put("category", pCategory);
        product.put("imageUrl", imageUrl.getText().toString().trim());
        product.put("vendorEmail", getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", ""));

        Map<String, String> specs = new HashMap<>();
        for (int i = 0; i < specsContainer.getChildCount(); i++) {
            EditText et = (EditText) specsContainer.getChildAt(i);
            specs.put(et.getHint().toString(), et.getText().toString());
        }
        product.put("specsMap", specs);

        db.collection("products").add(product).addOnSuccessListener(ref -> finish());
    }
}