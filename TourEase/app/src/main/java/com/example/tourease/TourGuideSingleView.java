package com.example.tourease;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ParseException;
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
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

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

public class TourGuideSingleView extends AppCompatActivity {

    private static final String TAG = "PayHereDemo";
    private static final String CHANNEL_ID = "payment_channel";

    private String ondate;

    private String outdate;

    private   View hbs;

    private    int id;

    private String uid;

    private EditText qrt;
    private double newPrice;

    private double calculateprice;

    private int qtys;

    private final ActivityResultLauncher<Intent> payHereLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Serializable serializable = result.getData().getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                    if (serializable instanceof PHResponse) {
                        PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                        if (response.isSuccess()) {
                            saveOrder();
                        } else {
                            Toast.makeText(this, "Payment Error", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                    Toast.makeText(this, "User  Cancelled", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_tour_guide_single_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

       id = getIntent().getIntExtra("id", 0);
        String list = "guide";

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

                            JsonObject guideJson = jsonResponse.get("result").getAsJsonObject();

                            int pid = guideJson.get("id").getAsInt();
                            JsonObject img = guideJson.getAsJsonObject("image");
                            String imgurl = img.get("path").getAsString();
                            String price = guideJson.get("price").getAsString();
                            String name = guideJson.get("name").getAsString();
                            String description = guideJson.get("description").getAsString();
                            JsonObject des = guideJson.getAsJsonObject("district");
                            String district = des.get("district").getAsString();
                            JsonObject lan = guideJson.getAsJsonObject("language");
                            String language = lan.get("language").getAsString();
                            JsonObject mob = guideJson.getAsJsonObject("phone");
                            String mobile = mob.get("phoneNum").getAsString();

                            runOnUiThread(() -> {
                                ImageView imgv1 = findViewById(R.id.imageView23);
                                TextView title = findViewById(R.id.textView19);
                                TextView description2 = findViewById(R.id.htext);
                                TextView la = findViewById(R.id.textView47);
                                TextView di = findViewById(R.id.textView32);
                                TextView price2 = findViewById(R.id.textView23);

                                Glide.with(TourGuideSingleView.this)
                                        .load(imgurl)
                                        .transition(DrawableTransitionOptions.withCrossFade())
                                        .into(imgv1);

                                title.setText(name);
                                description2.setText(description);
                                price2.setText("Day Price - Rs. " + price);
                                newPrice = Double.parseDouble(price);
                                la.setText(language);
                                di.setText(district);

                                FloatingActionButton fab = findViewById(R.id.hfloatingActionButton);
                                fab.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(TourGuideSingleView.this);
                                        hbs = LayoutInflater.from(TourGuideSingleView.this).inflate(R.layout.tourguidde_bsheet, null);

                                        CardView phone = hbs.findViewById(R.id.cardView5);
                                        phone.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View view) {
                                                if (mobile != null && !mobile.isEmpty()) {

                                                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + mobile)));

                                                } else {
                                                    Toast.makeText(TourGuideSingleView.this, "Invalid phone number", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });


                                        TextView ticketsp = hbs.findViewById(R.id.textView26);
                                        ticketsp.setText("Day Price :" + price);
//                                        qrt.addTextChangedListener(new TextWatcher() {
//                                            @Override
//                                            public void beforeTextChanged(CharSequence charSequence, int start, int before, int after) {
//
//                                            }
//
//                                            @Override
//                                            public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
//                                                try {
//                                                    if (charSequence.length() > 0) {
//                                                        int qty = Integer.parseInt(charSequence.toString());
//                                                        double newPrice = Double.parseDouble(price) * qty;
//                                                        ticketsp.setText(String.format("Total Price: Rs.", newPrice));
//                                                    } else {
//                                                        ticketsp.setText("Total Price: 0.00");
//                                                    }
//                                                } catch (NumberFormatException e) {
//                                                    ticketsp.setText("Invalid Quantity");
//                                                    e.printStackTrace();
//                                                }
//                                            }
//
//                                            @Override
//                                            public void afterTextChanged(Editable editable) {
//
//                                            }
//                                        });

                                        EditText onbText = hbs.findViewById(R.id.startdate);
                                        Calendar c = Calendar.getInstance();

                                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                        String currentDate = sdf.format(c.getTime());

                                        ondate = currentDate;
                                        onbText.setText(currentDate);

//                                        onbText.setOnClickListener(new View.OnClickListener() {
//                                            @Override
//                                            public void onClick(View view) {
//
//                                                AlertDialog.Builder builder = new AlertDialog.Builder(TourGuideSingleView.this);
//
//                                                View dialogView = getLayoutInflater().inflate(R.layout.calender_dialog, null);
//
//                                                CalendarView caView = dialogView.findViewById(R.id.calendarView);
//
//                                                builder.setView(dialogView);
//
//                                                AlertDialog dialog = builder.create();
//
//                                                caView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
//                                                    @Override
//                                                    public void onSelectedDayChange(@NonNull CalendarView calendarView, int i, int i1, int i2) {
//                                                        dialog.dismiss();
//
//                                                        ondate = i + "-" + i1 + "-" + i2;
//
//                                                        onbText.setText(ondate);
//
//                                                    }
//                                                });
//
//                                                dialog.show();
//                                            }
//                                        });

                                        EditText outText = hbs.findViewById(R.id.finishdate);
                                        outText.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View view) {

                                                AlertDialog.Builder builder = new AlertDialog.Builder(TourGuideSingleView.this);

                                                View dialogView = getLayoutInflater().inflate(R.layout.calender_dialog, null);

                                                CalendarView caView = dialogView.findViewById(R.id.calendarView);
                                                caView.setMinDate(System.currentTimeMillis() - 1000);

                                                builder.setView(dialogView);

                                                AlertDialog dialog = builder.create();

                                                caView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
                                                    @Override
                                                    public void onSelectedDayChange(@NonNull CalendarView calendarView, int i, int i1, int i2) {
                                                        dialog.dismiss();

                                                        outdate = i + "-" + (i1 + 1) + "-" + i2;


                                                        outText.setText(outdate);

                                                        qtys = calculateGuidePrice();

                                                        calculateprice = calculateGuidePrice() * newPrice;
                                                        ticketsp.setText("Total Price : "+String.valueOf(calculateprice));

                                                    }
                                                });
                                                dialog.show();
                                            }
                                        });

                                        Button save = hbs.findViewById(R.id.button8);
                                        save.setOnClickListener(new View.OnClickListener() {
                                            @Override
                                            public void onClick(View view) {
                                                if(validateInputs()){

                                                        SharedPreferences sharedPreferences = getSharedPreferences("TourEase", Context.MODE_PRIVATE);
                                                        String userDataJson = sharedPreferences.getString("UserData", "");

                                                        if (!userDataJson.isEmpty()) {
                                                            Gson gson = new Gson();
                                                            Type type = new TypeToken<HashMap<String, Object>>() {}.getType();
                                                            HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

                                                            if (userData != null && userData.containsKey("Id")) {
                                                                String ids = (String) userData.get("Id");
                                                                String uname = (String) userData.get("name");
                                                                String email = (String) userData.get("email");
                                                                String mobileNumber = (String) userData.get("mobile");



                                                                InitiatePayment(uname, id, ids, mobileNumber, email);

                                                            } else {
                                                                Toast.makeText(TourGuideSingleView.this, "User  data error", Toast.LENGTH_SHORT).show();
                                                            }
                                                        } else {
                                                            Toast.makeText(TourGuideSingleView.this, "User  data not found", Toast.LENGTH_SHORT).show();
                                                        }

                                                }
                                            }
                                        });
                                        bottomSheetDialog.setContentView(hbs);
                                        bottomSheetDialog.show();

                                    }
                                });
                            });

                        } else {
                            runOnUiThread(() ->
                                    Toast.makeText(TourGuideSingleView.this, "Failed to update watchlist", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Log.e("TourEase", "Error: " + resp.code());
                            Toast.makeText(TourGuideSingleView.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(TourGuideSingleView.this, "Network error", Toast.LENGTH_SHORT).show());
                }
            }).start();

        }

        TextView textView = findViewById(R.id.htext);
        textView.setMovementMethod(new ScrollingMovementMethod());

        ImageView imgv = findViewById(R.id.reviewimg3);
        imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(TourGuideSingleView.this, Reviews.class);
                startActivity(i);
            }
        });
    }

    private int calculateGuidePrice() {
        if (!outdate.isEmpty()) {

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            try {

                String dateTime1 = ondate+" "+"00:00";
                String dateTime2 = outdate+" "+"00:00";

                Date date1 = sdf.parse(dateTime1);
                Date date2 = sdf.parse(dateTime2);

                Calendar cal1 = Calendar.getInstance();

                if (date1 != null) {
                    cal1.setTime(date1);
                }

                resetCalendarTime(cal1);

                Calendar cal2 = Calendar.getInstance();

                if (date2 != null) {
                    cal2.setTime(date2);
                }

                resetCalendarTime(cal2);

                long diffMillis = cal2.getTimeInMillis() - cal1.getTimeInMillis();

                return (int) TimeUnit.MILLISECONDS.toDays(diffMillis);

            } catch (ParseException e) {

                e.printStackTrace();
                return -1;

            } catch (java.text.ParseException e) {
                throw new RuntimeException(e);
            }
        }
        return 0;

    }

    private static void resetCalendarTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }


    private boolean validateInputs() {

        EditText onbText = hbs.findViewById(R.id.finishdate);
        ondate = onbText.getText().toString();

        if (ondate == null || ondate.isEmpty()) {
            Toast.makeText(this, "Invalid Leaving Date", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void InitiatePayment(String uname, int hotelId, String userId, String userMobile, String userEmail) {

        uid = userId;

        InitRequest req = new InitRequest();
        req.setMerchantId("1222559");
        req.setCurrency("LKR");
        req.setAmount(calculateprice);
        req.setOrderId(UUID.randomUUID().toString());
        req.setItemsDescription("Hotel Booking for " + hotelId);
        req.setCustom1("Enjoy Your Journey");
        req.getCustomer().setFirstName(uname);
        req.getCustomer().setLastName("No");
        req.getCustomer().setEmail(userEmail);
        req.getCustomer().setPhone(userMobile);
        req.getCustomer().getAddress().setAddress("Foriegn");
        req.getCustomer().getAddress().setCity("Foriegn");
        req.getCustomer().getAddress().setCountry("Sri Lanka");

        req.setNotifyUrl("https://tourease.com");

        req.getCustomer().getDeliveryAddress().setAddress("No.2, Kandy Road");
        req.getCustomer().getDeliveryAddress().setCity("Kadawatha");
        req.getCustomer().getDeliveryAddress().setCountry("Sri Lanka");
        req.getItems().add(new Item(null, "Hotel Booking", qtys, calculateprice));

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        payHereLauncher.launch(intent);
    }

    private void saveOrder() {

        if (uid != null && !uid.isEmpty()) {
            OkHttpClient okHttpClient = new OkHttpClient();

            String url = "http://192.168.8.103:8080/TourEaseNew/SaveOrder?id=" + uid + "&list=guide&pid=" + id + "&qty=" + qtys+"&outdate="+outdate;

            Request req = new Request.Builder().url(url).build();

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
                                Toast.makeText(TourGuideSingleView.this, "Successfully Paid", Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            runOnUiThread(() -> Toast.makeText(TourGuideSingleView.this, "Failed to save order", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Log.e("TourEase", "Error: " + resp.code());
                            Toast.makeText(TourGuideSingleView.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(TourGuideSingleView.this, "Network error", Toast.LENGTH_SHORT).show());
                }
            }).start();
        } else {
            Toast.makeText(this, "User  ID is not valid", Toast.LENGTH_SHORT).show();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Payment Notifications";
            String description = "Channel for payment notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}