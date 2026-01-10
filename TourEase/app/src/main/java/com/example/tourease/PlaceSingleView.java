package com.example.tourease;

import static android.app.PendingIntent.getActivity;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.UUID;

import Model.EventCardBeen;
import Model.HotelCardBeen;
import Model.PlaceCardBean;
import Model.TourGuideCard;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.Item;
import lk.payhere.androidsdk.model.StatusResponse;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class PlaceSingleView extends AppCompatActivity {

    private static final String TAG = "PayHereDemo";

    private String uid;
    private int placeid;
    private int qty;
    private String pname;
    private EditText qrt;
    private static final String CHANNEL_ID = "my_channel_id";

    private String totalamount;
    private BottomSheetDialog bottomSheetDialog;
    private final ActivityResultLauncher<Intent> payHereLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                        Serializable serializable = data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                        if (serializable instanceof PHResponse) {
                            PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                            if (response.isSuccess()) {
                                saveOrder();
                            } else {
                                Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
                            }

                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Toast.makeText(this, "User Cancelled", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_place_single_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        int id = getIntent().getIntExtra("id", 0);
        String list = "place";

        if (id != 0) {

            OkHttpClient okHttpClient = new OkHttpClient();

            String url = "http://192.168.8.103:8080/TourEaseNew/LoadSingle?id=" + id + "&list=" + list;

            Request req = new Request.Builder()
                    .url(url)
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

                            JsonObject placeJson = jsonResponse.get("result").getAsJsonObject();

                            placeid = placeJson.get("id").getAsInt();
                            JsonObject img = placeJson.getAsJsonObject("image");
                            String imgurl = img.get("path").getAsString();
                            String price = placeJson.get("ticketPrice").getAsString();
                            String name = placeJson.get("name").getAsString();
                            pname = name;
                            String description = placeJson.get("description").getAsString();
                            JsonObject loc = placeJson.getAsJsonObject("location");
                            String location = loc.get("location").getAsString();
                            String lng = loc.get("lng").getAsString();

                            JsonObject mob = placeJson.getAsJsonObject("phone");
                            String mobile = mob.get("phoneNum").getAsString();

                            runOnUiThread(() -> {
                                ImageView imgv = findViewById(R.id.imageView14);
                                TextView title = findViewById(R.id.textView19);
                                TextView description2 = findViewById(R.id.textView20);
                                TextView price2 = findViewById(R.id.textView23);

                                Glide.with(PlaceSingleView.this)
                                        .load(imgurl)
                                        .transition(DrawableTransitionOptions.withCrossFade())
                                        .into(imgv);

                                title.setText(name);
                                description2.setText(description);
                                price2.setText("Ticket Price Is : " + price);

                                FloatingActionButton fab = findViewById(R.id.floatingActionButton);
                                fab.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        bottomSheetDialog = new BottomSheetDialog(PlaceSingleView.this);
                                        View v1 = LayoutInflater.from(PlaceSingleView.this).inflate(R.layout.place_bottom_sheet, null);

                                        CardView phone = v1.findViewById(R.id.cardView5);
                                        phone.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View view) {
                                                if (mobile != null && !mobile.isEmpty()) {

                                                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + mobile)));

                                                } else {
                                                    Toast.makeText(PlaceSingleView.this, "Invalid phone number", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });

                                        CardView cv = v1.findViewById(R.id.getmap);
                                        cv.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View view) {
                                                Intent i = new Intent(PlaceSingleView.this, LoadMap.class);
                                                i.putExtra("lat", location);
                                                i.putExtra("lng",lng);
                                                startActivity(i);
                                            }
                                        });


                                        qrt = v1.findViewById(R.id.placeqty);
                                        TextView ticketsp = v1.findViewById(R.id.textView26);

                                        ticketsp.setText("Total Price :" + price);
                                        totalamount = price;

                                        qrt.addTextChangedListener(new TextWatcher() {
                                            @Override
                                            public void beforeTextChanged(CharSequence charSequence, int start, int before, int after) {

                                            }

                                            @Override
                                            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                                                try {
                                                    if (charSequence.length() > 0) {
                                                        int qty = Integer.parseInt(charSequence.toString());
                                                        double newPrice = Double.parseDouble(price) * qty;
                                                        ticketsp.setText(String.format("Total Price: %.2f", newPrice));
                                                        totalamount = String.valueOf(newPrice);
                                                    } else {
                                                        ticketsp.setText("Total Price: 0.00");
                                                    }
                                                } catch (NumberFormatException e) {
                                                    ticketsp.setText("Invalid Quantity");
                                                    e.printStackTrace();
                                                }
                                            }

                                            @Override
                                            public void afterTextChanged(Editable editable) {

                                            }
                                        });

                                        Button paybtn = v1.findViewById(R.id.button8);
                                        paybtn.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View view) {

                                                if (Integer.parseInt(qrt.getText().toString()) <= 0 || qrt.getText().toString().isEmpty()) {
                                                    runOnUiThread(() -> {
                                                        Toast.makeText(PlaceSingleView.this, "Invalid Ticket Quantity", Toast.LENGTH_SHORT).show();

                                                    });
                                                } else {

                                                    SharedPreferences sharedPreferences = getSharedPreferences("TourEase", Context.MODE_PRIVATE);
                                                    String userDataJson = sharedPreferences.getString("UserData", "");

                                                    if (!userDataJson.isEmpty()) {
                                                        Gson gson = new Gson();
                                                        Type type = new TypeToken<HashMap<String, Object>>() {
                                                        }.getType();
                                                        HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

                                                        if (userData != null && userData.containsKey("Id")) {

                                                            double pri = Double.parseDouble(price) * Integer.parseInt(qrt.getText().toString());

                                                            String id = (String) userData.get("Id");
                                                            String uname = (String) userData.get("name");
                                                            String mobile = (String) userData.get("mobile");
                                                            String email = (String) userData.get("email");

                                                            InitiatePayment(pri, uname, name, id, mobile, email, Integer.parseInt(qrt.getText().toString()));

                                                        } else {
                                                            Toast.makeText(PlaceSingleView.this, "There is an Error", Toast.LENGTH_SHORT).show();
                                                        }
                                                    } else {
                                                        Toast.makeText(PlaceSingleView.this, "There is an Error", Toast.LENGTH_SHORT).show();

                                                    }
                                                }

                                            }
                                        });
                                        bottomSheetDialog.setContentView(v1);
                                        bottomSheetDialog.show();
                                    }
                                });

                            });


                        } else {
                            runOnUiThread(() ->
                                    Toast.makeText(PlaceSingleView.this, "Failed", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Log.e("TourEase", "Error: " + resp.code());
                            Toast.makeText(PlaceSingleView.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(PlaceSingleView.this, "Network error", Toast.LENGTH_SHORT).show());
                }
            }).start();

        }


        TextView textView = findViewById(R.id.textView20);
        textView.setMovementMethod(new ScrollingMovementMethod());

        ImageView imgv = findViewById(R.id.reviewimg);
        imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(PlaceSingleView.this, Reviews.class);
                startActivity(i);
            }
        });
    }

    private void InitiatePayment(double amount, String uname, String placename, String useid, String usemobile, String useemail, int qt) {

        uid = useid;
        qty = qt;

        totalamount = String.valueOf(totalamount);

        InitRequest req = new InitRequest();
        req.setMerchantId("1222559");
        req.setCurrency("LKR");
        req.setAmount(amount);
        req.setOrderId(UUID.randomUUID().toString());
        req.setItemsDescription(placename);
        req.setCustom1("Enjoy Your Journey");
        req.getCustomer().setFirstName(uname);
        req.getCustomer().setLastName("No");
        req.getCustomer().setEmail(useemail);
        req.getCustomer().setPhone(usemobile);
        req.getCustomer().getAddress().setAddress("Foriegn");
        req.getCustomer().getAddress().setCity("Foriegn");
        req.getCustomer().getAddress().setCountry("Sri Lanka");


        req.setNotifyUrl("https://tourease.com");

        req.getCustomer().getDeliveryAddress().setAddress("No.2, Kandy Road");
        req.getCustomer().getDeliveryAddress().setCity("Kadawatha");
        req.getCustomer().getDeliveryAddress().setCountry("Sri Lanka");
        req.getItems().add(new Item(null, "Door bell wireless", 1, 1000.0));

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        payHereLauncher.launch(intent);
    }

    private void saveOrder() {
        if (uid != null && !uid.isEmpty()) {
            OkHttpClient okHttpClient = new OkHttpClient();

            String url = "http://192.168.8.103:8080/TourEaseNew/SaveOrder?id=" + uid + "&list=place&pid=" + placeid + "&qty=" + qty;

            Request req = new Request.Builder()
                    .url(url)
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
                            runOnUiThread(() -> {
                                createNotificationChannel();

                                bottomSheetDialog.dismiss();

                                Intent intent = new Intent(this, MainActivity.class);
                                PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

                                NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                                        .setSmallIcon(R.drawable.ticket)
                                        .setContentTitle(pname + " Ticket is Success")
                                        .setStyle(new NotificationCompat.BigTextStyle().bigText("Total Amount: " + totalamount))
                                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                                        .setContentIntent(pendingIntent)
                                        .setAutoCancel(true);

                                NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
                                notificationManager.notify(1, builder.build());

                                Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "Order placed successfully", Snackbar.LENGTH_LONG)
                                        .setAction("Check Ticket", view -> updateFragment());

                                try {
                                    Field field = Snackbar.class.getDeclaredField("mDuration");
                                    field.setAccessible(true);
                                    field.set(snackbar, 5000);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                snackbar.show();
                            });
                        } else {
                            runOnUiThread(() -> Toast.makeText(PlaceSingleView.this, "Failed to retrieve data", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Log.e("TourEase", "Error: " + resp.code());
                            Toast.makeText(PlaceSingleView.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(PlaceSingleView.this, "Network error", Toast.LENGTH_SHORT).show());
                }
            }).start();
        } else {
            Toast.makeText(this, "User  ID is not valid", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateFragment() {
        Intent intent = new Intent(this, Home.class);
        intent.putExtra("SHOW_PAYMENTS", true);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "My Channel";
            String description = "Channel for my app notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}