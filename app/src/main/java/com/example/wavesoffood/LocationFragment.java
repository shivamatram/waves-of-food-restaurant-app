package com.example.wavesoffood;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class LocationFragment extends Fragment {

    private Spinner locationSpinner;
    private ImageView dropdownArrow;
    private ImageView locationTextImage;
    private TextView selectedLocationText;
    private ImageView backButton;

    // Activity result launcher for multiple permissions
    private ActivityResultLauncher<String[]> multiplePermissionsLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_location, container, false);

        // Initialize views
        locationSpinner = view.findViewById(R.id.location_spinner);
        dropdownArrow = view.findViewById(R.id.dropdown_arrow);
        locationTextImage = view.findViewById(R.id.location_text_image);
        selectedLocationText = view.findViewById(R.id.selected_location_text);
        backButton = view.findViewById(R.id.back_button);

        // Initialize permission launcher
        initializePermissionLauncher();

        // Check and request location permissions
        checkLocationPermissions();

        // Setup dropdown arrow click
        setupDropdownClick();

        // Setup back button
        setupBackButton();

        return view;
    }

    private void initializePermissionLauncher() {
        multiplePermissionsLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean fineLocationGranted = Boolean.TRUE.equals(result.get(
                    android.Manifest.permission.ACCESS_FINE_LOCATION));
                boolean coarseLocationGranted = Boolean.TRUE.equals(result.get(
                    android.Manifest.permission.ACCESS_COARSE_LOCATION));

                if (fineLocationGranted || coarseLocationGranted) {
                    // Permission granted - setup location spinner
                    setupLocationSpinner();
                    Toast.makeText(getContext(), "Location permission granted!", Toast.LENGTH_SHORT).show();
                } else {
                    // Permission denied - show dialog to redirect to settings
                    showLocationPermissionDeniedDialog();
                }
            }
        );
    }

    private void checkLocationPermissions() {
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            // Request permissions
            requestLocationPermissions();
        } else {
            // Permissions already granted - setup spinner
            setupLocationSpinner();
        }
    }

    private void requestLocationPermissions() {
        multiplePermissionsLauncher.launch(new String[]{
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }

    private void showLocationPermissionDeniedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Location Permission Required")
                .setMessage("To provide you with the best dining experience, we need access to your location. Please enable location permissions in settings.")
                .setPositiveButton("Go to Settings", (dialog, which) -> {
                    // Redirect to location settings
                    openLocationSettings();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    // Show a message or handle as needed
                    Toast.makeText(getContext(), "Location access is required for full functionality", Toast.LENGTH_LONG).show();
                })
                .setCancelable(false)
                .show();
    }

    private void openLocationSettings() {
        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    private void setupLocationSpinner() {
        // Check if permissions are granted before setting up spinner
        if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.ACCESS_COARSE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {

            // Create array of Maharashtra cities
            String[] locations = {
                "Mumbai",
                "Pune",
                "Nagpur",
                "Nashik",
                "Aurangabad",
                "Solapur",
                "Amravati",
                "Kolhapur",
                "Sangli",
                "Akola",
                "Latur",
                "Dhule",
                "Ahmednagar",
                "Chandrapur",
                "Parbhani",
                "Jalgaon",
                "Bhiwandi",
                "Nanded",
                "Satara",
                "Beed"
            };

            // Create adapter for spinner
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                locations
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            // Set adapter to spinner
            locationSpinner.setAdapter(adapter);

            // Set default selection to Mumbai (index 0)
            locationSpinner.setSelection(0);

            // Set listener for spinner selection
            locationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    String selectedLocation = locations[position];

                    // Update the location display
                    updateLocationDisplay(selectedLocation);

                    // Animate arrow back to original position when selection is made
                    animateArrowRotation(false);

                    Toast.makeText(getContext(), "Location selected: " + selectedLocation, Toast.LENGTH_SHORT).show();

                    // Navigate to dashboard after location selection
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    getActivity().finish();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    // Animate arrow back to original position
                    animateArrowRotation(false);
                }
            });
        }
    }

    private void setupDropdownClick() {
        // Make the dropdown arrow clickable to open spinner
        dropdownArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Animate arrow rotation to indicate dropdown opening upward
                animateArrowRotation(true);
                locationSpinner.performClick();
            }
        });

        // Also make the location text clickable
        selectedLocationText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Animate arrow rotation to indicate dropdown opening upward
                animateArrowRotation(true);
                locationSpinner.performClick();
            }
        });

        // Also make the location text image clickable
        locationTextImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Animate arrow rotation to indicate dropdown opening upward
                animateArrowRotation(true);
                locationSpinner.performClick();
            }
        });
    }

    private void setupBackButton() {
        // Make the back button clickable
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to splash activity instead of exiting
                Intent intent = new Intent(getActivity(), SplashActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            }
        });
    }

    private void animateArrowRotation(boolean isOpening) {
        float fromRotation = isOpening ? 0f : 180f;
        float toRotation = isOpening ? 180f : 0f;

        ObjectAnimator rotationAnimator = ObjectAnimator.ofFloat(dropdownArrow, "rotation", fromRotation, toRotation);
        rotationAnimator.setDuration(200);
        rotationAnimator.start();
    }

    private void updateLocationDisplay(String selectedLocation) {
        // Update the TextView to show the selected city
        selectedLocationText.setText(selectedLocation);
    }
}
