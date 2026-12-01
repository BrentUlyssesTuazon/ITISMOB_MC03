package com.group2.mc02;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;

public class RegisterActivity extends AppCompatActivity {

    // Declare UI Widgets
    EditText FullNameEt, BirthdayEt, EmailEt, PasswordEt;
    Button RegisterBtn, BackBtn;

    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        userDAO = new UserDAO();

        // Connect variables to XML views
        FullNameEt = findViewById(R.id.fullNameEt);
        BirthdayEt = findViewById(R.id.birthdayEt);
        EmailEt = findViewById(R.id.emailEt);
        PasswordEt = findViewById(R.id.passwordEt);
        RegisterBtn = findViewById(R.id.registerBtn);
        BackBtn = findViewById(R.id.backBtn);

        // Birthday is picked from a calendar instead of typed
        BirthdayEt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // Declare Button Click
        RegisterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Collect String inputs
                String fullName = FullNameEt.getText().toString().trim();
                String birthday = BirthdayEt.getText().toString().trim();
                String email = EmailEt.getText().toString().trim();
                String password = PasswordEt.getText().toString();

                // Validate input (empty check)
                if (fullName.isEmpty() || birthday.isEmpty()
                        || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegisterActivity.this,
                            "Please fill in all registration fields",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (fullName.length() > 100) {
                    Toast.makeText(RegisterActivity.this,
                            "Name is too long",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(RegisterActivity.this,
                            "Please enter a valid email",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(RegisterActivity.this,
                            "Password should be at least 6 characters",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                setLoading(true);

                // Firebase also checks if the email is taken and tells us in onError
                final String name = fullName;
                userDAO.register(fullName, birthday, email, password, new DataCallback<String>() {
                    @Override
                    public void onSuccess(String uid) {
                        // Firebase logs the new user in right away
                        PrefsHelper.saveFullName(RegisterActivity.this, name);
                        Toast.makeText(RegisterActivity.this,
                                "Account registered successfully",
                                Toast.LENGTH_SHORT).show();

                        Intent i = new Intent(RegisterActivity.this, HomeActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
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

    private void setLoading(boolean loading) {
        RegisterBtn.setEnabled(!loading);
        BackBtn.setEnabled(!loading);
        RegisterBtn.setText(loading ? "CREATING ACCOUNT..." : "REGISTER ACCOUNT");
    }

    private void showDatePicker() {
        // Start the calendar at 18 years ago since most users are students
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR) - 18;
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int pickedYear, int pickedMonth, int pickedDay) {
                        // month starts at 0 so add 1
                        String date = String.format("%02d/%02d/%04d", pickedMonth + 1, pickedDay, pickedYear);
                        BirthdayEt.setText(date);
                    }
                }, year, month, day);

        // Can't pick a birthday in the future
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }
}
