package com.example.medicinereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class VerificationActivity extends AppCompatActivity {
    private EditText edtVerificationCode;
    private String correctCode;
    private String userEmail;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        dbHelper = new DatabaseHelper(this);

        correctCode = getIntent().getStringExtra("verification_code");
        userEmail = getIntent().getStringExtra("user_email");

        edtVerificationCode = findViewById(R.id.edtVerificationCode);
        Button btnVerify = findViewById(R.id.btnVerify);

        btnVerify.setOnClickListener(v -> verifyCode());
    }

    private void verifyCode() {
        String enteredCode = edtVerificationCode.getText().toString().trim();

        if (enteredCode.isEmpty()) {
            Toast.makeText(this, "Please enter verification code", Toast.LENGTH_SHORT).show();
            return;
        }

        if (enteredCode.equals(correctCode)) {
            Intent intent = new Intent(this, ResetPasswordActivity.class);
            intent.putExtra("user_email", userEmail);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid verification code", Toast.LENGTH_SHORT).show();
        }
    }
}