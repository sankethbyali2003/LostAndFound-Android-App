package com.example.lostandfound;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ItemDetailActivity extends AppCompatActivity {
    DBHelper db;
    Item item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_detail);

        db = new DBHelper(this);
        boolean isAdmin = getIntent().getBooleanExtra("admin", false);
        item = db.getItem(getIntent().getIntExtra("id", -1));
        if (item == null) {
            finish();
            return;
        }

        ImageView iv = findViewById(R.id.ivDetail);
        Bitmap bmp = ImageUtils.load(item.imagePath, 900);
        if (bmp != null) {
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageBitmap(bmp);
        } else {
            iv.setImageResource(R.drawable.ic_lost_found);
        }

        ((TextView) findViewById(R.id.tvDName)).setText(item.name);
        ((TextView) findViewById(R.id.tvDType)).setText(item.type.toUpperCase() + " ITEM");
        ((TextView) findViewById(R.id.tvDCategory)).setText("Category: " + item.category);
        ((TextView) findViewById(R.id.tvDLocation)).setText("Location: " + item.location);
        ((TextView) findViewById(R.id.tvDDateTime)).setText("Date & Time: " + item.date + "  " + item.time);
        ((TextView) findViewById(R.id.tvDDesc)).setText("Description: " + item.description);
        ((TextView) findViewById(R.id.tvDContact)).setText("Contact: " + item.contact);
        ((TextView) findViewById(R.id.tvDPostedBy)).setText("Posted by: " + item.postedBy);
        ((TextView) findViewById(R.id.tvDStatus)).setText("Status: " + item.status);

        String me = getSharedPreferences("Session", MODE_PRIVATE).getString("email", "");
        boolean owner = me.equals(item.postedBy);
        boolean active = "Active".equals(item.status);

        Button btnCall = findViewById(R.id.btnCall);
        Button btnClaim = findViewById(R.id.btnClaim);
        Button btnReturned = findViewById(R.id.btnReturned);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnReturned.setVisibility((active && (owner || isAdmin)) ? View.VISIBLE : View.GONE);
        btnDelete.setVisibility((owner || isAdmin) ? View.VISIBLE : View.GONE);

        boolean isFound = "Found".equalsIgnoreCase(item.type);

        btnClaim.setVisibility(
                (isFound && active && !owner && !isAdmin)
                        ? View.VISIBLE : View.GONE
        );

        btnCall.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + item.contact))));

        btnClaim.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ItemDetailActivity.this,
                    ClaimRequestActivity.class
            );

            intent.putExtra("item_id", item.id);
            startActivity(intent);
        });

        btnReturned.setOnClickListener(v -> {
            db.markReturned(item.id);
            Toast.makeText(this, "Marked as returned", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnDelete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete item")
                .setMessage("Do you want to delete this item?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteItem(item.id);
                    Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
    }
}
