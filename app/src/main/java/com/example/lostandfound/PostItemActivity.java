package com.example.lostandfound;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class PostItemActivity extends AppCompatActivity {
    private static final String[] CATEGORIES = {"Select Category", "ID Card", "Books",
            "Electronics", "Wallet / Money", "Keys", "Clothing", "Bag", "Other"};

    ImageView ivPhoto;
    EditText etName, etDesc, etLocation, etContact;
    Spinner spCategory;
    RadioGroup rgType;
    Button btnChoose, btnDate, btnTime, btnPost;
    TextView tvDateTime;

    String imagePath = "", pickedDate = "", pickedTime = "";
    ActivityResultLauncher<String> imagePicker;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_item);
        db = new DBHelper(this);

        ivPhoto = findViewById(R.id.ivPhoto);
        etName = findViewById(R.id.etItemName);
        etDesc = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        etContact = findViewById(R.id.etContact);
        spCategory = findViewById(R.id.spCategory);
        rgType = findViewById(R.id.rgType);
        btnChoose = findViewById(R.id.btnChoosePhoto);
        btnDate = findViewById(R.id.btnPostDate);
        btnTime = findViewById(R.id.btnPostTime);
        btnPost = findViewById(R.id.btnPost);
        tvDateTime = findViewById(R.id.tvPostDateTime);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        imagePicker = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri == null) return;
            String path = ImageUtils.saveImage(this, uri);
            if (path == null) {
                toast("Could not load the image");
                return;
            }
            imagePath = path;
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivPhoto.setImageBitmap(ImageUtils.load(path, 600));
        });

        ivPhoto.setOnClickListener(v -> imagePicker.launch("image/*"));
        btnChoose.setOnClickListener(v -> imagePicker.launch("image/*"));
        btnDate.setOnClickListener(v -> pickDate());
        btnTime.setOnClickListener(v -> pickTime());
        btnPost.setOnClickListener(v -> postItem());
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            pickedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m + 1, y);
            updateDateTime();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickTime() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, h, min) -> {
            pickedTime = String.format(Locale.getDefault(), "%02d:%02d", h, min);
            updateDateTime();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void updateDateTime() {
        tvDateTime.setText("Selected: " + (pickedDate.isEmpty() ? "--" : pickedDate)
                + "  " + (pickedTime.isEmpty() ? "--" : pickedTime));
    }

    private void postItem() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String contact = etContact.getText().toString().trim();

        if (name.isEmpty()) { etName.setError("Enter item name"); return; }
        if (spCategory.getSelectedItemPosition() == 0) { toast("Select a category"); return; }
        if (rgType.getCheckedRadioButtonId() == -1) { toast("Select Lost or Found"); return; }
        if (location.isEmpty()) { etLocation.setError("Enter location"); return; }
        if (pickedDate.isEmpty() || pickedTime.isEmpty()) { toast("Pick date and time"); return; }
        if (contact.length() != 10) { etContact.setError("Enter 10-digit number"); return; }

        Item item = new Item();
        item.name = name;
        item.description = desc.isEmpty() ? "No description" : desc;
        item.category = spCategory.getSelectedItem().toString();
        item.type = rgType.getCheckedRadioButtonId() == R.id.rbLost ? "Lost" : "Found";
        item.location = location;
        item.date = pickedDate;
        item.time = pickedTime;
        item.imagePath = imagePath;
        item.contact = contact;
        item.postedBy = getSharedPreferences("Session", MODE_PRIVATE).getString("email", "");

        db.addItem(item);
        toast("Item posted successfully");
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
