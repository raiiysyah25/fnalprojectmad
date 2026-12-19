package com.example.projectfinal;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    EditText nameInput, studentIdInput, passwordInput;
    Spinner programSpinner;
    CheckBox agreeCheckBox;
    Button registerButton;
    TextView tvBackToLogin;

    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DBHelper(this);

        nameInput = findViewById(R.id.nameInput);
        studentIdInput = findViewById(R.id.studentIdInput);
        passwordInput = findViewById(R.id.passwordInput);
        programSpinner = findViewById(R.id.programSpinner);
        agreeCheckBox = findViewById(R.id.agreeCheckBox);
        registerButton = findViewById(R.id.registerButton);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        String fullText = "Already have an account? Back to log in";
        SpannableString spannable = new SpannableString(fullText);
        String linkText = "Back to log in";
        int start = fullText.indexOf(linkText);
        if (start >= 0) {
            int end = start + linkText.length();
            spannable.setSpan(
                    new ForegroundColorSpan(Color.parseColor("#263A50")),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            spannable.setSpan(
                    new StyleSpan(Typeface.BOLD),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        tvBackToLogin.setText(spannable);

        tvBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        String[] programs = {
                "Select Study Program",
                "Information Systems",
                "Informatics",
                "Management",
                "Accounting",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                programs
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        programSpinner.setAdapter(adapter);

        registerButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String studentId = studentIdInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            String program = programSpinner.getSelectedItem().toString();

            if (name.isEmpty() || studentId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please complete all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (programSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select your study program",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!agreeCheckBox.isChecked()) {
                Toast.makeText(this, "Please agree to the terms",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.registerUser(name, studentId, password, program);

            if (success) {
                Toast.makeText(this,
                        "Account created successfully!",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,
                        "Student ID already registered",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}