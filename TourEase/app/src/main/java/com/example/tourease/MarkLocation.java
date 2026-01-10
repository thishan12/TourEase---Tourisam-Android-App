package com.example.tourease;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import Model.EventRegisterObj;
import Model.HotelRegisterObj;
import Model.PlaceRegisterObj;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MarkLocation extends AppCompatActivity {

    private Marker currentMarker;

    private PlaceRegisterObj pro = null;

    private HotelRegisterObj hro = null;

    private EventRegisterObj ero = null;

    public static final FirebaseFirestore firestore = FirebaseFirestore.getInstance();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mark_location);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent i = getIntent();

        if (i.getSerializableExtra("placeData") != null) {
            pro = (PlaceRegisterObj) i.getSerializableExtra("placeData");
        } else if (i.getSerializableExtra("hotelData") != null) {
            hro = (HotelRegisterObj) i.getSerializableExtra("hotelData");
        } else if (i.getSerializableExtra("eventData") != null) {
            ero = (EventRegisterObj) i.getSerializableExtra("eventData");
        }


        SupportMapFragment mf = new SupportMapFragment();

        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.add(R.id.fl2, mf).commit();

        mf.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(@NonNull GoogleMap googleMap) {

                LatLng ll = new LatLng(6.927460383665015, 79.86204092369874);

                googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(
                        new CameraPosition.Builder().target(ll).zoom(18).build()));


                googleMap.setOnMapClickListener(latLng -> {

                    if (currentMarker != null) {
                        currentMarker.remove();
                    }

                    currentMarker = googleMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));

                    AlertDialog.Builder builder = new AlertDialog.Builder(MarkLocation.this);

                    builder.setTitle("Select Location");

                    builder.setMessage("Now You Marked Your Location. If it Correct Simply Click Save And It's not Simply Click Cancel And Reselect");

                    builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            if (pro != null) {
                                pro.setLat(String.valueOf(latLng.latitude));
                                pro.setLng(String.valueOf(latLng.longitude));
                                uploadImageToCloudinary(Uri.parse(pro.getUri()));
                            } else if (hro != null) {
                                hro.setLat(String.valueOf(latLng.latitude));
                                hro.setLng(String.valueOf(latLng.longitude));
                                uploadImageToCloudinary(Uri.parse(hro.getUri()));
                            }else if (ero != null) {
                               ero.setLat(String.valueOf(latLng.latitude));
                               ero.setLng(String.valueOf(latLng.longitude));
                                uploadImageToCloudinary(Uri.parse(ero.getUri()));
                            }


                            // SavePlace();

                        }
                    });

                    builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            dialog.dismiss();
                        }
                    });

                    AlertDialog dialog = builder.create();
                    dialog.show();

                });
            }
        });
    }

    private void SavePlace() {
        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/SavePlace";

        Gson gson = new Gson();
        String json = gson.toJson(pro);

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"), json);

        Request req = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        new Thread(() -> {
            try {
                Response resp = okHttpClient.newCall(req).execute();
                if (resp.isSuccessful() && resp.body() != null) {
                    String responseText = resp.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

                    Log.i("TourEase New", responseText);

                    boolean success = jsonResponse.get("status").getAsBoolean();

                    if (success) {

                        HashMap<String, Object> map = new HashMap<>();


                        map.put("role", "Place");


                        firestore.collection("user").document(pro.getId()).update(map).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {

                                Snackbar sk = Snackbar.make(findViewById(android.R.id.content), "Successfully Saved", BaseTransientBottomBar.LENGTH_LONG);
                                sk.show();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Failed", Toast.LENGTH_SHORT).show());
                            }
                        });

                    } else {
                        runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(MarkLocation.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void SaveHotel() {
        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/SaveHotel";

        Gson gson = new Gson();
        String json = gson.toJson(hro);

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"), json);

        Request req = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        new Thread(() -> {
            try {
                Response resp = okHttpClient.newCall(req).execute();
                if (resp.isSuccessful() && resp.body() != null) {
                    String responseText = resp.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

                    Log.i("TourEase New", responseText);

                    boolean success = jsonResponse.get("status").getAsBoolean();

                    if (success) {

                        HashMap<String, Object> map = new HashMap<>();

                        map.put("role", "Hotel");

                        firestore.collection("user").document(hro.getId()).update(map).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {

                                Snackbar sk = Snackbar.make(findViewById(android.R.id.content), "Successfully Saved", BaseTransientBottomBar.LENGTH_LONG);
                                sk.show();

                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Failed", Toast.LENGTH_SHORT).show());
                            }
                        });

                    } else {
                        runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(MarkLocation.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void SaveEvent() {

        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/SaveEvent";

        Gson gson = new Gson();
        String json = gson.toJson(ero);

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"), json);

        Request req = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        new Thread(() -> {
            try {
                Response resp = okHttpClient.newCall(req).execute();
                if (resp.isSuccessful() && resp.body() != null) {
                    String responseText = resp.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

                    Log.i("TourEase New", responseText);

                    boolean success = jsonResponse.get("status").getAsBoolean();

                    if (success) {

                        HashMap<String, Object> map = new HashMap<>();

                        map.put("role", "Events");

                        firestore.collection("user").document(ero.getId()).update(map).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {

                                Snackbar sk = Snackbar.make(findViewById(android.R.id.content), "Successfully Saved", BaseTransientBottomBar.LENGTH_LONG);
                                sk.show();

                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Failed", Toast.LENGTH_SHORT).show());
                            }
                        });

                    } else {
                        runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(MarkLocation.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void uploadImageToCloudinary(Uri imageUri) {

        String cloudinaryUrl = "https://api.cloudinary.com/v1_1/ds5sq9y4h/image/upload";
        String uploadPreset = "ml_default";

        String filePath = getRealPathFromURI(imageUri);

        if (filePath == null) {
            runOnUiThread(() -> Toast.makeText(this, "Error: File path not found", Toast.LENGTH_SHORT).show());
            return;
        } else {
            File file = new File(filePath);
            RequestBody fileBody = RequestBody.create(MediaType.parse("image/*"), file);

            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", file.getName(), fileBody);
            RequestBody presetBody = RequestBody.create(MediaType.parse("text/plain"), uploadPreset);

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(cloudinaryUrl)
                    .post(new MultipartBody.Builder().setType(MultipartBody.FORM)
                            .addPart(filePart)
                            .addPart(MultipartBody.Part.createFormData("upload_preset", uploadPreset))
                            .build())
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Upload failed", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if (response.isSuccessful()) {
                        String jsonResponse = response.body().string();
                        Log.i("Cloudinary Response", jsonResponse);

                        JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();
                        String imageUrl = jsonObject.get("secure_url").getAsString();

                        if(pro != null){
                            pro.setUri(imageUrl);
                            SavePlace();
                        }else if(hro != null){
                            hro.setUri(imageUrl);
                            SaveHotel();
                        }else if(ero != null){
                            ero.setUri(imageUrl);
                            SaveEvent();
                        }

                    } else {
                        runOnUiThread(() -> Toast.makeText(MarkLocation.this, "Upload failed", Toast.LENGTH_SHORT).show());
                    }
                }
            });
        }


    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor != null) {
            cursor.moveToFirst();
            int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            String filePath = cursor.getString(columnIndex);
            cursor.close();
            return filePath;
        }
        return null;
    }


}