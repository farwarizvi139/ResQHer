package com.example.resqher;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class MyProfileActivity extends AppCompatActivity {

    TextView tvToken;
    ImageView ivMyProfilePhoto;
    Button btnChangeProfilePhoto;
    TextView tvName, tvMobile, tvEmail, tvUsername, tvPassword;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;
    Uri imagePath;
    Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setTitle("My Profile");

        preferences = PreferenceManager.getDefaultSharedPreferences(MyProfileActivity.this);
        editor = preferences.edit();

        ivMyProfilePhoto = findViewById(R.id.ivMyProfilePicture);
        btnChangeProfilePhoto = findViewById(R.id.btnMyProfileChangeProfilePhoto);
        tvName = findViewById(R.id.tvMyProfileName);
        tvMobile = findViewById(R.id.tvMyProfileMobile);
        tvEmail = findViewById(R.id.tvMyProfileEmailId);
        tvUsername = findViewById(R.id.tvMyProfileUsername);
        tvPassword = findViewById(R.id.tvMyProfilePassword);

        String strName = preferences.getString("Name", "");
        String strMobile = preferences.getString("Mobile", "");
        String strEmail = preferences.getString("Email", "");
        String strUsername = preferences.getString("Username", "");
        String strPassword = preferences.getString("Password", "");

        tvName.setText(strName);
        tvMobile.setText(strMobile);
        tvEmail.setText(strEmail);
        tvUsername.setText(strUsername);
        tvPassword.setText(strPassword);

        File imageFile = new File(getFilesDir(), "picture.jpg");
        if(imageFile.exists())
        {
            Bitmap savedBitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
            ivMyProfilePhoto.setImageBitmap(savedBitmap);
        }

        btnChangeProfilePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageChooser();
            }
        });

        Toast.makeText(MyProfileActivity.this, "My Profile", Toast.LENGTH_SHORT).show();

    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Photo"), 999);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        Intent intent = new Intent(MyProfileActivity.this, HomeActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == 999 && resultCode == RESULT_OK && data!=null)
        {
            imagePath = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imagePath);
                ivMyProfilePhoto.setImageBitmap(bitmap);

                File imagePath = new File(getFilesDir(), "picture.jpg");
                FileOutputStream outputStream = openFileOutput(imagePath.getName(), Context.MODE_PRIVATE);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream);
                outputStream.close();

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}