package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputLayout emailInputLayout;
    private TextInputEditText emailEditText;
    private MaterialButton resetPasswordButton;
    private MaterialButton backToLoginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initializeViews();
        setupToolbar();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        emailInputLayout = findViewById(R.id.email_input_layout);
        emailEditText = findViewById(R.id.email_edit_text);
        resetPasswordButton = findViewById(R.id.reset_password_button);
        backToLoginButton = findViewById(R.id.back_to_login_button);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reset Password");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        if (resetPasswordButton != null) {
            resetPasswordButton.setOnClickListener(v -> {
                handlePasswordReset();
            });
        }
        
        if (backToLoginButton != null) {
            backToLoginButton.setOnClickListener(v -> {
                finish(); // Go back to login
            });
        }
    }

    private void handlePasswordReset() {
        String email = emailEditText != null ? emailEditText.getText().toString().trim() : "";
        
        // Clear previous errors
        if (emailInputLayout != null) {
            emailInputLayout.setError(null);
        }
        
        // Validate email
        if (TextUtils.isEmpty(email)) {
            if (emailInputLayout != null) {
                emailInputLayout.setError("Email is required");
            }
            return;
        }
        
        if (!isValidEmail(email)) {
            if (emailInputLayout != null) {
                emailInputLayout.setError("Please enter a valid email address");
            }
            return;
        }
        
        // Simulate password reset process
        simulatePasswordReset(email);
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void simulatePasswordReset(String email) {
        // In a real app, you would integrate with Firebase Auth or your backend
        // For now, we'll simulate the process
        
        // Show loading state
        if (resetPasswordButton != null) {
            resetPasswordButton.setEnabled(false);
            resetPasswordButton.setText("Sending...");
        }
        
        // Simulate network delay
        new android.os.Handler().postDelayed(() -> {
            // Reset button state
            if (resetPasswordButton != null) {
                resetPasswordButton.setEnabled(true);
                resetPasswordButton.setText("Send Reset Link");
            }
            
            // Show success message
            showSuccessDialog(email);
            
        }, 2000); // 2 second delay to simulate network request
    }

    private void showSuccessDialog(String email) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Reset Link Sent");
        builder.setMessage("A password reset link has been sent to " + email + ". Please check your email and follow the instructions to reset your password.");
        builder.setPositiveButton("OK", (dialog, which) -> {
            // Go back to login screen
            finish();
        });
        builder.setCancelable(false);
        builder.show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
