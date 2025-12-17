package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private EditText nameEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button createAccountButton;
    private RelativeLayout facebookButton;
    private RelativeLayout googleButton;
    private ImageView alreadyHaveAccountText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Initialize views
        nameEditText = findViewById(R.id.name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        passwordEditText = findViewById(R.id.password_edit_text);
        createAccountButton = findViewById(R.id.create_account_button);
        facebookButton = findViewById(R.id.facebook_button);
        googleButton = findViewById(R.id.google_button);
        alreadyHaveAccountText = findViewById(R.id.already_have_account_text);

        // Set click listeners
        createAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle sign up
                handleSignUp();
            }
        });

        facebookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle Facebook sign up
                handleFacebookSignUp();
            }
        });

        googleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Handle Google sign up
                handleGoogleSignUp();
            }
        });

        alreadyHaveAccountText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to login
                navigateToLogin();
            }
        });
    }

    private void handleSignUp() {
        // Get input values
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        
        // Basic validation
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (email.isEmpty()) {
            Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (password.isEmpty()) {
            Toast.makeText(this, "Please enter your password", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Show success message and navigate
        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show();
        navigateToMain();
    }

    private void handleFacebookSignUp() {
        // Show feedback that Facebook button is working
        Toast.makeText(this, "Facebook Sign Up clicked!", Toast.LENGTH_SHORT).show();
        // Handle Facebook sign up integration
        // For now, just navigate to MainActivity after a short delay
        navigateToMain();
    }

    private void handleGoogleSignUp() {
        // Show feedback that Google button is working
        Toast.makeText(this, "Google Sign Up clicked!", Toast.LENGTH_SHORT).show();
        // Handle Google sign up integration
        // For now, just navigate to MainActivity after a short delay
        navigateToMain();
    }

    private void navigateToLogin() {
        Toast.makeText(this, "Navigating to Login...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }

    private void navigateToMain() {
        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }
}
