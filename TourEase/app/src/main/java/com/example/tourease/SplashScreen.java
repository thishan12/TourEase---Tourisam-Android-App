package com.example.tourease;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;

public class SplashScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        checkConditionsAndNavigate();

        //getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));

    }

    @Override
    protected void onResume() {
        super.onResume();
        checkConditionsAndNavigate();
    }

    public static boolean isConnected(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            if (activeNetwork != null) {
                return activeNetwork.isConnected();
            }
        }
        return false;
    }

    static class LocationUtils {

        public static boolean isLocationEnabled(Context context) {
            LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        }

        public static void openLocationSettings(Context context) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            context.startActivity(intent);
        }
    }

    private void checkConditionsAndNavigate() {
        if (isConnected(this)) {
            if (LocationUtils.isLocationEnabled(this)) {
                handleNavigation();
            } else {
                LocationUtils.openLocationSettings(this);
            }
        } else {
            Toast.makeText(this, "No internet connection", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleNavigation() {
        ImageView imageView = findViewById(R.id.imageView);
        Animation fadeAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in_out);
        imageView.startAnimation(fadeAnimation);

        new Handler().postDelayed(() -> {
            Intent intent;
            if (isSignIn()) {
                intent = new Intent(SplashScreen.this, Home.class);
            } else {
                intent = new Intent(SplashScreen.this, Carousal.class);
            }

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 3000);
    }

    private boolean isSignIn() {

        try {
            SharedPreferences sharedPreferences = getSharedPreferences("TourEase", Context.MODE_PRIVATE);
            String userDataJson = sharedPreferences.getString("UserData", "");

            if (!userDataJson.isEmpty()) {
                Gson gson = new Gson();

                Type type = new TypeToken<HashMap<String, Object>>() {}.getType();

                HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

                if (userData != null) {
                    return true;
                }else{
                    return false;
                }
            }else{
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }
}

