package com.example.wavesoffood;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivityZomatoSimple extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Simple Zomato-style main activity
        Toast.makeText(this, "Welcome to Zomato-style Waves Of Food!", Toast.LENGTH_LONG).show();
        
        // For now, just show a message
        // Later we can add the full Zomato functionality
    }

    @Override
    public void onBackPressed() {
        // Handle back press - exit app with double tap
        super.onBackPressed();
    }
}
