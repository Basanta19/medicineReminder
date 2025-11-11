package com.example.medicinereminder;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class ForgetPasswordActivity extends AppCompatActivity {
    private EditText edtEmail;
    private DatabaseHelper dbHelper;
    private String verificationCode;
    private String userEmail;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        dbHelper = new DatabaseHelper(this);
        edtEmail = findViewById(R.id.edtEmail);

        Button btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(v -> handlePasswordReset());

        TextView txtLogin = findViewById(R.id.txtLogin);
        txtLogin.setOnClickListener(v -> {
            startActivity(new Intent(ForgetPasswordActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void handlePasswordReset() {
        userEmail = edtEmail.getText().toString().trim();

        if (userEmail.isEmpty()) {
            Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.checkEmail(userEmail)) {
            verificationCode = generateVerificationCode();


            Toast.makeText(this, "Verification code sent to your email: " + verificationCode, Toast.LENGTH_LONG).show();

            Intent intent = new Intent(this, VerificationActivity.class);
            intent.putExtra("verification_code", verificationCode);
            intent.putExtra("user_email", userEmail);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Email not registered", Toast.LENGTH_SHORT).show();
        }
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}