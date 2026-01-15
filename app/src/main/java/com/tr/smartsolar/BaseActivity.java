package com.tr.smartsolar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {
    private View loadingOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        // Create root container
        FrameLayout root = new FrameLayout(this);
        LayoutInflater.from(this).inflate(layoutResID, root, true);

        // Add universal loader on top of everything
        loadingOverlay = LayoutInflater.from(this).inflate(R.layout.layout_loading, root, false);
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(View.GONE); // Hidden by default
            root.addView(loadingOverlay);
        }

        super.setContentView(root);
    }

    public void showLoading() {
        if (loadingOverlay != null) loadingOverlay.setVisibility(View.VISIBLE);
    }

    public void hideLoading() {
        if (loadingOverlay != null) loadingOverlay.setVisibility(View.GONE);
    }
}