package com.example.wavesoffood;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
// Google Play Services location imports removed to avoid dependency issues
// import com.google.android.gms.location.FusedLocationProviderClient;
// import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationManager {
    private Context context;
    // private FusedLocationProviderClient fusedLocationClient; // Removed to avoid dependency issues
    private LocationCallback callback;
    
    public interface LocationCallback {
        void onLocationReceived(String cityName, String fullAddress);
        void onLocationError(String error);
    }
    
    public LocationManager(Context context) {
        this.context = context;
        // this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context); // Removed to avoid dependency issues
    }
    
    public void getCurrentLocation(LocationCallback callback) {
        this.callback = callback;
        
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            callback.onLocationError("Location permission not granted");
            return;
        }
        
        // Location functionality disabled due to missing Google Play Services dependency
        callback.onLocationError("Location service not available - Google Play Services dependency not configured");
    }
    
    private void getAddressFromLocation(double latitude, double longitude) {
        try {
            Geocoder geocoder = new Geocoder(context, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                String cityName = address.getLocality();
                if (cityName == null) {
                    cityName = address.getSubAdminArea();
                }
                if (cityName == null) {
                    cityName = address.getAdminArea();
                }
                if (cityName == null) {
                    cityName = "Unknown Location";
                }
                
                String fullAddress = address.getAddressLine(0);
                callback.onLocationReceived(cityName, fullAddress);
            } else {
                callback.onLocationError("Unable to get address");
            }
        } catch (IOException e) {
            callback.onLocationError("Geocoder service not available");
        }
    }
    
    public static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED;
    }
}
