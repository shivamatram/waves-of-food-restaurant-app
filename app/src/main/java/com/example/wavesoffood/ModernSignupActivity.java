package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ModernSignupActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputLayout nameInputLayout;
    private TextInputEditText nameEditText;
    private TextInputLayout emailInputLayout;
    private TextInputEditText emailEditText;
    private TextInputLayout phoneInputLayout;
    private TextInputEditText phoneEditText;
    private TextInputLayout passwordInputLayout;
    private TextInputEditText passwordEditText;
    private TextInputLayout confirmPasswordInputLayout;
    private TextInputEditText confirmPasswordEditText;
    private CheckBox termsCheckBox;
    private MaterialButton signUpButton;
    private TextView loginText;
    
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WavesOfFoodPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modern_signup);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        initializeViews();
        setupToolbar();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        nameInputLayout = findViewById(R.id.name_input_layout);
        nameEditText = findViewById(R.id.name_edit_text);
        emailInputLayout = findViewById(R.id.email_input_layout);
        emailEditText = findViewById(R.id.email_edit_text);
        phoneInputLayout = findViewById(R.id.phone_input_layout);
        phoneEditText = findViewById(R.id.phone_edit_text);
        passwordInputLayout = findViewById(R.id.password_input_layout);
        passwordEditText = findViewById(R.id.password_edit_text);
        confirmPasswordInputLayout = findViewById(R.id.confirm_password_input_layout);
        confirmPasswordEditText = findViewById(R.id.confirm_password_edit_text);
        termsCheckBox = findViewById(R.id.terms_checkbox);
        signUpButton = findViewById(R.id.sign_up_button);
        loginText = findViewById(R.id.login_text);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Create Account");
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        if (signUpButton != null) {
            signUpButton.setOnClickListener(v -> {
                handleSignUp();
            });
        }
        
        if (loginText != null) {
            loginText.setOnClickListener(v -> {
                // Go back to login screen
                finish();
            });
        }
    }

    private void handleSignUp() {
        String name = nameEditText != null ? nameEditText.getText().toString().trim() : "";
        String email = emailEditText != null ? emailEditText.getText().toString().trim() : "";
        String phone = phoneEditText != null ? phoneEditText.getText().toString().trim() : "";
        String password = passwordEditText != null ? passwordEditText.getText().toString() : "";
        String confirmPassword = confirmPasswordEditText != null ? confirmPasswordEditText.getText().toString() : "";
        
        // Clear previous errors
        clearErrors();
        
        // Validate inputs
        if (!validateInputs(name, email, phone, password, confirmPassword)) {
            return;
        }
        
        // Check terms acceptance
        if (termsCheckBox != null && !termsCheckBox.isChecked()) {
            Toast.makeText(this, "Please accept the Terms & Conditions", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Simulate sign up process
        simulateSignUp(name, email, phone, password);
    }

    private void clearErrors() {
        if (nameInputLayout != null) nameInputLayout.setError(null);
        if (emailInputLayout != null) emailInputLayout.setError(null);
        if (phoneInputLayout != null) phoneInputLayout.setError(null);
        if (passwordInputLayout != null) passwordInputLayout.setError(null);
        if (confirmPasswordInputLayout != null) confirmPasswordInputLayout.setError(null);
    }

    private boolean validateInputs(String name, String email, String phone, String password, String confirmPassword) {
        boolean isValid = true;
        
        // Validate name
        if (TextUtils.isEmpty(name)) {
            if (nameInputLayout != null) {
                nameInputLayout.setError("Name is required");
            }
            isValid = false;
        } else if (name.length() < 2) {
            if (nameInputLayout != null) {
                nameInputLayout.setError("Name must be at least 2 characters");
            }
            isValid = false;
        }
        
        // Validate email
        if (TextUtils.isEmpty(email)) {
            if (emailInputLayout != null) {
                emailInputLayout.setError("Email is required");
            }
            isValid = false;
        } else if (!isValidEmail(email)) {
            if (emailInputLayout != null) {
                emailInputLayout.setError("Please enter a valid email address");
            }
            isValid = false;
        }
        
        // Validate phone
        if (TextUtils.isEmpty(phone)) {
            if (phoneInputLayout != null) {
                phoneInputLayout.setError("Phone number is required");
            }
            isValid = false;
        } else if (phone.length() < 10) {
            if (phoneInputLayout != null) {
                phoneInputLayout.setError("Please enter a valid phone number");
            }
            isValid = false;
        }
        
        // Validate password
        if (TextUtils.isEmpty(password)) {
            if (passwordInputLayout != null) {
                passwordInputLayout.setError("Password is required");
            }
            isValid = false;
        } else if (password.length() < 6) {
            if (passwordInputLayout != null) {
                passwordInputLayout.setError("Password must be at least 6 characters");
            }
            isValid = false;
        }
        
        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            if (confirmPasswordInputLayout != null) {
                confirmPasswordInputLayout.setError("Please confirm your password");
            }
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            if (confirmPasswordInputLayout != null) {
                confirmPasswordInputLayout.setError("Passwords do not match");
            }
            isValid = false;
        }
        
        return isValid;
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void simulateSignUp(String name, String email, String phone, String password) {
        // Show loading state
        if (signUpButton != null) {
            signUpButton.setEnabled(false);
            signUpButton.setText("Creating Account...");
        }
        
        // Simulate network delay
        new android.os.Handler().postDelayed(() -> {
            // Save user data to SharedPreferences (in a real app, you'd use Firebase or backend)
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("user_name", name);
            editor.putString("user_email", email);
            editor.putString("user_phone", phone);
            editor.putBoolean("is_logged_in", true);
            editor.putString("login_type", "email");
            editor.apply();
            
            // Reset button state
            if (signUpButton != null) {
                signUpButton.setEnabled(true);
                signUpButton.setText("Create Account");
            }
            
            // Show success message
            Toast.makeText(this, "Account created successfully! Welcome to Waves Of Food!", Toast.LENGTH_LONG).show();
            
            // Navigate to main activity
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            
        }, 2000); // 2 second delay to simulate network request
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }
}
