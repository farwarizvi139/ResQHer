package com.example.resqher;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.HashSet;
import java.util.Set;

public class ContactFragment extends Fragment {

    private EditText etName, etNumber;
    private Button btnSave, btnViewContacts;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contact, container, false);

        etName = view.findViewById(R.id.et_name);
        etNumber = view.findViewById(R.id.et_number);
        btnSave = view.findViewById(R.id.btn_save);
        btnViewContacts = view.findViewById(R.id.btn_view_contacts);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveContact();
            }
        });

        btnViewContacts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), ViewContactsActivity.class);
                startActivity(intent);
            }
        });

        return view;
    }

    private void saveContact() {
        String name = etName.getText().toString().trim();
        String number = etNumber.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(number)) {
            Toast.makeText(getActivity(), "Please enter both name and number", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("contacts", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        Set<String> contacts = sharedPreferences.getStringSet("contacts_set", new HashSet<String>());
        Set<String> updatedContacts = new HashSet<>(contacts);
        updatedContacts.add(name + ":" + number);

        editor.putStringSet("contacts_set", updatedContacts);
        editor.apply();

        Toast.makeText(getActivity(), "Contact saved", Toast.LENGTH_SHORT).show();
        etName.setText("");
        etNumber.setText("");
    }
}
