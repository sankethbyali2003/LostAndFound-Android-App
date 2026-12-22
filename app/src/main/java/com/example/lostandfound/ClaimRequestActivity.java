
package com.example.lostandfound;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ClaimRequestActivity extends AppCompatActivity {

    EditText etSerialNumber, etUniqueMarks, etOwnershipDetails;
    Button btnSubmitClaim;

    DBHelper db;
    int itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_claim_request);

        db = new DBHelper(this);

        etSerialNumber = findViewById(R.id.etSerialNumber);
        etUniqueMarks = findViewById(R.id.etUniqueMarks);
        etOwnershipDetails = findViewById(R.id.etOwnershipDetails);
        btnSubmitClaim = findViewById(R.id.btnSubmitClaim);

        itemId = getIntent().getIntExtra("item_id", -1);

        btnSubmitClaim.setOnClickListener(v -> submitClaimRequest());
    }

    private void submitClaimRequest() {

        String serialNumber = etSerialNumber.getText().toString().trim();
        String uniqueMarks = etUniqueMarks.getText().toString().trim();
        String ownershipDetails = etOwnershipDetails.getText().toString().trim();

        if (uniqueMarks.isEmpty()) {
            etUniqueMarks.setError("Please enter unique identification marks");
            etUniqueMarks.requestFocus();
            return;
        }

        if (ownershipDetails.isEmpty()) {
            etOwnershipDetails.setError("Please enter ownership details");
            etOwnershipDetails.requestFocus();
            return;
        }

        if (itemId == -1) {
            Toast.makeText(this, "Invalid item. Please try again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String email = getSharedPreferences("Session", MODE_PRIVATE)
                .getString("email", "");

        if (email.isEmpty()) {
            Toast.makeText(this, "Please login first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Claim claim = new Claim();
        claim.itemId = itemId;
        claim.claimantEmail = email;
        claim.reason = "Serial Number: " + (serialNumber.isEmpty()
                ? "Not provided" : serialNumber)
                + "\nUnique Marks: " + uniqueMarks
                + "\nOwnership Details: " + ownershipDetails;

        long result = db.submitClaim(claim);

        if (result != -1) {
            Toast.makeText(this, "Claim request submitted successfully!",
                    Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to submit claim request.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
