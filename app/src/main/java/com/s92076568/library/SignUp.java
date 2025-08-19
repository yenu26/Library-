package com.s92076568.library;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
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

public class SignUp extends AppCompatActivity {

    EditText usernameEditText, emailEditText, phoneEditText, passwordEditText, locationEditText;
    Button signUpButton;
    TextView signInText;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usernameEditText = findViewById(R.id.usernameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        locationEditText = findViewById(R.id.locationEditText);
        signUpButton = findViewById(R.id.signUpButton);
        signInText = findViewById(R.id.signInText);

        dbHelper = new DatabaseHelper(this);

        signUpButton.setOnClickListener(view -> {
            String username = usernameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();
            String location = locationEditText.getText().toString().trim();

            if (username.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || location.isEmpty()) {
                Toast.makeText(SignUp.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.insertUser(username, email, phone, password, location);

            if (success) {
                Toast.makeText(SignUp.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(SignUp.this, SignIn.class));
                finish();
            } else {
                Toast.makeText(SignUp.this, "Email already exists!", Toast.LENGTH_SHORT).show();
            }
        });

        String fullText = "Do you have an account? Sign In";
        SpannableString spannableString = new SpannableString(fullText);
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                startActivity(new Intent(SignUp.this, SignIn.class));
                finish();
            }
        };

        int startIndex = fullText.indexOf("Sign In");
        spannableString.setSpan(clickableSpan, startIndex, startIndex + 7, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);

        signInText.setText(spannableString);
        signInText.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
