package com.example.resqher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

import java.util.List;

public class GeofenceBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        GeofencingEvent event = GeofencingEvent.fromIntent(intent);

        if (event.hasError()) {
            Log.e("GeofenceReceiver", "Error: " + event.getErrorCode());
            return;
        }

        int transition = event.getGeofenceTransition();
        if (transition == Geofence.GEOFENCE_TRANSITION_EXIT) {
            Log.d("GeofenceReceiver", "Exited geofence");

            Intent serviceIntent = new Intent(context, LocationUpdateService.class);
            context.startService(serviceIntent);
        }
    }

    private void sendEmergencySMS(Context context) {
        String emergencyNumber = "9699649282";  // Replace with your emergency contact number
        String message = "Emergency Alert! The user has exited the geofenced area.";

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(emergencyNumber, null, message, null, null);
            Toast.makeText(context, "Emergency SMS Sent!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(context, "Failed to send SMS", Toast.LENGTH_SHORT).show();
        }
    }
}
