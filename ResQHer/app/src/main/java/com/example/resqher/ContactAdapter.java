package com.example.resqher;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ContactAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<String> contactList;
    private LayoutInflater inflater;

    public ContactAdapter(Context context, ArrayList<String> contactList) {
        this.context = context;
        this.contactList = contactList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return contactList.size();
    }

    @Override
    public Object getItem(int position) {
        return contactList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class ViewHolder {
        TextView contactText;
        ImageView deleteIcon;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_contact, parent, false);
            holder = new ViewHolder();
            holder.contactText = convertView.findViewById(R.id.tvContactDetails);
            holder.deleteIcon = convertView.findViewById(R.id.btnDelete);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        String contact = contactList.get(position);
        holder.contactText.setText(contact);

        holder.deleteIcon.setOnClickListener(v -> {
            removeContact(position);
        });

        return convertView;
    }

    private void removeContact(int position) {
        String contactToRemove = contactList.get(position);

        // Remove from SharedPreferences
        SharedPreferences sharedPreferences = context.getSharedPreferences("contacts", Context.MODE_PRIVATE);
        Set<String> contactSet = sharedPreferences.getStringSet("contacts_set", new HashSet<>());

        if (contactSet.contains(contactToRemove)) {
            contactSet.remove(contactToRemove);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putStringSet("contacts_set", contactSet);
            editor.apply();

            // Remove from local list and update UI
            contactList.remove(position);
            notifyDataSetChanged();

            Toast.makeText(context, "Contact removed", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Contact not found", Toast.LENGTH_SHORT).show();
        }
    }
}
