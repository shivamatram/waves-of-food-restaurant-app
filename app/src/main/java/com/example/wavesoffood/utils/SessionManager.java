package com.example.wavesoffood.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.wavesoffood.database.EnhancedDatabaseManager;
import com.example.wavesoffood.models.User;
import com.example.wavesoffood.services.CartService;

public class SessionManager {
    private static final String TAG = "SessionManager";
    private static final String PREF_NAME = "user_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_PHONE = "user_phone";
    private static final String KEY_USER_ADDRESS = "user_address";
    private static final String KEY_USER_CITY = "user_city";
    private static final String KEY_LOGIN_TYPE = "login_type";
    private static final String KEY_LAST_LOGIN = "last_login";

    private static SessionManager instance;
    private Context context;
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private EnhancedDatabaseManager dbManager;

    private SessionManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.editor = prefs.edit();
        this.dbManager = EnhancedDatabaseManager.getInstance();
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    // ==================== LOGIN MANAGEMENT ====================
    
    public void createLoginSession(User user) {
        if (user == null) {
            Log.e(TAG, "Cannot create session with null user");
            return;
        }

        // Save user data to SharedPreferences
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_ID, user.getUserId());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_NAME, user.getName());
        editor.putString(KEY_USER_PHONE, user.getPhone());
        editor.putString(KEY_USER_ADDRESS, user.getAddress());
        editor.putString(KEY_USER_CITY, user.getCity());
        editor.putString(KEY_LOGIN_TYPE, user.getLoginType());
        editor.putLong(KEY_LAST_LOGIN, System.currentTimeMillis());
        editor.apply();

        // Update user's last login in Firebase
        user.setLastLoginDate(System.currentTimeMillis());
        dbManager.saveUser(user, new EnhancedDatabaseManager.DatabaseCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, "User session updated in Firebase");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to update user session in Firebase: " + error);
            }
        });

        // Sync cart with user
        CartService.getInstance(context).syncCartWithUser(user.getUserId());

        Log.d(TAG, "Login session created for user: " + user.getEmail());
    }
    
    public void saveUserSession(User user) {
        // This is an alias for createLoginSession to maintain compatibility
        createLoginSession(user);
    }

    public void logout() {
        // Clear cart
        CartService.getInstance(context).clearCart();
        
        // Clear session data
        editor.clear();
        editor.apply();

        Log.d(TAG, "User logged out and session cleared");
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // ==================== USER DATA RETRIEVAL ====================
    
    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "User");
    }

    public String getUserPhone() {
        return prefs.getString(KEY_USER_PHONE, null);
    }

    public String getUserAddress() {
        return prefs.getString(KEY_USER_ADDRESS, null);
    }

    public String getUserCity() {
        return prefs.getString(KEY_USER_CITY, null);
    }

    public String getLoginType() {
        return prefs.getString(KEY_LOGIN_TYPE, "email");
    }

    public long getLastLoginTime() {
        return prefs.getLong(KEY_LAST_LOGIN, 0);
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setUserId(getUserId());
        user.setEmail(getUserEmail());
        user.setName(getUserName());
        user.setPhone(getUserPhone());
        user.setAddress(getUserAddress());
        user.setCity(getUserCity());
        user.setLoginType(getLoginType());
        user.setLastLoginDate(getLastLoginTime());
        user.setActive(true);

        return user;
    }

    // ==================== USER DATA UPDATE ====================
    
    public void updateUserName(String name) {
        editor.putString(KEY_USER_NAME, name);
        editor.apply();
        updateUserInFirebase();
    }

    public void updateUserPhone(String phone) {
        editor.putString(KEY_USER_PHONE, phone);
        editor.apply();
        updateUserInFirebase();
    }

    public void updateUserAddress(String address) {
        editor.putString(KEY_USER_ADDRESS, address);
        editor.apply();
        updateUserInFirebase();
    }

    public void updateUserCity(String city) {
        editor.putString(KEY_USER_CITY, city);
        editor.apply();
        updateUserInFirebase();
    }

    private void updateUserInFirebase() {
        User currentUser = getCurrentUser();
        if (currentUser != null) {
            dbManager.saveUser(currentUser, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "User data updated in Firebase");
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Failed to update user data in Firebase: " + error);
                }
            });
        }
    }

    // ==================== SESSION VALIDATION ====================
    
    public void validateSession(SessionValidationCallback callback) {
        if (!isLoggedIn()) {
            if (callback != null) callback.onSessionInvalid();
            return;
        }

        String userId = getUserId();
        if (userId == null) {
            if (callback != null) callback.onSessionInvalid();
            return;
        }

        // Validate user exists in Firebase
        dbManager.getUser(userId, new EnhancedDatabaseManager.UserCallback() {
            @Override
            public void onUserLoaded(User user) {
                if (user != null && user.isActive()) {
                    // Update local session with latest data
                    createLoginSession(user);
                    if (callback != null) callback.onSessionValid(user);
                } else {
                    // User not found or inactive, clear session
                    logout();
                    if (callback != null) callback.onSessionInvalid();
                }
            }

            @Override
            public void onUserNotFound() {
                // User not found, clear session
                logout();
                if (callback != null) callback.onSessionInvalid();
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Session validation error: " + error);
                // On error, assume session is still valid but log the issue
                if (callback != null) callback.onSessionValid(getCurrentUser());
            }
        });
    }

    // ==================== AUTO LOGIN ====================
    
    public void attemptAutoLogin(AutoLoginCallback callback) {
        if (!isLoggedIn()) {
            if (callback != null) callback.onAutoLoginFailed("No saved session");
            return;
        }

        validateSession(new SessionValidationCallback() {
            @Override
            public void onSessionValid(User user) {
                Log.d(TAG, "Auto login successful for user: " + user.getEmail());
                if (callback != null) callback.onAutoLoginSuccess(user);
            }

            @Override
            public void onSessionInvalid() {
                Log.d(TAG, "Auto login failed - session invalid");
                if (callback != null) callback.onAutoLoginFailed("Session expired");
            }
        });
    }

    // ==================== DEMO LOGIN ====================
    
    public void createDemoSession(DemoLoginCallback callback) {
        // Create demo user
        User demoUser = new User();
        demoUser.setUserId("demo_user_" + System.currentTimeMillis());
        demoUser.setEmail("demo@wavesoffood.com");
        demoUser.setName("Demo User");
        demoUser.setPhone("+91 9999999999");
        demoUser.setAddress("Demo Address, Mumbai");
        demoUser.setCity("Mumbai");
        demoUser.setLoginType("demo");
        demoUser.setRegistrationDate(System.currentTimeMillis());
        demoUser.setLastLoginDate(System.currentTimeMillis());
        demoUser.setActive(true);

        // For demo login, create session immediately without Firebase dependency
        // This ensures demo login works even without proper Firebase configuration
        createLoginSession(demoUser);
        Log.d(TAG, "Demo session created successfully (offline mode)");
        
        // Try to save to Firebase in background, but don't wait for it
        try {
            dbManager.saveUser(demoUser, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "Demo user saved to Firebase successfully");
                }

                @Override
                public void onError(String error) {
                    Log.w(TAG, "Failed to save demo user to Firebase (continuing offline): " + error);
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "Firebase not available, continuing with offline demo session: " + e.getMessage());
        }
        
        // Always call success callback immediately for demo login
        if (callback != null) callback.onDemoLoginSuccess(demoUser);
    }

    // ==================== LOGIN WITH EMAIL ====================
    
    public void loginWithEmail(String email, String password, LoginCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            if (callback != null) callback.onLoginFailed("Email is required");
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            if (callback != null) callback.onLoginFailed("Password is required");
            return;
        }

        // For demo purposes, accept any email/password combination
        // In a real app, you would validate credentials
        
        try {
            // Check if user exists
            dbManager.getUserByEmail(email, new EnhancedDatabaseManager.UserCallback() {
                @Override
                public void onUserLoaded(User user) {
                    // User exists, log them in
                    createLoginSession(user);
                    Log.d(TAG, "Login successful for existing user: " + email);
                    if (callback != null) callback.onLoginSuccess(user);
                }

                @Override
                public void onUserNotFound() {
                    // Create new user
                    createNewUserAndLogin(email, callback);
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Login error, creating new user offline: " + error);
                    // If Firebase fails, create user offline
                    createNewUserAndLogin(email, callback);
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "Firebase not available, creating user offline: " + e.getMessage());
            // If Firebase is not available, create user offline
            createNewUserAndLogin(email, callback);
        }
    }
    
    private void createNewUserAndLogin(String email, LoginCallback callback) {
        // Create new user
        User newUser = new User();
        newUser.setUserId("user_" + System.currentTimeMillis());
        newUser.setEmail(email);
        newUser.setName(extractNameFromEmail(email));
        newUser.setLoginType("email");
        newUser.setRegistrationDate(System.currentTimeMillis());
        newUser.setLastLoginDate(System.currentTimeMillis());
        newUser.setActive(true);

        // Create session immediately (offline mode)
        createLoginSession(newUser);
        Log.d(TAG, "New user created and logged in (offline mode): " + email);
        
        // Try to save to Firebase in background
        try {
            dbManager.saveUser(newUser, new EnhancedDatabaseManager.DatabaseCallback() {
                @Override
                public void onSuccess(String message) {
                    Log.d(TAG, "User saved to Firebase successfully");
                }

                @Override
                public void onError(String error) {
                    Log.w(TAG, "Failed to save user to Firebase (continuing offline): " + error);
                }
            });
        } catch (Exception e) {
            Log.w(TAG, "Firebase not available for user save: " + e.getMessage());
        }
        
        // Always call success callback
        if (callback != null) callback.onLoginSuccess(newUser);
    }

    private String extractNameFromEmail(String email) {
        if (email != null && email.contains("@")) {
            String username = email.substring(0, email.indexOf("@"));
            // Capitalize first letter and replace dots/underscores with spaces
            return username.substring(0, 1).toUpperCase() + 
                   username.substring(1).replace(".", " ").replace("_", " ");
        }
        return "User";
    }

    // ==================== UTILITY METHODS ====================
    
    public boolean isDemoUser() {
        return "demo".equals(getLoginType());
    }

    public String getDisplayName() {
        String name = getUserName();
        return (name != null && !name.trim().isEmpty()) ? name : "User";
    }

    public String getInitials() {
        String name = getDisplayName();
        if (name.length() >= 2) {
            String[] parts = name.split(" ");
            if (parts.length >= 2) {
                return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
            } else {
                return name.substring(0, 2).toUpperCase();
            }
        }
        return "U";
    }

    // ==================== CALLBACK INTERFACES ====================
    
    public interface SessionValidationCallback {
        void onSessionValid(User user);
        void onSessionInvalid();
    }

    public interface AutoLoginCallback {
        void onAutoLoginSuccess(User user);
        void onAutoLoginFailed(String reason);
    }

    public interface DemoLoginCallback {
        void onDemoLoginSuccess(User user);
        void onDemoLoginFailed(String error);
    }

    public interface LoginCallback {
        void onLoginSuccess(User user);
        void onLoginFailed(String error);
    }
}
