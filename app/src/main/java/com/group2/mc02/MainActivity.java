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

public class MainActivity extends AppCompatActivity {

    // Declare UI Widgets
    EditText UserNameEt, PasswordEt;
    Button LoginBtn, RegisterBtn;

    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Skip the login screen if the user never logged out
        if (PrefsHelper.isLoggedIn(this)) {
            Intent i = new Intent(MainActivity.this, HomeActivity.class);
            startActivity(i);
            finish();
            return;
        }

        userDAO = new UserDAO(this);

        // Connect variables to XML views
        UserNameEt = findViewById(R.id.userNameEt);
        PasswordEt = findViewById(R.id.passwordEt);
        LoginBtn = findViewById(R.id.loginBtn);
        RegisterBtn = findViewById(R.id.registerBtn);

        // Declare Button Click
        LoginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Collect String inputs
                String email = UserNameEt.getText().toString().trim();
                String password = PasswordEt.getText().toString();

                // Validate input (empty check)
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Please enter your email and password",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check credentials and give feedback
                long userId = userDAO.login(email, password);
                if (userId != -1) {
                    // Remember who is logged in
                    PrefsHelper.saveUserId(MainActivity.this, userId);

                    Toast.makeText(MainActivity.this,
                            "Login Successful",
                            Toast.LENGTH_SHORT).show();

                    Intent i = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Invalid Credentials",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        RegisterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(i);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
