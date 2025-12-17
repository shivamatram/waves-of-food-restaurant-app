package com.example.wavesoffood;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.User;
import com.example.wavesoffood.utils.SessionManager;
import com.example.wavesoffood.utils.DataSeeder;
import com.example.wavesoffood.auth.SocialAuthManager;
import com.google.firebase.FirebaseApp;

public class DemoLoginActivity extends AppCompatActivity {

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button demoLoginButton;
    private Button googleLoginButton;
    private Button facebookLoginButton;
    private SessionManager sessionManager;
    private EnhancedDatabaseManager databaseManager;
    private SocialAuthManager socialAuthManager;
    private boolean isBackPressed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo_login);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);
        
        // Initialize managers
        sessionManager = SessionManager.getInstance(this);
        databaseManager = EnhancedDatabaseManager.getInstance();
        socialAuthManager = new SocialAuthManager(this);
        
        // Initialize database with sample data
        DataSeeder.initializeDatabase();
        
        // Setup social auth callback
        setupSocialAuthCallback();
        
        // Check for existing session
        checkExistingSession();

        // Initialize views (only those that exist in the layout)
        initializeViews();

        // Set up click listeners
        setupClickListeners();

        // Start entrance animations using existing views
        startEntranceAnimations();
        
        // Automatically perform demo login after a short delay
        new Handler().postDelayed(() -> {
            if (!sessionManager.isLoggedIn()) {
                performDemoLogin();
            }
        }, 1500); // 1.5 second delay to show the UI briefly
    }

    private void checkExistingSession() {
        if (sessionManager.isLoggedIn()) {
            sessionManager.attemptAutoLogin(new SessionManager.AutoLoginCallback() {
                @Override
                public void onAutoLoginSuccess(User user) {
                    showSuccessMessage("Welcome back, " + user.getName() + "! 👋");
                    navigateToMainActivity();
                }

                @Override
                public void onAutoLoginFailed(String reason) {
                    // Stay on login screen
                }
            });
        }
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.email_edit_text);
        passwordEditText = findViewById(R.id.password_edit_text);
        loginButton = findViewById(R.id.login_button);
        demoLoginButton = findViewById(R.id.demo_login_button);
        // Social login buttons (if they exist in layout)
        googleLoginButton = findViewById(R.id.google_login_button);
        facebookLoginButton = findViewById(R.id.facebook_login_button);
    }

    private void setupClickListeners() {
        // Regular login button
        if (loginButton != null) {
            loginButton.setOnClickListener(v -> {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    showErrorMessage("Please enter email and password");
                    return;
                }

                performEmailLogin(email, passwordEditText.getText().toString().trim());
            });
        }

        // Demo login button
        if (demoLoginButton != null) {
            demoLoginButton.setOnClickListener(v -> {
                performDemoLogin();
            });
        }

        // Google login button
        if (googleLoginButton != null) {
            googleLoginButton.setOnClickListener(v -> {
                performGoogleLogin();
            });
        }

        // Facebook login button
        if (facebookLoginButton != null) {
            facebookLoginButton.setOnClickListener(v -> {
                performFacebookLogin();
            });
        }
    }

    private void startEntranceAnimations() {
        // Simple fade in animation for the login form
        if (loginButton != null) {
            Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            loginButton.startAnimation(fadeIn);
        }
        
        if (demoLoginButton != null) {
            Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            fadeIn.setStartOffset(200);
            demoLoginButton.startAnimation(fadeIn);
        }
    }

    private void performEmailLogin(String email, String password) {
        showLoadingState(true);
        
        sessionManager.loginWithEmail(email, password, new SessionManager.LoginCallback() {
            @Override
            public void onLoginSuccess(User user) {
                runOnUiThread(() -> {
                    showLoadingState(false);
                    showSuccessMessage("Welcome " + user.getName() + "! 🎉");
                    navigateToMainActivity();
                });
            }

            @Override
            public void onLoginFailed(String error) {
                runOnUiThread(() -> {
                    showLoadingState(false);
                    showErrorMessage(error);
                });
            }
        });
    }
    
    private void performDemoLogin() {
        showLoadingState(true);
        showSuccessMessage("Starting demo login...");
        
        // Add a small delay to show loading state, then proceed
        new Handler().postDelayed(() -> {
            sessionManager.createDemoSession(new SessionManager.DemoLoginCallback() {
                @Override
                public void onDemoLoginSuccess(User user) {
                    runOnUiThread(() -> {
                        showLoadingState(false);
                        showSuccessMessage("Demo Login Successful! 🚀");
                        // Add small delay before navigation to show success message
                        new Handler().postDelayed(() -> {
                            navigateToMainActivity();
                        }, 1000);
                    });
                }

                @Override
                public void onDemoLoginFailed(String error) {
                    runOnUiThread(() -> {
                        showLoadingState(false);
                        showErrorMessage("Demo login failed: " + error);
                    });
                }
            });
        }, 500); // 500ms delay to show loading state
    }
    
    private void setupSocialAuthCallback() {
        socialAuthManager.setAuthCallback(new SocialAuthManager.SocialAuthCallback() {
            @Override
            public void onAuthSuccess(User user) {
                runOnUiThread(() -> {
                    showLoadingState(false);
                    
                    // Save user session
                    sessionManager.saveUserSession(user);
                    
                    showSuccessMessage("Welcome " + user.getName() + "! 🎉");
                    
                    // Navigate to main activity
                    new Handler().postDelayed(() -> {
                        navigateToMainActivity();
                    }, 1000);
                });
            }

            @Override
            public void onAuthError(String error) {
                runOnUiThread(() -> {
                    showLoadingState(false);
                    showErrorMessage("Login failed: " + error);
                });
            }
        });
    }
    
    private void performGoogleLogin() {
        showLoadingState(true);
        showSuccessMessage("Starting Google Sign-In...");
        socialAuthManager.signInWithGoogle();
    }
    
    private void performFacebookLogin() {
        showLoadingState(true);
        showSuccessMessage("Starting Facebook Login...");
        socialAuthManager.signInWithFacebook();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        // Handle social login results
        if (socialAuthManager != null) {
            socialAuthManager.handleActivityResult(requestCode, resultCode, data);
        }
    }


    private void showLoadingState(boolean isLoading) {
        if (loginButton != null) {
            loginButton.setEnabled(!isLoading);
            loginButton.setText(isLoading ? "Logging in..." : "Login");
        }
        
        if (demoLoginButton != null) {
            demoLoginButton.setEnabled(!isLoading);
            demoLoginButton.setText(isLoading ? "🚀 Logging in..." : "🚀 Demo Login");
        }
        
        if (googleLoginButton != null) {
            googleLoginButton.setEnabled(!isLoading);
        }
        
        if (facebookLoginButton != null) {
            facebookLoginButton.setEnabled(!isLoading);
        }
    }


    private void showSuccessMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showErrorMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Close login activity
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
    }

    @Override
    public void onBackPressed() {
        if (isBackPressed) {
            // Exit app if back pressed twice
            super.onBackPressed();
            finishAffinity(); // Close all activities and exit app
        } else {
            // Show exit confirmation
            isBackPressed = true;
            Toast.makeText(this, "Press back again to exit app", Toast.LENGTH_SHORT).show();
            
            // Reset back pressed flag after 2 seconds
            new Handler().postDelayed(() -> isBackPressed = false, 2000);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up social auth manager if needed
        if (socialAuthManager != null) {
            socialAuthManager.signOut();
        }
    }
}
