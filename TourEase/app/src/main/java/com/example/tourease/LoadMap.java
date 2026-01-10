package com.example.tourease;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class LoadMap extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private LatLng userLocation;
    private Marker currentMarker;

    private LatLng dropOffLocation = new LatLng(6.826407998803999, 80.00238186351572);
    private static final int LOCATION_REQUEST_CODE = 100;

    private boolean isMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_load_map);


        String lat = getIntent().getStringExtra("lat");
        String lng = getIntent().getStringExtra("lng");

        dropOffLocation = new LatLng(Double.parseDouble(lat), Double.parseDouble(lng));
        SupportMapFragment supportMapFragment = new SupportMapFragment();
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fl, supportMapFragment).commit();

        supportMapFragment.getMapAsync(this);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

    }


    private void fetchRoute(LatLng origin, LatLng destination) {
        String apiKey = "";
        String url = "https://maps.googleapis.com/maps/api/directions/json" +
                "?origin=" + origin.latitude + "," + origin.longitude +
                "&destination=" + destination.latitude + "," + destination.longitude +
                "&key=" + apiKey;

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e("RouteFetch", "Failed: " + e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    Log.e("RouteFetch", "Response failed: " + response.code());
                    return;
                }
                String jsonResponse = response.body().string();
                parseAndDrawRoute(jsonResponse);
            }
        });
    }

    private void parseAndDrawRoute(String jsonResponse) {
        try {
            Gson gson = new Gson();
            JsonObject json = gson.fromJson(jsonResponse, JsonObject.class);

            String status = json.get("status").getAsString();

            if (!"OK".equals(status)) {
                Log.e("RouteParse", "API Error: " + status);
                return;
            }

            JsonObject route = json.getAsJsonArray("routes").get(0).getAsJsonObject();
            JsonObject overviewPolyline = route.getAsJsonObject("overview_polyline");
            String encodedPath = overviewPolyline.get("points").getAsString();

            List<LatLng> path = decodePolyline(encodedPath);

            runOnUiThread(() -> drawPolyline(path));


        } catch (Exception e) {
            Log.e("RouteParse", "Error: " + e.getMessage());
        }
    }

    private List<LatLng> decodePolyline(String encoded) {
        List<LatLng> decodedPath = new ArrayList<>();
        int index = 0, lat = 0, lng = 0;

        while (index < encoded.length()) {
            int[] result = decodeValue(encoded, index);
            lat += result[0];
            index = result[1];

            result = decodeValue(encoded, index);
            lng += result[0];
            index = result[1];

            decodedPath.add(new LatLng(lat / 1e5, lng / 1e5));
        }
        return decodedPath;
    }

    private int[] decodeValue(String encoded, int index) {
        int result = 0, shift = 0, byteValue;
        do {
            byteValue = encoded.charAt(index++) - 63;
            result |= (byteValue & 0x1F) << shift;
            shift += 5;
        } while (byteValue >= 0x20);
        return new int[]{(result & 1) != 0 ? ~(result >> 1) : (result >> 1), index};
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_REQUEST_CODE);
        }

    }

    private void enableUserLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            getUserLocation();
        }
    }

    private void getUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Task<Location> locationTask = fusedLocationProviderClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
        );

        locationTask.addOnSuccessListener(location -> {
            if (location != null) {
                userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                updateMap();
                fetchRoute(userLocation, dropOffLocation);
            }
        });
    }

    private void updateMap() {

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 15f));

        mMap.addMarker(new MarkerOptions().position(userLocation).title("Your Location"));
        mMap.addMarker(new MarkerOptions().position(dropOffLocation).title("Drop-Off Point"));

    }

    private void drawPolyline(List<LatLng> path) {
        if (mMap == null) return;

        PolylineOptions options = new PolylineOptions()
                .addAll(path)
                .width(15f)
                .color(Color.BLUE)
                .geodesic(true);

        mMap.addPolyline(options);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation();
        }
    }
}
