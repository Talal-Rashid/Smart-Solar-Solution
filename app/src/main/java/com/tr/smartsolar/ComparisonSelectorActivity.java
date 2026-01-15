package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class ComparisonSelectorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comparison_selector); // Requires a simple ListView XML

        String category = getIntent().getStringExtra("category");
        String prod1 = getIntent().getStringExtra("prod1_name");

        ListView listView = findViewById(R.id.lvCompareSelection);
        List<String> productNames = new ArrayList<>();

        FirebaseFirestore.getInstance().collection("products")
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (var doc : queryDocumentSnapshots) {
                        String name = doc.getString("name");
                        if (!name.equals(prod1)) productNames.add(name);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, productNames);
                    listView.setAdapter(adapter);
                });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, ComparisonActivity.class);
            intent.putExtra("prod1_name", prod1);
            intent.putExtra("prod2_name", productNames.get(position));
            startActivity(intent);
        });
    }
}