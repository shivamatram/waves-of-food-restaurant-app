package com.example.wavesoffood;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.appbar.CollapsingToolbarLayout;

public class AboutActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private CollapsingToolbarLayout collapsingToolbar;
    private TextView appVersionText;
    private LinearLayout facebookLink;
    private LinearLayout instagramLink;
    private LinearLayout twitterLink;
    private LinearLayout privacyPolicyLink;
    private LinearLayout termsOfServiceLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        initializeViews();
        setupToolbar();
        setupClickListeners();
        loadAppInfo();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        appVersionText = findViewById(R.id.app_version_text);
        // Set non-existent views to null to avoid compilation errors
        facebookLink = null;
        instagramLink = null;
        twitterLink = null;
        privacyPolicyLink = null;
        termsOfServiceLink = null;
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        // Facebook Link
        if (facebookLink != null) {
            facebookLink.setOnClickListener(v -> {
                openSocialMedia("facebook", "https://www.facebook.com/wavesoffood");
            });
        }
        
        // Instagram Link
        if (instagramLink != null) {
            instagramLink.setOnClickListener(v -> {
                openSocialMedia("instagram", "https://www.instagram.com/wavesoffood");
            });
        }
        
        // Twitter Link
        if (twitterLink != null) {
            twitterLink.setOnClickListener(v -> {
                openSocialMedia("twitter", "https://www.twitter.com/wavesoffood");
            });
        }
        
        // Privacy Policy Link
        if (privacyPolicyLink != null) {
            privacyPolicyLink.setOnClickListener(v -> {
                openPrivacyPolicy();
            });
        }
        
        // Terms of Service Link
        if (termsOfServiceLink != null) {
            termsOfServiceLink.setOnClickListener(v -> {
                openTermsOfService();
            });
        }
    }

    private void loadAppInfo() {
        // Set app version
        if (appVersionText != null) {
            try {
                String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                appVersionText.setText("Version " + versionName);
            } catch (Exception e) {
                appVersionText.setText("Version 1.0.0");
            }
        }
    }

    private void openSocialMedia(String platform, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open " + platform + ". Please check if you have a web browser installed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void openPrivacyPolicy() {
        // In a real app, this would open the actual privacy policy
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Privacy Policy");
        
        String privacyContent = "Privacy Policy - Waves Of Food\n\n" +
                "Last updated: December 2024\n\n" +
                "We respect your privacy and are committed to protecting your personal data. This privacy policy explains how we collect, use, and safeguard your information when you use our app.\n\n" +
                "Information We Collect:\n" +
                "• Personal information (name, email, phone number)\n" +
                "• Location data for delivery purposes\n" +
                "• Order history and preferences\n" +
                "• Payment information (securely processed)\n\n" +
                "How We Use Your Information:\n" +
                "• To process and deliver your orders\n" +
                "• To improve our services\n" +
                "• To send important updates\n" +
                "• To provide customer support\n\n" +
                "Data Security:\n" +
                "We implement industry-standard security measures to protect your personal information.\n\n" +
                "Contact Us:\n" +
                "If you have questions about this privacy policy, please contact us at privacy@wavesoffood.com";
        
        builder.setMessage(privacyContent);
        builder.setPositiveButton("I Understand", null);
        builder.setNeutralButton("Contact Us", (dialog, which) -> {
            sendPrivacyEmail();
        });
        builder.show();
    }

    private void openTermsOfService() {
        // In a real app, this would open the actual terms of service
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Terms of Service");
        
        String termsContent = "Terms of Service - Waves Of Food\n\n" +
                "Last updated: December 2024\n\n" +
                "Welcome to Waves Of Food! These terms govern your use of our food delivery service.\n\n" +
                "Acceptance of Terms:\n" +
                "By using our app, you agree to these terms and conditions.\n\n" +
                "Service Description:\n" +
                "Waves Of Food provides a platform connecting users with local restaurants for food delivery and pickup services.\n\n" +
                "User Responsibilities:\n" +
                "• Provide accurate information\n" +
                "• Use the service lawfully\n" +
                "• Pay for orders promptly\n" +
                "• Treat delivery personnel respectfully\n\n" +
                "Order Policy:\n" +
                "• Orders are subject to restaurant availability\n" +
                "• Delivery times are estimates\n" +
                "• Cancellation policy varies by restaurant\n\n" +
                "Payment Terms:\n" +
                "• Payment is due at time of order\n" +
                "• Refunds processed according to our refund policy\n\n" +
                "Limitation of Liability:\n" +
                "Waves Of Food is not liable for issues with food quality or restaurant service.\n\n" +
                "Contact Us:\n" +
                "For questions about these terms, contact legal@wavesoffood.com";
        
        builder.setMessage(termsContent);
        builder.setPositiveButton("I Agree", null);
        builder.setNeutralButton("Contact Us", (dialog, which) -> {
            sendLegalEmail();
        });
        builder.show();
    }

    private void sendPrivacyEmail() {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:privacy@wavesoffood.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Privacy Policy Inquiry - Waves Of Food");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Dear Privacy Team,\n\nI have a question regarding your privacy policy:\n\n");
            
            startActivity(Intent.createChooser(emailIntent, "Send Privacy Inquiry"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found. Please contact privacy@wavesoffood.com directly.", Toast.LENGTH_LONG).show();
        }
    }

    private void sendLegalEmail() {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:legal@wavesoffood.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Terms of Service Inquiry - Waves Of Food");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Dear Legal Team,\n\nI have a question regarding your terms of service:\n\n");
            
            startActivity(Intent.createChooser(emailIntent, "Send Legal Inquiry"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found. Please contact legal@wavesoffood.com directly.", Toast.LENGTH_LONG).show();
        }
    }
}
