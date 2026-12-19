package com.example.projectfinal;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    EditText nameInput, studentIdInput, passwordInput;
    Spinner programSpinner;
    CheckBox agreeCheckBox;
    Button registerButton;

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

            if (name.isEmpty() || studentId.isEmpty() ||
                    password.isEmpty()) {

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

            boolean success = db.registerUser(
                    name, studentId, password, program
            );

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
