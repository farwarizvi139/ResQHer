package com.example.resqher;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ContactUsActivity extends AppCompatActivity {

    private EditText emailEditText, subjectEditText, messageEditText;
    private Button submitButton;
    private TextView companyEmailTextView, companyPhoneTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);

        setTitle("Contact Us");
        Toast.makeText(ContactUsActivity.this, "Contact Us", Toast.LENGTH_SHORT).show();

        emailEditText = findViewById(R.id.contact_us_email);
        subjectEditText = findViewById(R.id.contact_us_subject);
        messageEditText = findViewById(R.id.contact_us_message);
        submitButton = findViewById(R.id.contact_us_submit);

        companyEmailTextView = findViewById(R.id.company_email);
        companyPhoneTextView = findViewById(R.id.company_phone);

        companyEmailTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendEmail("support@safereach.com", "", "");
            }
        });

        companyPhoneTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialPhoneNumber("9699649282");
            }
        });

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString();
                String subject = subjectEditText.getText().toString();
                String message = messageEditText.getText().toString();

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(ContactUsActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
                } else if (TextUtils.isEmpty(subject)) {
                    Toast.makeText(ContactUsActivity.this, "Please enter a subject", Toast.LENGTH_SHORT).show();
                } else if (TextUtils.isEmpty(message)) {
                    Toast.makeText(ContactUsActivity.this, "Please enter your message", Toast.LENGTH_SHORT).show();
                } else {
                    sendEmail(email, subject, message);
                }
            }
        });
    }

    private void sendEmail(String email, String subject, String message) {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts(
                "mailto", email, null));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, message);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send email..."));
            finish();
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(ContactUsActivity.this, "There is no email client installed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void dialPhoneNumber(String phoneNumber) {
        Intent dialIntent = new Intent(Intent.ACTION_DIAL);
        dialIntent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(dialIntent);
    }
}
