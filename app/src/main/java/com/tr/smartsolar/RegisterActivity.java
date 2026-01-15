package com.tr.smartsolar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import android.view.View;

public class RegisterActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private RadioGroup userType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        db = FirebaseFirestore.getInstance();

        userType = findViewById(R.id.userType);
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> finish());
        findViewById(R.id.registerButton).setOnClickListener(v -> registerUser());

        // Social links logic
        View.OnClickListener socialRegListener = v -> {
            String url = v.getId() == R.id.btnGoogleReg ?
                    "https://accounts.google.com/signup" : "https://www.facebook.com/r.php";
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        };
        findViewById(R.id.btnGoogleReg).setOnClickListener(socialRegListener);
        findViewById(R.id.btnFacebookReg).setOnClickListener(socialRegListener);
    }

    private void registerUser() {
        String mail = ((EditText)findViewById(R.id.email)).getText().toString().trim();
        String firstName = ((EditText)findViewById(R.id.firstName)).getText().toString().trim();
        String lastName = ((EditText)findViewById(R.id.lastName)).getText().toString().trim();
        String mobile = ((EditText)findViewById(R.id.mobile)).getText().toString().trim();
        String pinInput = ((EditText)findViewById(R.id.pin)).getText().toString().trim();
        String address = ((EditText)findViewById(R.id.address)).getText().toString().trim();
        String city = ((EditText)findViewById(R.id.city)).getText().toString().trim();

        int selectedId = userType.getCheckedRadioButtonId();
        if (mail.isEmpty() || pinInput.isEmpty() || selectedId == -1) {
            Toast.makeText(this, "Fields and Profile Type are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mapping the selection to correct DB roles
        String type = ((RadioButton)findViewById(selectedId)).getText().toString();

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("firstName", firstName);
        userMap.put("lastName", lastName);
        userMap.put("email", mail);
        userMap.put("phone", mobile);
        userMap.put("address", address);
        userMap.put("city", city);
        userMap.put("type", type); // Customer, Vendor, or Technician
        userMap.put("pinCode", pinInput);
        userMap.put("status", "pending");

        db.collection("pending_users").document(mail)
                .set(userMap)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registration Request Sent to Admin", Toast.LENGTH_LONG).show();
                    finish();
                });
    }
}