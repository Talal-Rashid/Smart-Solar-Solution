package com.tr.smartsolar;

import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class KnowledgeBaseActivity extends BaseActivity {
    private RecyclerView recyclerView;
    private List<KnowledgeBase> list = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_knowledge_base); // Ensure you have this XML

        recyclerView = findViewById(R.id.recyclerKnowledge);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fetchArticles();
    }

    private void fetchArticles() {
        showLoading();
        FirebaseFirestore.getInstance().collection("knowledge_base").get()
                .addOnSuccessListener(snap -> {
                    list.clear();
                    list.addAll(snap.toObjects(KnowledgeBase.class));
                    // Set your adapter here
                    hideLoading();
                }).addOnFailureListener(e -> hideLoading());
    }
}