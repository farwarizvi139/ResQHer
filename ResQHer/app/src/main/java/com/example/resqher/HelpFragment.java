// HelpFragment.java
package com.example.resqher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HelpFragment extends Fragment {

    public HelpFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_help, container, false);

        // Emergency contact tap actions
        view.findViewById(R.id.contactPolice).setOnClickListener(v -> callEmergency("100"));
        view.findViewById(R.id.contactAmbulance).setOnClickListener(v -> callEmergency("108"));
        view.findViewById(R.id.contactWomen).setOnClickListener(v -> callEmergency("1091"));
        view.findViewById(R.id.contactNGO).setOnClickListener(v -> callEmergency("112")); // Example NGO helpline

        return view;
    }

    private void callEmergency(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        startActivity(intent);
    }
} 
