package com.example.resqher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ViewContactsActivity extends AppCompatActivity {

    private ListView listViewContacts;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> contactList;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_contacts);

        listViewContacts = findViewById(R.id.listViewContacts);

        loadContacts();
    }

    private void loadContacts() {
        SharedPreferences sharedPreferences = getSharedPreferences("contacts", Context.MODE_PRIVATE);
        Set<String> contactsSet = sharedPreferences.getStringSet("contacts_set", new HashSet<>());

        contactList = new ArrayList<>(contactsSet);

        if (contactList.isEmpty()) {
            Toast.makeText(this, "No contacts found", Toast.LENGTH_SHORT).show();
        }

        ContactAdapter contactAdapter = new ContactAdapter(this, contactList);
        listViewContacts.setAdapter(contactAdapter);
    }

}
