package com.tr.smartsolar;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ReportIssueActivity extends BaseActivity {

    private EditText etSubject, etDescription;
    private TextView tvHeader;
    private String type, orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_issue);

        // 1. Get Intent Data
        type = getIntent().getStringExtra("type");
        orderId = getIntent().getStringExtra("orderId");

        // 2. Initialize Views (Matches your XML IDs)
        tvHeader = findViewById(R.id.tvReportHeader);
        etSubject = findViewById(R.id.etReportSubject);
        etDescription = findViewById(R.id.etReportDescription);
        Button btnSubmit = findViewById(R.id.btnSubmitReport);

        // 3. Customize UI
        if ("Consultation".equals(type)) {
            tvHeader.setText("Expert Consultation Request");
            etSubject.setHint("Topic of Interest");
        } else {
            String displayId = (orderId != null && orderId.length() > 6) ? orderId.substring(0,6) : "Unknown";
            tvHeader.setText("Report Issue for Order #" + displayId);
        }

        btnSubmit.setOnClickListener(v -> submitToFirestore());
    }

    private void submitToFirestore() {
        String subject = etSubject.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (subject.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading();
        String email = getSharedPreferences("UserSession", MODE_PRIVATE).getString("email", "");

        Map<String, Object> report = new HashMap<>();
        report.put("userEmail", email);
        report.put("type", type);
        report.put("orderId", orderId);
        report.put("subject", subject);
        report.put("description", desc);
        report.put("status", "Pending");
        report.put("timestamp", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection("support_requests").add(report)
                .addOnSuccessListener(ref -> {
                    hideLoading();
                    Toast.makeText(this, "Submitted! We will contact you soon.", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> hideLoading());
    }
}