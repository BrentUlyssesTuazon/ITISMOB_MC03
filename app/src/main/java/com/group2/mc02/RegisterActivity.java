package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    // Declare UI Widgets
    EditText FullNameEt, BirthdayEt, EmailEt, PasswordEt;
    Button RegisterBtn, BackBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        // Connect variables to XML views
        FullNameEt = findViewById(R.id.fullNameEt);
        BirthdayEt = findViewById(R.id.birthdayEt);
        EmailEt = findViewById(R.id.emailEt);
        PasswordEt = findViewById(R.id.passwordEt);
        RegisterBtn = findViewById(R.id.registerBtn);
        BackBtn = findViewById(R.id.backBtn);

        // Declare Button Click
        RegisterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Collect String inputs
                String fullName = FullNameEt.getText().toString().trim();
                String birthday = BirthdayEt.getText().toString().trim();
                String email = EmailEt.getText().toString().trim();
                String password = PasswordEt.getText().toString().trim();

                // Validate input (empty check)
                if (fullName.isEmpty() || birthday.isEmpty()
                        || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegisterActivity.this,
                            "Please fill in all registration fields",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (DataGenerator.isEmailTaken(email)) {
                    Toast.makeText(RegisterActivity.this,
                            "That email is already registered. Please log in instead.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                DataGenerator.registerUser(fullName, birthday, email, password);
                Toast.makeText(RegisterActivity.this,
                        "Account registered successfully",
                        Toast.LENGTH_SHORT).show();

                Intent i = new Intent(RegisterActivity.this, HomeActivity.class);
                startActivity(i);
                finish();
            }
        });

        BackBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
