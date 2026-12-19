package com.example.projectfinal;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    EditText nameInput, studentIdInput;
    Button loginButton;
    TextView registerLink;

    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DBHelper(this);

        nameInput = findViewById(R.id.nameInput);
        studentIdInput = findViewById(R.id.studentIdInput);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);

        loginButton.setOnClickListener(v -> {

            String name = nameInput.getText().toString().trim();
            String studentId = studentIdInput.getText().toString().trim();

            if (name.isEmpty() || studentId.isEmpty()) {
                Toast.makeText(this,
                        "Please enter your name and student ID",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = db.loginUser(name, studentId);

            if (userId != -1) {

                Toast.makeText(this, "Welcome back!",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        MainActivity.this, HomeActivity.class);

                intent.putExtra("USER_ID", userId);
                startActivity(intent);
                finish();

            } else {

                Toast.makeText(this,
                        "Invalid name or student ID",
                        Toast.LENGTH_SHORT).show();
            }
        });

        registerLink.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
