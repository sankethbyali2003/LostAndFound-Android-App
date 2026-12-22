package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        Button btnPost = findViewById(R.id.btnPostItem);
        Button btnView = findViewById(R.id.btnViewItems);
        Button btnLogout = findViewById(R.id.btnLogout);

        String name = getIntent().getStringExtra("name");
        if (name == null) {
            name = getSharedPreferences("Session", MODE_PRIVATE).getString("name", "User");
        }
        tvWelcome.setText("Welcome, " + name + "!");

        btnPost.setOnClickListener(v -> startActivity(new Intent(this, PostItemActivity.class)));
        btnView.setOnClickListener(v -> startActivity(new Intent(this, ItemsListActivity.class)));
        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("Session", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
