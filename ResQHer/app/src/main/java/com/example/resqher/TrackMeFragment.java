package com.example.resqher;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

public class TrackMeFragment extends Fragment implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private GeofencingClient geofencingClient;
    private PendingIntent geofencePendingIntent;

    private Button btnTrackMe, btnCreateCircle;
    private LinearLayout radiusLayout;
    private CheckBox chk50m, chk1km, chk2km, chk3km, chk4km, chk5km;

    private LatLng userLocation;
    private Circle currentGeofenceCircle;

    public TrackMeFragment() {
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_track_me, container, false);

        mapView = view.findViewById(R.id.mapView);
        btnTrackMe = view.findViewById(R.id.btnTrackMe);
        btnCreateCircle = view.findViewById(R.id.btnCreateCircle);
        radiusLayout = view.findViewById(R.id.radiusLayout);

        chk50m = view.findViewById(R.id.chk50m);
        chk1km = view.findViewById(R.id.chk1km);
        chk2km = view.findViewById(R.id.chk2km);
        chk3km = view.findViewById(R.id.chk3km);
        chk4km = view.findViewById(R.id.chk4km);
        chk5km = view.findViewById(R.id.chk5km);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        geofencingClient = LocationServices.getGeofencingClient(requireActivity());

        btnTrackMe.setOnClickListener(v -> getCurrentLocation());

        btnCreateCircle.setOnClickListener(v -> {
            radiusLayout.setVisibility(View.VISIBLE);
        });

        setupCheckboxListeners();

        requireContext().registerReceiver(
                locationReceiver,
                new IntentFilter("LOCATION_UPDATE"),
                Context.RECEIVER_NOT_EXPORTED
        );

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap gMap) {
        googleMap = gMap;
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            googleMap.setMyLocationEnabled(true);
            getCurrentLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 15));
                googleMap.addMarker(new MarkerOptions().position(userLocation).title("You are here"));
            }
        });
    }

    private void setupCheckboxListeners() {
        CompoundButton.OnCheckedChangeListener listener = (buttonView, isChecked) -> {
            if (isChecked) {
                uncheckAllExcept(buttonView.getId());
                int radius = getRadiusFromCheckbox(buttonView.getId());
                createGeofenceWithRadius(radius);
            } else {
                if (currentGeofenceCircle != null) {
                    currentGeofenceCircle.remove();
                    currentGeofenceCircle = null;
                    Toast.makeText(requireContext(), "Geofence Removed", Toast.LENGTH_SHORT).show();
                }
            }
        };

        chk50m.setOnCheckedChangeListener(listener);
        chk1km.setOnCheckedChangeListener(listener);
        chk2km.setOnCheckedChangeListener(listener);
        chk3km.setOnCheckedChangeListener(listener);
        chk4km.setOnCheckedChangeListener(listener);
        chk5km.setOnCheckedChangeListener(listener);
    }

    private void uncheckAllExcept(int currentCheckBoxId) {
        if (chk50m.getId() != currentCheckBoxId) chk50m.setChecked(false);
        if (chk1km.getId() != currentCheckBoxId) chk1km.setChecked(false);
        if (chk2km.getId() != currentCheckBoxId) chk2km.setChecked(false);
        if (chk3km.getId() != currentCheckBoxId) chk3km.setChecked(false);
        if (chk4km.getId() != currentCheckBoxId) chk4km.setChecked(false);
        if (chk5km.getId() != currentCheckBoxId) chk5km.setChecked(false);
    }

    private int getRadiusFromCheckbox(int checkBoxId) {
        if (checkBoxId == R.id.chk50m) return 50;
        if (checkBoxId == R.id.chk1km) return 1000;
        if (checkBoxId == R.id.chk2km) return 2000;
        if (checkBoxId == R.id.chk3km) return 3000;
        if (checkBoxId == R.id.chk4km) return 4000;
        if (checkBoxId == R.id.chk5km) return 5000;
        return 1000;
    }

    private void createGeofenceWithRadius(int radius) {
        if (userLocation == null) {
            Toast.makeText(requireContext(), "Please get your location first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentGeofenceCircle != null) {
            currentGeofenceCircle.remove();
        }

        currentGeofenceCircle = googleMap.addCircle(new CircleOptions()
                .center(userLocation)
                .radius(radius)
                .strokeWidth(4)
                .strokeColor(0xFF0000FF)
                .fillColor(0x220000FF));

        Toast.makeText(requireContext(), "Geofence Created with radius: " + (radius / 1000) + " km", Toast.LENGTH_SHORT).show();

        Geofence geofence = new Geofence.Builder()
                .setRequestId("MY_GEOFENCE")
                .setCircularRegion(userLocation.latitude, userLocation.longitude, radius)
                .setExpirationDuration(Geofence.NEVER_EXPIRE)
                .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
                .build();

        GeofencingRequest geofencingRequest = new GeofencingRequest.Builder()
                .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                .addGeofence(geofence)
                .build();

        geofencePendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                0,
                new Intent(requireContext(), GeofenceBroadcastReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE
        );

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)
                .addOnSuccessListener(aVoid -> Log.d("Geofence", "Geofence added"))
                .addOnFailureListener(e -> Log.e("Geofence", "Failed to add geofence: " + e));
    }

    private final BroadcastReceiver locationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            double lat = intent.getDoubleExtra("lat", 0);
            double lng = intent.getDoubleExtra("lng", 0);
            LatLng newLoc = new LatLng(lat, lng);

            if (userLocation != null && googleMap != null) {
                googleMap.addPolyline(new PolylineOptions()
                        .add(userLocation, newLoc)
                        .color(Color.BLUE)
                        .width(10));

                googleMap.addMarker(new MarkerOptions().position(newLoc).title("Updated Location"));
            }
        }
    };

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        requireContext().unregisterReceiver(locationReceiver);
    }
}
