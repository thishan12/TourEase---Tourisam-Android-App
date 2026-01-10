package com.example.tourease;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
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

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.NotificationCompat;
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
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitPreapprovalRequest;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.Item;
import lk.payhere.androidsdk.model.StatusResponse;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class HotelSingleView extends AppCompatActivity {
    private static final String TAG = "PayHereDemo";
    private static final String CHANNEL_ID = "payment_channel";

    private String ondate;
    private String outdate;
    private String ontime;
    private String outtime;
    private EditText qrt;
    private double newPrice;

    private String uid;
    private int hotelid;
    private int qty;

    private EditText onbText;
    private EditText onbtText;
    private EditText outText;
    private EditText outtText;

    private View newhbs;

    private TextView ticketsp;
    private double calculateprice;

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
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_hotel_single_view);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int id = getIntent().getIntExtra("id", 0);
        if (id != 0) {
            loadHotelData(id);
        }

        TextView textView = findViewById(R.id.htext);
        textView.setMovementMethod(new ScrollingMovementMethod());

        TextView textView1 = findViewById(R.id.textView30);
        textView1.setMovementMethod(new ScrollingMovementMethod());

        ImageView imgv1 = findViewById(R.id.shareimg5);
        imgv1.setOnClickListener(view -> shareHotelDetails());
    }

    private void loadHotelData(int id) {
        OkHttpClient okHttpClient = new OkHttpClient();
        String url = "http://192.168.8.103:8080/TourEaseNew/LoadSingle?id=" + id + "&list=hotel";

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
                        JsonObject hotelJson = jsonResponse.get("result").getAsJsonObject();
                        hotelid = hotelJson.get("id").getAsInt();
                        String imgurl = hotelJson.getAsJsonObject("image").get("path").getAsString();
                        String price = hotelJson.get("price").getAsString();
                        String amenities = hotelJson.get("amenities").getAsString();
                        String name = hotelJson.get("name").getAsString();
                        String description = hotelJson.get("description").getAsString();
                        String mobile = hotelJson.getAsJsonObject("phone").get("phoneNum").getAsString();
                        String lat = hotelJson.getAsJsonObject("location").get("location").getAsString();
                        String lng = hotelJson.getAsJsonObject("location").get("lng").getAsString();

                        runOnUiThread(() -> {
                            setupUI(imgurl, name, description, price, amenities);
                            setupBottomSheetDialog(price, mobile, lat, lng);
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(HotelSingleView.this, "Failed to load hotel data", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(HotelSingleView.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(HotelSingleView.this, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void setupUI(String imgurl, String name, String description, String price, String amenities) {
        ImageView imgv1 = findViewById(R.id.imageView21);
        TextView title = findViewById(R.id.textView19);
        TextView description2 = findViewById(R.id.htext);
        TextView amenit = findViewById(R.id.textView30);
        TextView price2 = findViewById(R.id.textView23);

        Glide.with(HotelSingleView.this)
                .load(imgurl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(imgv1);

        title.setText(name);
        description2.setText(description);
        price2.setText("Room Price - Rs. " + price);
        amenit.setText(amenities);
    }

    private void setupBottomSheetDialog(String price, String mobile, String lat, String lng) {

        FloatingActionButton fab = findViewById(R.id.hfloatingActionButton);
        fab.setOnClickListener(view -> {
            BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(HotelSingleView.this);
            View hbs = LayoutInflater.from(HotelSingleView.this).inflate(R.layout.bottom_sheet_single_hotel, null);

            qrt = hbs.findViewById(R.id.hqty);
            ticketsp = hbs.findViewById(R.id.textView26);
            ticketsp.setText("Per Day Room Price : Rs. " + price);

            CardView phone = hbs.findViewById(R.id.cardView5);
            phone.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (mobile != null && !mobile.isEmpty()) {

                        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + mobile)));

                    } else {
                        Toast.makeText(HotelSingleView.this, "Invalid phone number", Toast.LENGTH_SHORT).show();
                    }
                }
            });


            CardView cv = hbs.findViewById(R.id.getmap);
            cv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent i = new Intent(HotelSingleView.this, LoadMap.class);
                    i.putExtra("lat", lat);
                    i.putExtra("lng", lng);
                    startActivity(i);
                }
            });

            qrt.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int start, int before, int after) {
                }

                @Override
                public void onTextChanged(CharSequence charSequence, int start, int before, int after) {
                    try {
                        if (charSequence.length() > 0) {
                            qty = Integer.parseInt(charSequence.toString());
                            newPrice = Double.parseDouble(price) * qty;
                            setRoomPrices();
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

            setupDateAndTimePickers(hbs);
            setupPaymentButton(hbs);

            bottomSheetDialog.setContentView(hbs);
            bottomSheetDialog.show();
        });
    }

    private void setupDateAndTimePickers(View hbs) {
        newhbs = hbs;

        onbText = hbs.findViewById(R.id.onbText);
        onbText.setOnClickListener(view -> showDatePicker(onbText));

        onbtText = hbs.findViewById(R.id.onbTimeText);
        onbtText.setOnClickListener(view -> showTimePicker(onbtText));

        outText = hbs.findViewById(R.id.outText);
        outText.setOnClickListener(view -> showDatePicker(outText));

        outtText = hbs.findViewById(R.id.outTimeText);
        outtText.setOnClickListener(view -> showTimePicker(outtText));
    }

    private int calculateRoomPrice() {

        if (!onbText.getText().toString().isEmpty() && !onbtText.getText().toString().isEmpty() && !outText.getText().toString().isEmpty() && !outtText.getText().toString().isEmpty()) {

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            try {

                String dateTime1 = onbText.getText() + " " + onbtText.getText();
                String dateTime2 = outText.getText() + " " + outtText.getText();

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

    private void setRoomPrices() {
        if (calculateRoomPrice() >= 1) {
            calculateprice = newPrice * calculateRoomPrice();
            ticketsp.setText("Total Price Is :" + String.valueOf(calculateprice));
        } else {
            ticketsp.setText("There is an Error With Date Range");
        }

    }

    private static void resetCalendarTime(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }


    private void showDatePicker(EditText dateEditText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(HotelSingleView.this);
        View dialogView = getLayoutInflater().inflate(R.layout.calender_dialog, null);
        CalendarView calendarView = dialogView.findViewById(R.id.calendarView);
        calendarView.setMinDate(System.currentTimeMillis() - 1000);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            dialog.dismiss();
            String selectedDate = year + "-" + (month + 1) + "-" + dayOfMonth;
            dateEditText.setText(selectedDate);
            setRoomPrices();
        });

        dialog.show();
    }

    private void showTimePicker(EditText timeEditText) {

        AlertDialog.Builder builder = new AlertDialog.Builder(HotelSingleView.this);
        View dialogView = getLayoutInflater().inflate(R.layout.time_picker_dialog, null);
        TimePicker timePicker = dialogView.findViewById(R.id.timePicker);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        dialog.setOnCancelListener(dialogInterface -> {
            String selectedTime = timePicker.getHour() + ":" + String.format("%02d", timePicker.getMinute());
            timeEditText.setText(selectedTime);
            setRoomPrices();
        });

        dialog.show();
    }

    private void setupPaymentButton(View hbs) {
        hbs.findViewById(R.id.button8).setOnClickListener(view -> {
            if (validateInputs()) {
                SharedPreferences sharedPreferences = getSharedPreferences("TourEase", Context.MODE_PRIVATE);
                String userDataJson = sharedPreferences.getString("UserData", "");

                if (!userDataJson.isEmpty()) {
                    Gson gson = new Gson();
                    Type type = new TypeToken<HashMap<String, Object>>() {
                    }.getType();
                    HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

                    if (userData != null && userData.containsKey("Id")) {
                        String id = (String) userData.get("Id");
                        String uname = (String) userData.get("name");
                        String email = (String) userData.get("email");
                        String mobileNumber = (String) userData.get("mobile");

                        InitiatePayment(uname, hotelid, id, mobileNumber, email);
                    } else {
                        Toast.makeText(HotelSingleView.this, "User  data error", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(HotelSingleView.this, "User  data not found", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean validateInputs() {

        EditText onbText = newhbs.findViewById(R.id.onbText);
        ondate = onbText.getText().toString();

        EditText onbtText = newhbs.findViewById(R.id.onbTimeText);
        ontime = onbtText.getText().toString();

        EditText outText = newhbs.findViewById(R.id.outText);
        outdate = outText.getText().toString();

        EditText outtText = newhbs.findViewById(R.id.outTimeText);
        outtime = outtText.getText().toString();

        if (qrt.getText().toString().isEmpty() || Integer.parseInt(qrt.getText().toString()) <= 0) {
            Toast.makeText(this, "Invalid Room Quantity", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (ondate == null || ondate.isEmpty()) {
            Toast.makeText(this, "Invalid Onboarding Date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (ontime == null || ontime.isEmpty()) {
            Toast.makeText(this, "Invalid Onboarding Time", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (outdate == null || outdate.isEmpty()) {
            Toast.makeText(this, "Invalid Leaving Date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (outtime == null || outtime.isEmpty()) {
            Toast.makeText(this, "Invalid Leaving Time", Toast.LENGTH_SHORT).show();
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
        req.getItems().add(new Item(null, "Hotel Booking", qty, calculateprice));

        Intent intent = new Intent(this, PHMainActivity.class);
        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

        payHereLauncher.launch(intent);

//        InitPreapprovalRequest req = new InitPreapprovalRequest();
//
//        req.setMerchantId("1222559");       // Merchant ID
//        req.setOrderId(UUID.randomUUID().toString());        // Unique Reference ID
//        req.setCurrency("LKR");             // Currency code of future payments
//        req.setItemsDescription("Hotel Booking for " + hotelId);
//        req.setCustom1("Enjoy Your Journey");
//        req.getCustomer().setFirstName(uname);
//        req.getCustomer().setLastName("No");
//        req.getCustomer().setEmail(userEmail);
//        req.getCustomer().setPhone(userMobile);
//        req.getCustomer().getAddress().setAddress("No.01, Galle Road,");
//        req.getCustomer().getAddress().setCity("Colombo");
//        req.getCustomer().getAddress().setCountry("Sri Lanka");
//
//        req.setNotifyUrl("https://tourease.com");
//
//        Intent intent = new Intent(this, PHMainActivity.class);
//        intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
//        PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
//
//        payHereLauncher.launch(intent);
    }

    private void saveOrder() {

        if (uid != null && !uid.isEmpty()) {
            OkHttpClient okHttpClient = new OkHttpClient();

            String url = "http://192.168.8.103:8080/TourEaseNew/SaveOrder?id=" + uid + "&list=hotel&pid=" + hotelid + "&qty=" + qty + "&onbdate=" + onbText.getText().toString() + "&onbtime=" + onbtText.getText().toString() + "&outdate=" + outText.getText().toString() + "&outtime=" + outtText.getText().toString();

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
                                Toast.makeText(HotelSingleView.this, "Reservation placed successfully", Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            runOnUiThread(() -> Toast.makeText(HotelSingleView.this, "Failed to save order", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Log.e("TourEase", "Error: " + resp.code());
                            Toast.makeText(HotelSingleView.this, "Error fetching data", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> Toast.makeText(HotelSingleView.this, "Network error", Toast.LENGTH_SHORT).show());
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

    private void shareHotelDetails() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out this hotel!");
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }
}