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

public class SignIn extends AppCompatActivity {

    EditText emailEditText, passwordEditText;
    Button signInButton;
    TextView signUpText;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        signInButton = findViewById(R.id.signInButton);
        signUpText = findViewById(R.id.signUpText);

        dbHelper = new DatabaseHelper(this);

        signInButton.setOnClickListener(view -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(SignIn.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔐 Check if user is librarian
            if (email.equals("librarian@gmail.com") && password.equals("Librarian123@")) {
                Toast.makeText(SignIn.this, "Librarian Login successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(SignIn.this, Libhome.class);
                intent.putExtra("userType", "librarian");  // Pass librarian flag
                startActivity(intent);
                finish();
                return;
            }

            // 👤 Validate regular user from database
            boolean isValid = dbHelper.validateUser(email, password);

            if (isValid) {
                Toast.makeText(SignIn.this, "Login successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(SignIn.this, Home.class);
                intent.putExtra("userType", "user");  // Pass user flag
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(SignIn.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        });

        // ➕ Sign up link
        String text = "Don't have an account? Sign Up";
        SpannableString spannableString = new SpannableString(text);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                startActivity(new Intent(SignIn.this, SignUp.class));
                finish();
            }
        };

        int start = text.indexOf("Sign Up");
        spannableString.setSpan(clickableSpan, start, start + 7, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);

        signUpText.setText(spannableString);
        signUpText.setMovementMethod(LinkMovementMethod.getInstance());
    }
}