package com.example.lostandfound;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {
    EditText etName, etEmail, etPhone, etPassword;
    Spinner spDepartment;
    RadioGroup rgRole;
    CheckBox cbLost, cbFound, cbTerms;
    ToggleButton tbAlerts;
    Button btnDate, btnTime, btnRegister;
    TextView tvDateTime, tvLoginLink;

    String pickedDate = "", pickedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        spDepartment = findViewById(R.id.spDepartment);
        rgRole = findViewById(R.id.rgRole);
        cbLost = findViewById(R.id.cbLost);
        cbFound = findViewById(R.id.cbFound);
        cbTerms = findViewById(R.id.cbTerms);
        tbAlerts = findViewById(R.id.tbAlerts);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnRegister = findViewById(R.id.btnRegister);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        // Spinner setup
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.departments, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDepartment.setAdapter(adapter);

        btnDate.setOnClickListener(v -> showDatePicker());
        btnTime.setOnClickListener(v -> showTimePicker());
        btnRegister.setOnClickListener(v -> register());
        tvLoginLink.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            pickedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
            updateDateTimeText();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            pickedTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            updateDateTimeText();
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void updateDateTimeText() {
        String d = pickedDate.isEmpty() ? "--" : pickedDate;
        String t = pickedTime.isEmpty() ? "--" : pickedTime;
        tvDateTime.setText("Selected: " + d + "  " + t);
    }

    private void register() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (name.isEmpty()) { etName.setError("Enter your name"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { etEmail.setError("Invalid email"); return; }
        if (phone.length() != 10) { etPhone.setError("Enter 10-digit number"); return; }
        if (password.length() < 6) { etPassword.setError("Minimum 6 characters"); return; }
        if (spDepartment.getSelectedItemPosition() == 0) { toast("Select your department"); return; }
        if (rgRole.getCheckedRadioButtonId() == -1) { toast("Select Student or Staff"); return; }
        if (!cbLost.isChecked() && !cbFound.isChecked()) { toast("Choose at least one option"); return; }
        if (pickedDate.isEmpty() || pickedTime.isEmpty()) { toast("Pick date and time"); return; }
        if (!cbTerms.isChecked()) { toast("Accept the terms and conditions"); return; }

        String role = rgRole.getCheckedRadioButtonId() == R.id.rbStudent ? "Student" : "Staff";

        SharedPreferences.Editor ed = getSharedPreferences("LostFoundUsers", MODE_PRIVATE).edit();
        ed.putString("name_" + email, name);
        ed.putString("pass_" + email, password);
        ed.putString("phone_" + email, phone);
        ed.putString("dept_" + email, spDepartment.getSelectedItem().toString());
        ed.putString("role_" + email, role);
        ed.putBoolean("alerts_" + email, tbAlerts.isChecked());
        ed.putString("pickup_" + email, pickedDate + " " + pickedTime);
        ed.apply();

        toast("Registration successful! Please login.");
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
