package com.example.resqher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegistrationActivity extends AppCompatActivity {

    EditText etName, etMobile, etEmail, etUsername, etPassword;
    Button btnRegister;
    CheckBox cbShowHidePassword;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTitle("Registration Activity");

        preferences = PreferenceManager.getDefaultSharedPreferences(RegistrationActivity.this);
        editor = preferences.edit();

        etName = findViewById(R.id.etRegistrationName);
        etMobile = findViewById(R.id.etRegistrationMobile);
        etEmail = findViewById(R.id.etRegistrationEmail);
        cbShowHidePassword = findViewById(R.id.cbRegistrationShowHidePassword);
        etUsername = findViewById(R.id.etRegistrationUsername);
        etPassword = findViewById(R.id.etRegistrationPassword);
        btnRegister = findViewById(R.id.btnRegistrationRegister);

        cbShowHidePassword.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if(isChecked)
                {
                    etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                }
                else
                {
                    etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                }
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etName.getText().toString().isEmpty())
                {
                    etName.setError("Please Enter Your Username");
                }
                else if (etMobile.getText().toString().isEmpty())
                {
                    etMobile.setError("Please Enter Your Mobile Number");
                }
                else if (etMobile.getText().toString().length() != 10)
                {
                    etMobile.setError("Invalid Mobile Number");
                }
                else if (etEmail.getText().toString().isEmpty())
                {
                    etEmail.setError("Please Enter Your Email ID");
                }
                else if (!etEmail.getText().toString().contains("@") || !etEmail.getText().toString().contains(".com"))
                {
                    etEmail.setError("Invalid Email Address");
                }
                else if (etUsername.getText().toString().isEmpty())
                {
                    etUsername.setError("Please Enter Your Username");
                }
                else if (etUsername.getText().toString().length() < 8)
                {
                    etUsername.setError("Username Length must be greater than 8");
                }
                else if (etPassword.getText().toString().isEmpty())
                {
                    etPassword.setError("Please Enter Your Password");
                }
                else if (etPassword.getText().toString().length() < 8)
                {
                    etPassword.setError("Password Length must be greater than 8");
                }
                else if (!etPassword.getText().toString().matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!]).+$"))
                {
                    etPassword.setError("Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special symbol (@#$%^&+=!)");
                }
                else
                {
                    Toast.makeText(RegistrationActivity.this,"Registration Successfully Done",Toast.LENGTH_SHORT).show();
                    editor.putString("Name", etName.getText().toString()).commit();
                    editor.putString("Mobile",etMobile.getText().toString()).commit();
                    editor.putString("Email", etEmail.getText().toString()).commit();
                    editor.putString("Username", etUsername.getText().toString()).commit();
                    editor.putString("Password", etPassword.getText().toString()).commit();
                    Intent intent = new Intent(RegistrationActivity.this, HomeActivity.class);
                    startActivity(intent);
                }

            }
        });
    }
}