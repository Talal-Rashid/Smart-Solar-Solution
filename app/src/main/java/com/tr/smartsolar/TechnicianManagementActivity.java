package com.tr.smartsolar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TechnicianManagementActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private ArrayAdapter<String> adapter;
    private List<String> techList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tech_management);

        db = FirebaseFirestore.getInstance();
        ListView lv = findViewById(R.id.lvTechnicians);
        EditText etName = findViewById(R.id.etTechName);
        EditText etEmail = findViewById(R.id.etTechEmail);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, techList);
        lv.setAdapter(adapter);

        findViewById(R.id.btnAddTech).setOnClickListener(v -> {
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            if(!name.isEmpty() && !email.isEmpty()) {
                Map<String, Object> tech = new HashMap<>();
                tech.put("firstName", name);
                tech.put("email", email);
                tech.put("type", "Technician");
                tech.put("status", "approved");

                db.collection("pending_users").document(email).set(tech)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Technician Added", Toast.LENGTH_SHORT).show();
                            fetchTechs();
                        });
            }
        });

        lv.setOnItemClickListener((parent, view, position, id) -> {
            String selected = techList.get(position);
            // Extract email from "Name (email)"
            String techEmail = selected.substring(selected.indexOf("(") + 1, selected.indexOf(")"));
            showAssignmentPrompt(techEmail);
        });

        fetchTechs();
    }

    private void showAssignmentPrompt(String techEmail) {
        Intent intent = new Intent(this, AdminOrderActivity.class);
        intent.putExtra("filter", "warehouse");
        intent.putExtra("assignToTechEmail", techEmail);
        startActivity(intent);
        Toast.makeText(this, "Select a Warehouse Order to assign to this Tech", Toast.LENGTH_LONG).show();
    }

    private void fetchTechs() {
        db.collection("pending_users").whereEqualTo("type", "Technician").get()
                .addOnSuccessListener(snap -> {
                    techList.clear();
                    for (var doc : snap) {
                        techList.add(doc.getString("firstName") + " (" + doc.getId() + ")");
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}