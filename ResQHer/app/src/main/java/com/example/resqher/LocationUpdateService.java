package com.example.resqher;

import android.Manifest;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.IBinder;
import android.telephony.SmsManager;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.HashSet;
import java.util.Set;

public class LocationUpdateService extends Service {

    private FusedLocationProviderClient fusedLocationProviderClient;

    @Override
    public void onCreate() {
        super.onCreate();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        getNewLocation();
    }

    private void getNewLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            stopSelf();
            return;
        }

        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                sendLocationToContacts(location);
            }
            stopSelf();
        });
    }

    private void sendLocationToContacts(Location location) {
        SharedPreferences sharedPreferences = getSharedPreferences("contacts", Context.MODE_PRIVATE);
        Set<String> contacts = sharedPreferences.getStringSet("contacts_set", new HashSet<>());

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "SMS permission not granted", Toast.LENGTH_SHORT).show();
            return;
        }

        if (contacts != null && !contacts.isEmpty()) {
            SmsManager smsManager = SmsManager.getDefault();

            String locationText;
            String googleMapsLink = "https://www.google.com/maps?q=" + location.getLatitude() + "," + location.getLongitude();
            locationText = "🚨 Alert! User exited safety zone.\nLocation: Lat " + location.getLatitude() +
                    ", Lon " + location.getLongitude() + "\nView on map: " + googleMapsLink;

            for (String contact : contacts) {
                try {
                    String[] parts = contact.split(":");
                    String number = parts[1];
                    smsManager.sendTextMessage(number, null, locationText, null, null);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            Toast.makeText(this, "Alert sent to contacts", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No saved contacts found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
