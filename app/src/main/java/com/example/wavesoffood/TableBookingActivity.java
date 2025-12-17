package com.example.wavesoffood;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;

public class TableBookingActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private AutoCompleteTextView restaurantDropdown;
    private TextInputEditText dateEditText;
    private TextInputEditText timeEditText;
    private TextInputEditText guestsEditText;
    private TextInputEditText specialRequestsEditText;
    private MaterialButton bookTableButton;
    
    private TextInputLayout restaurantInputLayout;
    private TextInputLayout dateInputLayout;
    private TextInputLayout timeInputLayout;
    private TextInputLayout guestsInputLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_table_booking);

        initializeViews();
        setupClickListeners();
        setupRestaurantDropdown();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        restaurantDropdown = findViewById(R.id.restaurant_dropdown);
        dateEditText = findViewById(R.id.date_edit_text);
        timeEditText = findViewById(R.id.time_edit_text);
        guestsEditText = findViewById(R.id.guests_edit_text);
        specialRequestsEditText = findViewById(R.id.special_requests_edit_text);
        bookTableButton = findViewById(R.id.book_table_button);
        
        restaurantInputLayout = findViewById(R.id.restaurant_input_layout);
        dateInputLayout = findViewById(R.id.date_input_layout);
        timeInputLayout = findViewById(R.id.time_input_layout);
        guestsInputLayout = findViewById(R.id.guests_input_layout);
        
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupClickListeners() {
        toolbar.setNavigationOnClickListener(v -> finish());
        
        dateEditText.setOnClickListener(v -> showDatePicker());
        timeEditText.setOnClickListener(v -> showTimePicker());
        
        bookTableButton.setOnClickListener(v -> bookTable());
    }

    private void setupRestaurantDropdown() {
        String[] restaurants = {
            "The Spice Garden",
            "Bella Vista",
            "Ocean's Delight",
            "Mountain View Cafe",
            "Urban Kitchen",
            "Royal Palace",
            "Green Garden",
            "Sunset Bistro"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, restaurants);
        restaurantDropdown.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            (view, selectedYear, selectedMonth, selectedDay) -> {
                String date = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                dateEditText.setText(date);
            }, year, month, day);
        
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
            (view, selectedHour, selectedMinute) -> {
                String time = String.format("%02d:%02d", selectedHour, selectedMinute);
                timeEditText.setText(time);
            }, hour, minute, true);
        
        timePickerDialog.show();
    }

    private void bookTable() {
        // Clear previous errors
        restaurantInputLayout.setError(null);
        dateInputLayout.setError(null);
        timeInputLayout.setError(null);
        guestsInputLayout.setError(null);

        String restaurant = restaurantDropdown.getText().toString().trim();
        String date = dateEditText.getText().toString().trim();
        String time = timeEditText.getText().toString().trim();
        String guests = guestsEditText.getText().toString().trim();
        String specialRequests = specialRequestsEditText.getText().toString().trim();

        // Validate inputs
        boolean isValid = true;

        if (TextUtils.isEmpty(restaurant)) {
            restaurantInputLayout.setError("Please select a restaurant");
            isValid = false;
        }

        if (TextUtils.isEmpty(date)) {
            dateInputLayout.setError("Please select a date");
            isValid = false;
        }

        if (TextUtils.isEmpty(time)) {
            timeInputLayout.setError("Please select a time");
            isValid = false;
        }

        if (TextUtils.isEmpty(guests)) {
            guestsInputLayout.setError("Please enter number of guests");
            isValid = false;
        } else {
            try {
                int guestCount = Integer.parseInt(guests);
                if (guestCount <= 0 || guestCount > 20) {
                    guestsInputLayout.setError("Guests must be between 1 and 20");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                guestsInputLayout.setError("Please enter a valid number");
                isValid = false;
            }
        }

        if (isValid) {
            // Simulate booking process
            Toast.makeText(this, "Table booked successfully at " + restaurant + 
                " for " + guests + " guests on " + date + " at " + time, 
                Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
