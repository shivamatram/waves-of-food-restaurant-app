package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wavesoffood.auth.SocialAuthManager;
import com.example.wavesoffood.database.DatabaseManager;
import com.example.wavesoffood.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseApp;

public class ModernLoginActivity extends AppCompatActivity {

    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputLayout emailInputLayout;
    private TextInputLayout passwordInputLayout;
    private MaterialButton loginButton;
    private MaterialButton googleLoginButton;
    private MaterialButton facebookLoginButton;
    private MaterialButton biometricLoginButton;
    private MaterialButton phoneLoginButton;
    private MaterialCheckBox rememberMeCheckbox;
    private View loadingOverlay;
    
    private SharedPreferences preferences;
    private DatabaseManager databaseManager;
    private SocialAuthManager socialAuthManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modern_login);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        
        // Initialize components
        preferences = getSharedPreferences("WavesOfFoodPrefs", MODE_PRIVATE);
        databaseManager = DatabaseManager.getInstance();
        socialAuthManager = new SocialAuthManager(this);
        
        initializeViews();
        setupClickListeners();
        setupSocialAuthCallback();
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.email_edit_text);
        passwordEditText = findViewById(R.id.password_edit_text);
        emailInputLayout = findViewById(R.id.email_input_layout);
        passwordInputLayout = findViewById(R.id.password_input_layout);
        loginButton = findViewById(R.id.login_button);
        googleLoginButton = findViewById(R.id.google_login_button);
        facebookLoginButton = findViewById(R.id.facebook_login_button);
        biometricLoginButton = findViewById(R.id.biometric_login_button);
        phoneLoginButton = findViewById(R.id.phone_login_button);
        rememberMeCheckbox = findViewById(R.id.remember_me_checkbox);
        loadingOverlay = findViewById(R.id.loading_overlay);
    }

    private void setupClickListeners() {
        // Email/Password Login
        loginButton.setOnClickListener(v -> performEmailLogin());
        
        // Social Login
        googleLoginButton.setOnClickListener(v -> {
            showLoading(true);
            socialAuthManager.signInWithGoogle();
        });
        
        facebookLoginButton.setOnClickListener(v -> {
            showLoading(true);
            socialAuthManager.signInWithFacebook();
        });
        
        // Other login methods
        biometricLoginButton.setOnClickListener(v -> {
            Toast.makeText(this, "Biometric login coming soon!", Toast.LENGTH_SHORT).show();
        });
        
        phoneLoginButton.setOnClickListener(v -> {
            Toast.makeText(this, "Phone login coming soon!", Toast.LENGTH_SHORT).show();
        });
        
        // Navigation
        findViewById(R.id.forgot_password_text).setOnClickListener(v -> {
            Intent intent = new Intent(this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
        
        findViewById(R.id.sign_up_text).setOnClickListener(v -> {
            Intent intent = new Intent(this, ModernSignupActivity.class);
            startActivity(intent);
        });
        
        findViewById(R.id.terms_text).setOnClickListener(v -> {
            Toast.makeText(this, "Terms of Service", Toast.LENGTH_SHORT).show();
        });
        
        findViewById(R.id.privacy_text).setOnClickListener(v -> {
            Toast.makeText(this, "Privacy Policy", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSocialAuthCallback() {
        socialAuthManager.setAuthCallback(new SocialAuthManager.SocialAuthCallback() {
            @Override
            public void onAuthSuccess(User user) {
                runOnUiThread(() -> {
                    saveUserSession(user);
                    showLoading(false);
                    Toast.makeText(ModernLoginActivity.this, "Welcome " + user.getName() + "! 🎉", Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                });
            }

            @Override
            public void onAuthError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(ModernLoginActivity.this, "Login failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void performEmailLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        // Clear previous errors
        emailInputLayout.setError(null);
        passwordInputLayout.setError(null);

        // Validate inputs
        if (TextUtils.isEmpty(email)) {
            emailInputLayout.setError("Email is required");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.setError("Please enter a valid email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordInputLayout.setError("Password is required");
            return;
        }

        if (password.length() < 6) {
            passwordInputLayout.setError("Password must be at least 6 characters");
            return;
        }

        showLoading(true);
        authenticateUser(email, password);
    }

    private void authenticateUser(String email, String password) {
        databaseManager.getUserByEmail(email, new DatabaseManager.UserCallback() {
            @Override
            public void onUserLoaded(User user) {
                runOnUiThread(() -> {
                    // Update last login
                    databaseManager.updateUserLastLogin(user.getUserId());
                    
                    saveUserSession(user);
                    showLoading(false);
                    Toast.makeText(ModernLoginActivity.this, "Welcome back! 👋", Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                });
            }

            @Override
            public void onUserNotFound() {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(ModernLoginActivity.this, "Account not found. Please sign up first.", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    showLoading(false);
                    Toast.makeText(ModernLoginActivity.this, "Login failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void saveUserSession(User user) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("userId", user.getUserId());
        editor.putString("userEmail", user.getEmail());
        editor.putString("userName", user.getName());
        editor.putString("loginType", user.getLoginType());
        editor.putBoolean("rememberMe", rememberMeCheckbox.isChecked());
        editor.apply();
    }

    private void showLoading(boolean show) {
        loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!show);
        googleLoginButton.setEnabled(!show);
        facebookLoginButton.setEnabled(!show);
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        socialAuthManager.handleActivityResult(requestCode, resultCode, data);
        showLoading(false);
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, SplashActivity.class);
        startActivity(intent);
        finish();
    }
}
