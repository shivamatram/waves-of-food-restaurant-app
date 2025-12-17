package com.example.wavesoffood;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class PaymentMethodsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private LinearLayout addCardItem;
    private LinearLayout addPaypalItem;
    private LinearLayout addUpiItem;
    private LinearLayout addNetbankingItem;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "WavesOfFoodPayments";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_methods);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initializeViews();
        setupToolbar();
        setupClickListeners();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        addCardItem = findViewById(R.id.add_card_item);
        addPaypalItem = findViewById(R.id.add_paypal_item);
        addUpiItem = findViewById(R.id.add_upi_item);
        addNetbankingItem = findViewById(R.id.add_netbanking_item);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Payment Methods");
        }
    }
    

    private void setupClickListeners() {
        toolbar.setNavigationOnClickListener(v -> finish());
        
        if (addCardItem != null) {
            addCardItem.setOnClickListener(v -> showAddCardDialog());
        }
        
        if (addPaypalItem != null) {
            addPaypalItem.setOnClickListener(v -> showAddPayPalDialog());
        }
        
        if (addUpiItem != null) {
            addUpiItem.setOnClickListener(v -> showAddUPIDialog());
        }
        
        if (addNetbankingItem != null) {
            addNetbankingItem.setOnClickListener(v -> showAddNetBankingDialog());
        }
    }
    
    
    private void showAddCardDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add Credit/Debit Card");
        builder.setMessage("Enter your card number, expiry date, and CVV");
        
        builder.setPositiveButton("Add Card", (dialog, which) -> {
            Toast.makeText(this, "Card added successfully", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void showAddPayPalDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add PayPal Account");
        builder.setMessage("Link your PayPal account for secure payments");
        
        builder.setPositiveButton("Link PayPal", (dialog, which) -> {
            Toast.makeText(this, "PayPal account linked", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void showAddUPIDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add UPI ID");
        builder.setMessage("Enter your UPI ID (e.g., yourname@paytm)");
        
        builder.setPositiveButton("Add UPI", (dialog, which) -> {
            Toast.makeText(this, "UPI ID added successfully", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
    
    private void showAddNetBankingDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Add Bank Account");
        builder.setMessage("Select your bank for net banking");
        
        String[] banks = {"State Bank of India", "HDFC Bank", "ICICI Bank", "Axis Bank", "Kotak Bank", "Punjab National Bank"};
        
        builder.setItems(banks, (dialog, which) -> {
            Toast.makeText(this, banks[which] + " added successfully", Toast.LENGTH_SHORT).show();
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
