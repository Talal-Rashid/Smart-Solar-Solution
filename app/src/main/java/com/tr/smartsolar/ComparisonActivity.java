package com.tr.smartsolar;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ComparisonActivity extends AppCompatActivity {

    private TableLayout tableLayout;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comparison);

        db = FirebaseFirestore.getInstance();
        tableLayout = findViewById(R.id.comparisonTable);

        String p1 = getIntent().getStringExtra("prod1_name");
        String p2 = getIntent().getStringExtra("prod2_name");

        ((TextView) findViewById(R.id.tvCompareName1)).setText(p1);
        ((TextView) findViewById(R.id.tvCompareName2)).setText(p2);

        fetchComparisonData(p1, p2);

        findViewById(R.id.btnBackToShop).setOnClickListener(v -> finish());
    }

    private void fetchComparisonData(String n1, String n2) {
        db.collection("products").whereEqualTo("name", n1).get().addOnSuccessListener(q1 -> {
            if (!q1.isEmpty()) {
                Map<String, String> specs1 = (Map<String, String>) q1.getDocuments().get(0).get("specsMap");

                db.collection("products").whereEqualTo("name", n2).get().addOnSuccessListener(q2 -> {
                    if (!q2.isEmpty()) {
                        Map<String, String> specs2 = (Map<String, String>) q2.getDocuments().get(0).get("specsMap");
                        buildComparisonRows(specs1, specs2);
                    }
                });
            } else {
                Toast.makeText(this, "Product data missing", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buildComparisonRows(Map<String, String> s1, Map<String, String> s2) {
        if (s1 == null || s2 == null) return;

        // Get all unique keys from both maps
        Set<String> allKeys = new HashSet<>(s1.keySet());
        allKeys.addAll(s2.keySet());

        for (String key : allKeys) {
            TableRow row = new TableRow(this);
            row.setPadding(0, 4, 0, 4);

            TextView tvKey = createCell(key, true);
            TextView tvVal1 = createCell(s1.getOrDefault(key, "N/A"), false);
            TextView tvVal2 = createCell(s2.getOrDefault(key, "N/A"), false);

            row.addView(tvKey);
            row.addView(tvVal1);
            row.addView(tvVal2);
            tableLayout.addView(row);
        }
    }

    private TextView createCell(String text, boolean isLabel) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(isLabel ? Color.parseColor("#F5A327") : Color.WHITE);
        tv.setPadding(24, 24, 24, 24);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setGravity(Gravity.CENTER_VERTICAL);
        return tv;
    }
}