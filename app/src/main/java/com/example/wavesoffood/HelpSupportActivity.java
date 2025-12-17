package com.example.wavesoffood;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;

public class HelpSupportActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private CollapsingToolbarLayout collapsingToolbar;
    private LinearLayout callSupportLayout;
    private LinearLayout liveChatLayout;
    private LinearLayout faqOrderIssues;
    private LinearLayout faqPaymentIssues;
    private LinearLayout faqAccountIssues;
    private MaterialButton submitFeedbackButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        initializeViews();
        setupToolbar();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        callSupportLayout = findViewById(R.id.call_support_layout);
        liveChatLayout = findViewById(R.id.live_chat_layout);
        faqOrderIssues = findViewById(R.id.faq_order_issues);
        faqPaymentIssues = findViewById(R.id.faq_payment_issues);
        faqAccountIssues = findViewById(R.id.faq_account_issues);
        submitFeedbackButton = findViewById(R.id.submit_feedback_button);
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
        // Call Support
        if (callSupportLayout != null) {
            callSupportLayout.setOnClickListener(v -> {
                makePhoneCall();
            });
        }
        
        // Live Chat
        if (liveChatLayout != null) {
            liveChatLayout.setOnClickListener(v -> {
                startLiveChat();
            });
        }
        
        // FAQ - Order Issues
        if (faqOrderIssues != null) {
            faqOrderIssues.setOnClickListener(v -> {
                showOrderIssuesFAQ();
            });
        }
        
        // FAQ - Payment Issues
        if (faqPaymentIssues != null) {
            faqPaymentIssues.setOnClickListener(v -> {
                showPaymentIssuesFAQ();
            });
        }
        
        // FAQ - Account Issues
        if (faqAccountIssues != null) {
            faqAccountIssues.setOnClickListener(v -> {
                showAccountIssuesFAQ();
            });
        }
        
        // Submit Feedback
        if (submitFeedbackButton != null) {
            submitFeedbackButton.setOnClickListener(v -> {
                submitFeedback();
            });
        }
    }

    private void makePhoneCall() {
        try {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:+18009283366")); // +1-800-WAVES-FOOD
            startActivity(callIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to make phone call", Toast.LENGTH_SHORT).show();
        }
    }

    private void startLiveChat() {
        // In a real app, this would open a chat interface or third-party chat service
        Toast.makeText(this, "Live Chat - Coming Soon!\nFor now, please call our support number.", Toast.LENGTH_LONG).show();
        
        // Placeholder: You could integrate with services like:
        // - Intercom
        // - Zendesk Chat
        // - Firebase Chat
        // - Custom chat implementation
    }

    private void showOrderIssuesFAQ() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Order Issues - FAQ");
        
        String faqContent = "Common Order Issues:\n\n" +
                "• Order not delivered on time?\n" +
                "  - Check order status in 'My Orders'\n" +
                "  - Contact delivery partner\n" +
                "  - Call our support for assistance\n\n" +
                "• Wrong items delivered?\n" +
                "  - Report issue immediately\n" +
                "  - We'll arrange replacement or refund\n\n" +
                "• Food quality issues?\n" +
                "  - Take photos of the issue\n" +
                "  - Contact support within 30 minutes\n" +
                "  - Full refund or replacement guaranteed\n\n" +
                "• Want to cancel order?\n" +
                "  - Cancel within 2 minutes of placing\n" +
                "  - After preparation starts, cancellation may not be possible";
        
        builder.setMessage(faqContent);
        builder.setPositiveButton("Contact Support", (dialog, which) -> makePhoneCall());
        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void showPaymentIssuesFAQ() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Payment Issues - FAQ");
        
        String faqContent = "Common Payment Issues:\n\n" +
                "• Payment failed but money deducted?\n" +
                "  - Amount will be refunded within 3-5 business days\n" +
                "  - Check your bank statement\n" +
                "  - Contact support if not refunded\n\n" +
                "• Wallet balance not updated?\n" +
                "  - Refresh the app\n" +
                "  - Check transaction history\n" +
                "  - Contact support for manual update\n\n" +
                "• Refund not received?\n" +
                "  - Refunds take 3-7 business days\n" +
                "  - Check original payment method\n" +
                "  - Contact bank if delayed\n\n" +
                "• Promo code not working?\n" +
                "  - Check code validity and terms\n" +
                "  - Ensure minimum order value\n" +
                "  - One promo per order limit";
        
        builder.setMessage(faqContent);
        builder.setPositiveButton("Contact Support", (dialog, which) -> makePhoneCall());
        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void showAccountIssuesFAQ() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Account Issues - FAQ");
        
        String faqContent = "Common Account Issues:\n\n" +
                "• Forgot password?\n" +
                "  - Use 'Forgot Password' on login screen\n" +
                "  - Check email for reset link\n" +
                "  - Create new strong password\n\n" +
                "• Can't login with social accounts?\n" +
                "  - Check internet connection\n" +
                "  - Update app to latest version\n" +
                "  - Try alternative login method\n\n" +
                "• Want to update profile info?\n" +
                "  - Go to Profile > Edit Profile\n" +
                "  - Update details and save\n" +
                "  - Verify phone/email if required\n\n" +
                "• Account security concerns?\n" +
                "  - Change password immediately\n" +
                "  - Enable two-factor authentication\n" +
                "  - Contact support for assistance";
        
        builder.setMessage(faqContent);
        builder.setPositiveButton("Contact Support", (dialog, which) -> makePhoneCall());
        builder.setNegativeButton("Close", null);
        builder.show();
    }

    private void submitFeedback() {
        // In a real app, this would open a feedback form or activity
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Submit Feedback");
        builder.setMessage("We value your feedback! Please choose how you'd like to share your thoughts:");
        
        builder.setPositiveButton("Email Feedback", (dialog, which) -> {
            sendEmailFeedback();
        });
        
        builder.setNeutralButton("Rate App", (dialog, which) -> {
            rateApp();
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void sendEmailFeedback() {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:support@wavesoffood.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Feedback for Waves Of Food App");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Dear Waves Of Food Team,\n\nI would like to share my feedback:\n\n");
            
            startActivity(Intent.createChooser(emailIntent, "Send Feedback"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found. Please contact support directly.", Toast.LENGTH_SHORT).show();
        }
    }

    private void rateApp() {
        try {
            // In a real app, this would open the Play Store rating page
            Intent rateIntent = new Intent(Intent.ACTION_VIEW);
            rateIntent.setData(Uri.parse("market://details?id=" + getPackageName()));
            startActivity(rateIntent);
        } catch (Exception e) {
            // Fallback to web browser if Play Store not available
            try {
                Intent webIntent = new Intent(Intent.ACTION_VIEW);
                webIntent.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
                startActivity(webIntent);
            } catch (Exception ex) {
                Toast.makeText(this, "Unable to open app store", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
