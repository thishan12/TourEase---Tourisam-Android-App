package com.example.tourease;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.HashMap;

public class Home extends AppCompatActivity {

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private Fragment selectedFragment = null;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private SensorEventListener sensorEventListener;

    private float currentX, currentY, currentZ;
    private static final float SHAKE_THRESHOLD = 15.0f;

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

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        sensorEventListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {

                    currentX = event.values[0];
                    currentY = event.values[1];
                    currentZ = event.values[2];

                    if (Math.abs(currentX) > SHAKE_THRESHOLD || Math.abs(currentY) > SHAKE_THRESHOLD) {
                        Toast.makeText(Home.this, "Device rotated!", Toast.LENGTH_SHORT).show();
                    }
                }
            }


            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {

            }
        };

        sensorManager.registerListener(sensorEventListener, accelerometer, SensorManager.SENSOR_DELAY_UI);


        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.bottom_navigation_bg));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FragmentHome())
                    .commit();
        }

        if (getIntent().getBooleanExtra("SHOW_PAYMENTS", false)) {

            selectedFragment = new FragmentPayments();
            bottomNavigationView.setSelectedItemId(R.id.nav_activities);
            updateFragment();

        }

        bottomNavigationView.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new FragmentHome();
            }
            else if (itemId == R.id.nav_offers) {
                selectedFragment = new FragmentOffers();
            }
            else if (itemId == R.id.nav_activities) {
                handleActivitiesNavigation();
                return true;
            }
            else if (itemId == R.id.nav_watchlist) {
                selectedFragment = new FragmentWatchlist();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(sensorEventListener);
    }

    private void handleActivitiesNavigation() {
        SharedPreferences sharedPreferences = getSharedPreferences("TourEase", Context.MODE_PRIVATE);
        String userDataJson = sharedPreferences.getString("UserData", "");

        if (!userDataJson.isEmpty()) {
            Gson gson = new Gson();
            Type type = new TypeToken<HashMap<String, Object>>() {}.getType();
            HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

            if (userData != null && userData.containsKey("Id")) {
                String userId = (String) userData.get("Id");

                firestore.collection("user").document(userId)
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                if (task.isSuccessful()) {
                                    DocumentSnapshot document = task.getResult();
                                    handleDocumentResult(document);
                                } else {
                                    handleDefaultFragment();
                                }
                            }
                        });
            } else {
                handleDefaultFragment();
            }
        } else {
            handleDefaultFragment();
        }
    }

    private void handleDocumentResult(DocumentSnapshot document) {
        if (document != null && document.exists()) {
            String role = document.getString("role");
            if (role != null) {
                switch (role) {
                    case "User":
                        selectedFragment = new FragmentPayments();
                        break;
                    case "Place":
                        selectedFragment = new PlacesAdmin();
                        break;
                    case "Admin":
                        selectedFragment = new SuperAdmin();
                        break;
                    default:
                        selectedFragment = new FragmentPayments();
                }
            }
        }
        updateFragment();
    }

    private void handleDefaultFragment() {
        selectedFragment = new FragmentPayments();
        updateFragment();
    }

    private void updateFragment() {
        runOnUiThread(() -> {
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
        });
    }
}