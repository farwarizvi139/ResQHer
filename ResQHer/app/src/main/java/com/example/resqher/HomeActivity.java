package com.example.resqher;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    boolean doubleTap = false;
    BottomNavigationView bottomNavigationView;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        preferences = PreferenceManager.getDefaultSharedPreferences(HomeActivity.this);
        editor = preferences.edit();

        boolean firstTime = preferences.getBoolean("isFirstTime", true);
        if(firstTime)
        {
            welcome();
        }

        bottomNavigationView = findViewById(R.id.homeBottomNavigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);
        bottomNavigationView.setSelectedItemId(R.id.menuBottomNavHome);

        setTitle("ResQHer");
    }

    private void welcome() {
        AlertDialog.Builder ad = new AlertDialog.Builder(HomeActivity.this);
        ad.setTitle("ResQHer");
        ad.setMessage("Welcome to ResQHer App");
        ad.setPositiveButton("Thank You", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        }).create().show();

        editor.putBoolean("isFirstTime", false).commit();
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menuHomeMyProfile)
        {
            Intent intent = new Intent(HomeActivity.this, MyProfileActivity.class);
            startActivity(intent);
        }
        else if (item.getItemId() == R.id.menuHomeContactUs)
        {
            Intent intent = new Intent(HomeActivity.this, ContactUsActivity.class);
            startActivity(intent);
        }
        else if (item.getItemId() == R.id.menuHomeAboutUs)
        {
            Intent intent = new Intent(HomeActivity.this, AboutUsActivity.class);
            startActivity(intent);
        }
        else if (item.getItemId() == R.id.menuHomeQRCode)
        {
            Intent intent = new Intent(HomeActivity.this, QRCodeActivity.class);
            startActivity(intent);
        }
        else if (item.getItemId() == R.id.menuHomeLogout)
        {
            logout();
        }
        return true;
    }

    private void logout() {
        AlertDialog.Builder ad = new AlertDialog.Builder(HomeActivity.this);
        ad.setTitle("ResQHer");
        ad.setMessage("Are you sure you want to logout");
        ad.setPositiveButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

                dialog.cancel();
            }
        });

        ad.setNegativeButton("Logout", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                editor.putBoolean("isLogin", false).commit();
                startActivity(intent);
            }
        }).create().show();
    }

    @Override
    public void onBackPressed() {
        if(doubleTap)
        {
            finishAffinity();
            super.onBackPressed();
        }
        else
        {
            Toast.makeText(HomeActivity.this,"Press Again To Exit", Toast.LENGTH_SHORT).show();
            doubleTap = true;

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    doubleTap = false;
                }
            },3000);
        }
    }

    TrackMeFragment trackMeFragment = new TrackMeFragment();
    ContactFragment contactFragment = new ContactFragment();
    HelplineFragment helplineFragment = new HelplineFragment();
    HelpFragment helpFragment = new HelpFragment();

    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.menuBottomNavHome)
        {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeFrameLayout, trackMeFragment).commit();
        }
        else if (item.getItemId() == R.id.menuBottomNavContact)
        {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeFrameLayout, contactFragment).commit();
        }
        else if (item.getItemId() == R.id.menuBottomNavSOS)
        {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeFrameLayout, helplineFragment).commit();
        }
        else if (item.getItemId() == R.id.menuBottomNavHelp)
        {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeFrameLayout, helpFragment).commit();
        }

        return true;
    }
}