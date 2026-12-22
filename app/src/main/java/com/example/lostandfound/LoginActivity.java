package com.example.lostandfound;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPassword;
    Button btnLogin;
    TextView tvRegisterLink, tvAdminLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);
        tvAdminLink = findViewById(R.id.tvAdminLink);

        btnLogin.setOnClickListener(v -> doLogin());
        tvRegisterLink.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        tvAdminLink.setOnClickListener(v ->
                startActivity(new Intent(this, AdminLoginActivity.class)));
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("LostFoundUsers", MODE_PRIVATE);
        String savedPass = prefs.getString("pass_" + email, null);

        if (savedPass == null) {
            Toast.makeText(this, "No account found. Please register.", Toast.LENGTH_SHORT).show();
        } else if (!savedPass.equals(password)) {
            Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show();
        } else {
            String name = prefs.getString("name_" + email, "User");
            getSharedPreferences("Session", MODE_PRIVATE).edit()
                    .putString("email", email)
                    .putString("name", name)
                    .apply();
            Intent i = new Intent(this, HomeActivity.class);
            i.putExtra("name", name);
            startActivity(i);
            finish();
        }
    }
}
