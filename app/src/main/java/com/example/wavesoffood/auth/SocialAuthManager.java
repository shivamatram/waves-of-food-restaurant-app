package com.example.wavesoffood.auth;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.wavesoffood.database.DatabaseManager;
import com.example.wavesoffood.models.User;
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.GraphRequest;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FacebookAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import org.json.JSONException;

import java.util.Arrays;

public class SocialAuthManager {
    private static final String TAG = "SocialAuthManager";
    private static final int RC_SIGN_IN = 9001;
    
    private Activity activity;
    private FirebaseAuth firebaseAuth;
    private GoogleSignInClient googleSignInClient;
    private CallbackManager facebookCallbackManager;
    private DatabaseManager databaseManager;
    private SocialAuthCallback authCallback;

    public SocialAuthManager(Activity activity) {
        this.activity = activity;
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.databaseManager = DatabaseManager.getInstance();
        
        setupGoogleSignIn();
        setupFacebookLogin();
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("123456789012-abcdefghijklmnopqrstuvwxyz123456.apps.googleusercontent.com") // Replace with your web client ID
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(activity, gso);
    }

    private void setupFacebookLogin() {
        // Facebook login temporarily disabled due to invalid app configuration
        // To enable Facebook login:
        // 1. Create a Facebook App at https://developers.facebook.com/
        // 2. Get your real App ID and Client Token
        // 3. Update strings.xml with real values
        // 4. Uncomment the code below
        
        /*
        facebookCallbackManager = CallbackManager.Factory.create();
        
        LoginManager.getInstance().registerCallback(facebookCallbackManager,
                new FacebookCallback<LoginResult>() {
                    @Override
                    public void onSuccess(LoginResult loginResult) {
                        Log.d(TAG, "Facebook login success");
                        handleFacebookAccessToken(loginResult.getAccessToken());
                    }

                    @Override
                    public void onCancel() {
                        Log.d(TAG, "Facebook login cancelled");
                        if (authCallback != null) {
                            authCallback.onAuthError("Facebook login cancelled");
                        }
                    }

                    @Override
                    public void onError(FacebookException exception) {
                        Log.e(TAG, "Facebook login error", exception);
                        if (authCallback != null) {
                            authCallback.onAuthError("Facebook login failed: " + exception.getMessage());
                        }
                    }
                });
        */
        
        Log.i(TAG, "Facebook login is disabled - invalid app configuration");
    }

    public void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        activity.startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    public void signInWithFacebook() {
        // Facebook login is disabled due to invalid app configuration
        Log.w(TAG, "Facebook login attempted but is disabled - invalid app configuration");
        if (authCallback != null) {
            authCallback.onAuthError("Facebook login is currently unavailable. Please use Google login or demo login instead.");
        }
    }

    public void handleActivityResult(int requestCode, int resultCode, Intent data) {
        // Handle Google Sign-In result
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Log.d(TAG, "Google sign in success: " + account.getId());
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Log.w(TAG, "Google sign in failed", e);
                if (authCallback != null) {
                    authCallback.onAuthError("Google sign in failed: " + e.getMessage());
                }
            }
        }
        
        // Handle Facebook result - disabled due to invalid app configuration
        // facebookCallbackManager.onActivityResult(requestCode, resultCode, data);
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(activity, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firebase auth with Google success");
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            createUserFromFirebaseUser(user, "google");
                        }
                    } else {
                        Log.w(TAG, "Firebase auth with Google failed", task.getException());
                        if (authCallback != null) {
                            authCallback.onAuthError("Authentication failed");
                        }
                    }
                });
    }

    private void handleFacebookAccessToken(AccessToken token) {
        Log.d(TAG, "handleFacebookAccessToken:" + token);

        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(activity, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firebase auth with Facebook success");
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            // Get additional Facebook profile info
                            getFacebookUserInfo(token, user);
                        }
                    } else {
                        Log.w(TAG, "Firebase auth with Facebook failed", task.getException());
                        if (authCallback != null) {
                            authCallback.onAuthError("Authentication failed");
                        }
                    }
                });
    }

    private void getFacebookUserInfo(AccessToken token, FirebaseUser firebaseUser) {
        GraphRequest request = GraphRequest.newMeRequest(token, (object, response) -> {
            try {
                String name = object.getString("name");
                String email = object.getString("email");
                
                User user = new User(firebaseUser.getUid(), email, name, "facebook");
                user.setProfileImage(firebaseUser.getPhotoUrl() != null ? 
                    firebaseUser.getPhotoUrl().toString() : "");
                
                saveUserToDatabase(user);
                
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing Facebook user data", e);
                // Fallback to Firebase user data
                createUserFromFirebaseUser(firebaseUser, "facebook");
            }
        });
        
        request.executeAsync();
    }

    private void createUserFromFirebaseUser(FirebaseUser firebaseUser, String loginType) {
        String userId = firebaseUser.getUid();
        String email = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "";
        String name = firebaseUser.getDisplayName() != null ? firebaseUser.getDisplayName() : "User";
        
        User user = new User(userId, email, name, loginType);
        user.setProfileImage(firebaseUser.getPhotoUrl() != null ? 
            firebaseUser.getPhotoUrl().toString() : "");
        
        saveUserToDatabase(user);
    }

    private void saveUserToDatabase(User user) {
        databaseManager.saveUser(user, new DatabaseManager.DatabaseCallback() {
            @Override
            public void onSuccess(String message) {
                Log.d(TAG, "User saved to database successfully");
                if (authCallback != null) {
                    authCallback.onAuthSuccess(user);
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Failed to save user to database: " + error);
                if (authCallback != null) {
                    authCallback.onAuthError("Failed to save user data: " + error);
                }
            }
        });
    }

    public void signOut() {
        // Sign out from Firebase
        firebaseAuth.signOut();
        
        // Sign out from Google
        googleSignInClient.signOut();
        
        // Sign out from Facebook - disabled due to invalid app configuration
        // LoginManager.getInstance().logOut();
    }

    public void setAuthCallback(SocialAuthCallback callback) {
        this.authCallback = callback;
    }

    public interface SocialAuthCallback {
        void onAuthSuccess(User user);
        void onAuthError(String error);
    }
}
