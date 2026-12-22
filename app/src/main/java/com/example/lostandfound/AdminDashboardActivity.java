package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {
    TextView tvTotal, tvLost, tvFound, tvReturned;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        db = new DBHelper(this);

        tvTotal = findViewById(R.id.tvTotal);
        tvLost = findViewById(R.id.tvLostCount);
        tvFound = findViewById(R.id.tvFoundCount);
        tvReturned = findViewById(R.id.tvReturnedCount);

        Button btnManage = findViewById(R.id.btnManage);
        Button btnLogout = findViewById(R.id.btnAdminLogout);

        btnManage.setOnClickListener(v -> {
            Intent i = new Intent(this, ItemsListActivity.class);
            i.putExtra("admin", true);
            startActivity(i);
        });
        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvTotal.setText("Total items: " + db.count(null, null));
        tvLost.setText("Lost items: " + db.count("Lost", null));
        tvFound.setText("Found items: " + db.count("Found", null));
        tvReturned.setText("Returned items: " + db.count(null, "Returned"));
    }
}
