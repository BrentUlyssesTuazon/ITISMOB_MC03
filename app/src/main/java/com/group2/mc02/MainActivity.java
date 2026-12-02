package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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
    TextView ForgotPasswordTv;

    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        userDAO = new UserDAO();

        // Firebase remembers the login, so skip this screen if they never logged out
        if (userDAO.isLoggedIn()) {
            goToHome();
            return;
        }

        // Connect variables to XML views
        UserNameEt = findViewById(R.id.userNameEt);
        PasswordEt = findViewById(R.id.passwordEt);
        LoginBtn = findViewById(R.id.loginBtn);
        RegisterBtn = findViewById(R.id.registerBtn);
        ForgotPasswordTv = findViewById(R.id.forgotPasswordTv);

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

                // Disable the buttons so they can't be tapped twice while waiting
                setLoading(true);

                // Check credentials with Firebase and give feedback
                userDAO.login(email, password, new DataCallback<String>() {
                    @Override
                    public void onSuccess(String uid) {
                        Toast.makeText(MainActivity.this,
                                "Login Successful",
                                Toast.LENGTH_SHORT).show();
                        goToHome();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        RegisterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(i);
            }
        });

        // Uses the email typed in the email box
        ForgotPasswordTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = UserNameEt.getText().toString().trim();

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(MainActivity.this,
                            "Type your email above first, then tap Forgot password",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                ForgotPasswordTv.setEnabled(false);
                userDAO.sendPasswordReset(email, new DataCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        ForgotPasswordTv.setEnabled(true);
                        Toast.makeText(MainActivity.this,
                                "If that email has an account, we sent a link to reset the password",
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(String message) {
                        ForgotPasswordTv.setEnabled(true);
                        Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setLoading(boolean loading) {
        LoginBtn.setEnabled(!loading);
        RegisterBtn.setEnabled(!loading);
        LoginBtn.setText(loading ? "LOGGING IN..." : "LOGIN");
    }

    private void goToHome() {
        Intent i = new Intent(MainActivity.this, HomeActivity.class);
        startActivity(i);
        finish();
    }
}
