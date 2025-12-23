package com.example.resqher;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.Set;

public class HelplineFragment extends Fragment {

    private Button btnSOS;
    private Handler handler;
    private boolean isLongPressed = false;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_helpline, container, false);

        btnSOS = view.findViewById(R.id.btn_sos);
        handler = new Handler();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());

        btnSOS.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                isLongPressed = true;
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (isLongPressed) {
                            if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                sendSOSMessage();
                            } else {
                                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
                            }
                        }
                    }
                }, 3000); // 🔁 Changed from 2000 to 3000 (3 seconds)
                return true;
            }
        });


        btnSOS.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    isLongPressed = false;
                }
                return false;
            }
        });

        return view;
    }

    private void sendSOSMessage() {
        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(getActivity(), new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("contacts", Context.MODE_PRIVATE);
                            Set<String> contacts = sharedPreferences.getStringSet("contacts_set", null);

                            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.SEND_SMS}, 200);
                                return;
                            }


                            if (contacts != null && !contacts.isEmpty()) {
                                SmsManager smsManager = SmsManager.getDefault();

                                String locationText;
                                if (location != null) {
                                    // Prepare the Google Maps link
                                    String googleMapsLink = "https://www.google.com/maps?q=" + location.getLatitude() + "," + location.getLongitude();
                                    locationText = "My current location is: Latitude " + location.getLatitude() + ", Longitude " + location.getLongitude() +
                                            "\nView on map: " + googleMapsLink;
                                } else {
                                    locationText = "Location unavailable";
                                }

                                // Send the SOS message to each contact
                                for (String contact : contacts) {
                                    String[] parts = contact.split(":");
                                    String number = parts[1];
                                    smsManager.sendTextMessage(number, null, "SOS! " + locationText, null, null);
                                }

                                Toast.makeText(getActivity(), "SOS message with location sent", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getActivity(), "No contacts saved", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        } catch (SecurityException e) {
            Toast.makeText(getActivity(), "Location permission is required to send SOS", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSOSMessage();
            } else {
                Toast.makeText(getActivity(), "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
