package com.example.tourease;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.MODE_PRIVATE;

import static androidx.core.content.ContextCompat.registerReceiver;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.hardware.Sensor;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;  // Use the correct Toolbar import
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import Model.EventCardBeen;
import Model.HotelCardBeen;
import Model.NumbersBeen;
import Model.PlaceCardBean;
import Model.TourGuideCard;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class FragmentHome extends Fragment {

//    checkInternet networkChangeReceiver = new checkInternet(requireActivity());


    private ImageView imageView;
    private ActivityResultLauncher<Intent> galleryLauncher;

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    private final String Imageuri = null;

    private RecyclerView placesRecyclerView;
    private RecyclerView hotelsRecyclerView;
    private RecyclerView eventsRecyclerView;
    private RecyclerView travelGuidesRecyclerView;

    private ArrayList<PlaceCardBean> placeList = new ArrayList<>();
    private ArrayList<HotelCardBeen> hotelList = new ArrayList<>();
    private ArrayList<EventCardBeen> eventList = new ArrayList<>();
    private ArrayList<TourGuideCard> travelGuideList = new ArrayList<>();

    private ProgressBar progressBar;
    private ConstraintLayout mainLayout;

    private String userId;

    private static final String API_URL = "https://v6.exchangerate-api.com/v6/c28c7e70250c3056231d5953/latest/LKR";

    private Spinner spinnerCurrencies;
    private EditText etAmount;
    private TextView tvConvertedAmount;
    private JsonObject exchangeRates;
    private final OkHttpClient client = new OkHttpClient();



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

//        networkChangeReceiver = new checkInternet(requireActivity());
//        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
//        requireActivity().registerReceiver(networkChangeReceiver, filter);


        if (getActivity() != null) {
            getActivity().getWindow().setStatusBarColor(ContextCompat.getColor(requireContext(), R.color.status_bar_color));
        }

        try {
            InitializeDb db = new InitializeDb(getContext());

            db.insertNumber("Police Emergency Hotline", "118 or 119");
            db.insertNumber("Ambulance and Fire Brigade", "110");
            db.insertNumber("Tourist Police", "+94 11 242 1052");
            db.insertNumber("National Tourist Information Centre", "+94 11 243 7055");
            db.insertNumber("Sri Lanka Tourism 24-hour Hotline", "1912");
            db.insertNumber("Accident Service - National Hospital", "+94 11 269 1111");
            db.insertNumber("Emergency Medical Assistance - Suwasariya", "1990");
            db.insertNumber("Fire and Rescue", "+94 11 242 2222");
            db.insertNumber("Maritime Search and Rescue", "+94 11 244 5368");
            db.insertNumber("Airport Duty Office - Bandaranaike International Airport", "+94 11 226 4444");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        Toolbar toolbar = view.findViewById(R.id.toolbar);

        placesRecyclerView = view.findViewById(R.id.placesView);
        hotelsRecyclerView = view.findViewById(R.id.hotelsView);
        eventsRecyclerView = view.findViewById(R.id.eventView);
        travelGuidesRecyclerView = view.findViewById(R.id.tourGuidesView);

        progressBar = view.findViewById(R.id.progressBar);
        mainLayout = view.findViewById(R.id.mainLayout);

        progressBar.setVisibility(View.VISIBLE);
        mainLayout.setVisibility(View.GONE);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                progressBar.setVisibility(View.GONE);
                mainLayout.setVisibility(View.VISIBLE);
            }
        }, 3000);


        fetchData();

        try {
            SharedPreferences sharedPreferences = requireContext().getSharedPreferences("TourEase", MODE_PRIVATE);
            String userDataJson = sharedPreferences.getString("UserData", "");

            if (!userDataJson.isEmpty()) {
                Gson gson = new Gson();

                Type type = new TypeToken<HashMap<String, Object>>() {
                }.getType();

                HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

                if (userData != null) {

                    String name = userData.containsKey("name") ? (String) userData.get("name") : "";
                    // String email = userData.containsKey("email") ? (String) userData.get("email") : "";

                    TextView emailView = view.findViewById(R.id.textView3);
                    emailView.setText(name);

                    TextView greetingText = view.findViewById(R.id.textView5);
                    String currentPeriod = getTimeOfDay();

                    switch (currentPeriod) {
                        case "Morning":
                            greetingText.setText("Good Morning!");
                            break;
                        case "Afternoon":
                            greetingText.setText("Good Afternoon!");
                            break;
                        case "Evening":
                            greetingText.setText("Good Evening!");
                            break;
                        default:
                            greetingText.setText("Good Night!");
                    }
                }
            }
        } catch (Exception e) {
            Log.e("FragmentError", "Error retrieving user data: " + e.getMessage());
        }

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri selectedImageUri = result.getData().getData();
                imageView.setImageURI(selectedImageUri);
            }
        });

        if (toolbar != null) {
            toolbar.setOverflowIcon(ContextCompat.getDrawable(getContext(), R.drawable.menu));

            toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    if (item.getItemId() == R.id.action_Profile) {

                        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
                        View v1 = LayoutInflater.from(getContext()).inflate(R.layout.profile, null);
                        ImageView img1 = v1.findViewById(R.id.imageView15);
                        imageView = img1;


                        img1.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view1) {

                                openGallery();

                            }
                        });
                        bottomSheetDialog.setContentView(v1);
                        bottomSheetDialog.show();

                    } else if (item.getItemId() == R.id.currency_converter) {

                        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
                        View v1 = LayoutInflater.from(getContext()).inflate(R.layout.currency_converter, null);

                        spinnerCurrencies = v1.findViewById(R.id.spinner2);

                        EditText amount = v1.findViewById(R.id.lkramount);
                        loadCurrencies();

                        Button convert = v1.findViewById(R.id.button12);
                        convert.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {

                                String rate = amount.getText().toString();
                                String curr = spinnerCurrencies.getSelectedItem().toString();

                                if (exchangeRates != null) {

                                    if (rate.isEmpty()) {
                                        getActivity().runOnUiThread(() -> {
                                            Toast.makeText(requireContext(), "Add Any Amount", Toast.LENGTH_SHORT).show();
                                        });
                                    } else {
                                        double am = Double.parseDouble(rate);
                                        double realAmount = exchangeRates.get(curr).getAsDouble();

                                        double convertedAmount = am * realAmount;

                                        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                                        View dialogView = getLayoutInflater().inflate(R.layout.currency_model, null);

                                        TextView txt1 = dialogView.findViewById(R.id.convertcurrency);
                                        TextView txt2 = dialogView.findViewById(R.id.convertdate);
                                        TextView txt3 = dialogView.findViewById(R.id.textView48);
                                        TextView txt4 = dialogView.findViewById(R.id.textView49);

                                        builder.setView(dialogView);
                                        AlertDialog dialog = builder.create();

                                        txt1.setText("LKR to " + curr);

                                        Date d = new Date();
                                        String format = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(d);

                                        txt2.setText(format);

                                        txt3.setText("LKR Amount : " + rate);
                                        txt4.setText(curr + " Amount : " + String.valueOf(convertedAmount));


                                        dialog.show();
//                                        getActivity().runOnUiThread(() -> {
//                                            Toast.makeText(requireContext(), String.valueOf(convertedAmount), Toast.LENGTH_SHORT).show();
//                                        });
                                    }
                                }
                            }
                        });

//                        ImageView img1 = v1.findViewById(R.id.imageView15);
//                        imageView = img1;
//
//
//                        img1.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View view1) {
//
//                                openGallery();
//
//                            }
//                        });
                        bottomSheetDialog.setContentView(v1);
                        bottomSheetDialog.show();

                    } else if (item.getItemId() == R.id.safety) {

                        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                        View dialogView = getLayoutInflater().inflate(R.layout.safety_model, null);

                        RecyclerView r = dialogView.findViewById(R.id.sfmr);

                        List<NumbersBeen> num = new InitializeDb(getContext()).getAllNumbers();

                        r.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        r.setAdapter(new NumbersViewAdapter(getActivity(),num));

                        builder.setView(dialogView);
                        AlertDialog dialog = builder.create();

                        dialog.show();

                    } else if (item.getItemId() == R.id.action_logout) {
                        Logout();
                    }
                    return false;
                }
            });
        }

    }


    private void Logout() {
        SharedPreferences sharedPreferences = getContext().getSharedPreferences("TourEase", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        getActivity().finish();
        getContext().startActivity(new Intent(getContext(), Carousal.class));
    }

    private void loadCurrencies() {

        Request request = new Request.Builder()
                .url(API_URL)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) return;

                String responseData = response.body().string();
                Gson gson = new Gson();
                JsonObject jsonObject = gson.fromJson(responseData, JsonObject.class);

                exchangeRates = jsonObject.getAsJsonObject("conversion_rates");

                List<String> currencyList = new ArrayList<>();

                for (Map.Entry<String, ?> entry : exchangeRates.entrySet()) {

                    if (entry.getKey() != "LKR") {
                        currencyList.add(entry.getKey());
                    }

                }

                getActivity().runOnUiThread(() -> {
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), R.layout.spinner_dropdown, currencyList);
                    spinnerCurrencies.setAdapter(adapter);
                });
            }
        });
    }

    private void fetchData() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("TourEase", Context.MODE_PRIVATE);
        String userDataJson = sharedPreferences.getString("UserData", "");

        if (!userDataJson.isEmpty()) {
            Gson gson = new Gson();
            Type type = new TypeToken<HashMap<String, Object>>() {
            }.getType();
            HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

            if (userData != null && userData.containsKey("Id")) {

                userId = (String) userData.get("Id");

                Log.i("TourEase New", userId);

                OkHttpClient okHttpClient = new OkHttpClient();

                String url = "http://192.168.8.103:8080/TourEaseNew/DataRetrieval?id=" + userId;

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
                                Log.i("Data", responseText);
                                populateData(jsonResponse);
                            } else {
                                getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Failed to retrieve data", Toast.LENGTH_SHORT).show());
                            }
                        } else {
                            getActivity().runOnUiThread(() -> {
                                Log.e("TourEase", "Error: " + resp.code());
                                Toast.makeText(requireContext(), "Error fetching data", Toast.LENGTH_SHORT).show();
                            });
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                        getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Network error", Toast.LENGTH_SHORT).show());
                    }
                }).start();
            }
        }
    }

    public void handleWatchlist(String list, String lid, int position, Object been) {

        if (userId != null) {


            OkHttpClient okHttpClient = new OkHttpClient();

            String url = "http://192.168.8.103:8080/TourEaseNew/AddWatchlist?id=" + userId + "&list=" + list + "&lid=" + lid;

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

                        boolean success = jsonResponse.get("isSuccess").getAsBoolean();

                        if (success) {
                            if (list.equals("place")) {
                                PlaceCardBean pc = (PlaceCardBean) been;

                                pc.setSaved(!pc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((PlaceCardViewAdapter) placesRecyclerView.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("hotel")) {
                                HotelCardBeen hc = (HotelCardBeen) been;

                                hc.setSaved(!hc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((HotelCardViewAdapter) hotelsRecyclerView.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("guide")) {
                                TourGuideCard pc = (TourGuideCard) been;

                                pc.setSaved(!pc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((TourCardViewAdapter) travelGuidesRecyclerView.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("events")) {
                                EventCardBeen hc = (EventCardBeen) been;

                                hc.setSaved(!hc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((EventCardViewAdapter) eventsRecyclerView.getAdapter()).notifyItemChanged(position);
                                });
                            }

                        } else {
                            getActivity().runOnUiThread(() ->
                                    Toast.makeText(requireContext(), "Failed to update watchlist", Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        getActivity().runOnUiThread(() -> {
                            Log.e("TourEase", "Error: " + resp.code());
                            Toast.makeText(requireContext(), "Error fetching data", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Network error", Toast.LENGTH_SHORT).show());
                }
            }).start();
        }
    }

    private void populateData(JsonObject jsonResponse) {

        try {
            Gson gson = new Gson();

            JsonArray placesArray = jsonResponse.getAsJsonArray("places");
            for (JsonElement element : placesArray) {
                JsonObject placeJson = element.getAsJsonObject();

                int id = placeJson.get("id").getAsInt();
                JsonObject img = placeJson.getAsJsonObject("image");
                String imgurl = img.get("path").getAsString();
                String price = placeJson.get("ticketPrice").getAsString();
                String name = placeJson.get("name").getAsString();
                boolean watchlist = placeJson.get("watchlist").getAsBoolean();

                placeList.add(new PlaceCardBean(id, watchlist, imgurl, name, "Rs." + price));
            }
            JsonArray hotelsArray = jsonResponse.getAsJsonArray("hotels");
            for (JsonElement element : hotelsArray) {
                JsonObject hotelJson = element.getAsJsonObject();

                int id = hotelJson.get("id").getAsInt();
                JsonObject img = hotelJson.getAsJsonObject("image");
                String imgurl = img.get("path").getAsString();
                String price = hotelJson.get("price").getAsString();
                String name = hotelJson.get("name").getAsString();
                String ame = hotelJson.get("amenities").getAsString();
                boolean watchlist = hotelJson.get("watchlist").getAsBoolean();

                hotelList.add(new HotelCardBeen(imgurl, name, "12 Reviews", ame, "Rs." + price, id, watchlist));
            }

            JsonArray guideArray = jsonResponse.getAsJsonArray("travelGuides");
            for (JsonElement element : guideArray) {
                JsonObject guideJson = element.getAsJsonObject();

                int id = guideJson.get("id").getAsInt();
                JsonObject img = guideJson.getAsJsonObject("image");
                String imgurl = img.get("path").getAsString();
                String price = guideJson.get("price").getAsString();
                String name = guideJson.get("name").getAsString();
                JsonObject lan = guideJson.getAsJsonObject("language");
                String language = lan.get("language").getAsString();
                JsonObject district = guideJson.getAsJsonObject("district");
                String distric = district.get("district").getAsString();
                boolean watchlist = guideJson.get("watchlist").getAsBoolean();

                travelGuideList.add(new TourGuideCard(id, imgurl, name, distric, language, price, watchlist));
            }

            JsonArray eventsArray = jsonResponse.getAsJsonArray("events");
            for (JsonElement element : eventsArray) {
                JsonObject eventJson = element.getAsJsonObject();

                int id = eventJson.get("id").getAsInt();
                JsonObject img = eventJson.getAsJsonObject("image");
                String imgurl = img.get("path").getAsString();
                String price = eventJson.get("price").getAsString();
                String name = eventJson.get("name").getAsString();
                String date = eventJson.get("dateTime").getAsString();
                boolean watchlist = eventJson.get("watchlist").getAsBoolean();

                eventList.add(new EventCardBeen(id, watchlist, imgurl, price, name, date));
            }

            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    setupRecyclerViews();
                });
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private void setupRecyclerViews() {
        placesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        placesRecyclerView.setAdapter(new PlaceCardViewAdapter(placeList, getActivity(), this));

        hotelsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        hotelsRecyclerView.setAdapter(new HotelCardViewAdapter(hotelList, getActivity(), this));

        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        eventsRecyclerView.setAdapter(new EventCardViewAdapter(eventList, getActivity(), this));

        travelGuidesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        travelGuidesRecyclerView.setAdapter(new TourCardViewAdapter(travelGuideList, getActivity(), this));
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    public String getTimeOfDay() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY); // 24-hour format (0-23)

        if (hour >= 5 && hour < 12) {
            return "Morning";
        } else if (hour >= 12 && hour < 17) {
            return "Afternoon";
        } else if (hour >= 17 && hour < 21) {
            return "Evening";
        } else {
            return "Night";
        }
    }
}

class checkInternet extends BroadcastReceiver {

    private WeakReference<Activity> activityRef;

    public checkInternet(Activity activity) {
        activityRef = new WeakReference<>(activity);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Activity activity = activityRef.get();
        if (activity != null) {
            if (isInternetAvailable(context)) {
                Log.d("NetworkChangeReceiver", "Internet is available");
                activity.runOnUiThread(() -> {
                    Toast.makeText(context, "Connection is Ok", Toast.LENGTH_SHORT).show();
                });
            } else {
                Log.d("NetworkChangeReceiver", "Internet is not available");
                activity.runOnUiThread(() -> {
                    Toast.makeText(context, "Connection is Not Ok", Toast.LENGTH_SHORT).show();
                });
            }
        }
    }

    private boolean isInternetAvailable(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }
}

class NumbersViewAdapter extends RecyclerView.Adapter<NumbersViewHolder> {
    private List<NumbersBeen> n = null;
    private Activity ac;


    public NumbersViewAdapter(Activity ac,List<NumbersBeen> nu) {
        this.n = nu;
        this.ac = ac;

    }

    @NonNull
    @Override
    public NumbersViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.numbers_lay, parent, false);

        return new NumbersViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NumbersViewHolder holder, int position) {

        NumbersBeen nb = n.get(position);

//        int pos = position;
//
//        Glide.with(ac)
//                .load(pcb.getImgId())
//                .transition(DrawableTransitionOptions.withCrossFade())
//                .into(holder.imgv);

        // holder.imgv.setImageResource(pcb.getImgId());
        holder.tags.setText(nb.getName()+"-"+nb.getNumber());

    }

    @Override
    public int getItemCount() {
        return n.size();
    }
}

class NumbersViewHolder extends RecyclerView.ViewHolder {


    TextView tags;



    public NumbersViewHolder(@NonNull View itemView) {
        super(itemView);

        tags = itemView.findViewById(R.id.textView50);

    }
}

class PlaceCardViewAdapter extends RecyclerView.Adapter<PlaceCardViewHolder> {
    private ArrayList<PlaceCardBean> placeCardBeanArrayList;
    private Activity ac;

    private FragmentHome fr;

    public PlaceCardViewAdapter(ArrayList<PlaceCardBean> placeCardBeanArrayList, Activity ac, FragmentHome fr) {
        this.placeCardBeanArrayList = placeCardBeanArrayList;
        this.ac = ac;
        this.fr = fr;
    }

    @NonNull
    @Override
    public PlaceCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.trending_places_card, parent, false);

        return new PlaceCardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceCardViewHolder holder, int position) {
        PlaceCardBean pcb = placeCardBeanArrayList.get(position);

        int pos = position;

        Glide.with(ac)
                .load(pcb.getImgId())
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imgv);

        // holder.imgv.setImageResource(pcb.getImgId());
        holder.plaeName.setText(pcb.getName());
        holder.location.setText(pcb.getLocation());
        holder.imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ac, PlaceSingleView.class);
                i.putExtra("id", pcb.getId());
                ac.startActivity(i);
            }
        });
        if (pcb.isSaved()) {
            holder.saveIcon.setImageResource(R.drawable.heart);
        } else {
            holder.saveIcon.setImageResource(R.drawable.heart2);
        }
        holder.saveIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (fr != null) {
                    fr.handleWatchlist("place", String.valueOf(pcb.getId()), pos, pcb);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return placeCardBeanArrayList.size();
    }
}

class PlaceCardViewHolder extends RecyclerView.ViewHolder {

    ImageView imgv;
    TextView plaeName;
    TextView location;

    ImageView saveIcon;

    public PlaceCardViewHolder(@NonNull View itemView) {
        super(itemView);

        imgv = itemView.findViewById(R.id.peimg);
        plaeName = itemView.findViewById(R.id.tName);
        location = itemView.findViewById(R.id.amenities);
        saveIcon = itemView.findViewById(R.id.imageView9);
    }
}

class HotelCardViewAdapter extends RecyclerView.Adapter<HotelCardViewHolder> {
    private ArrayList<HotelCardBeen> hotelCardBeanArrayList;
    private Activity ac;

    private FragmentHome fr;

    public HotelCardViewAdapter(ArrayList<HotelCardBeen> hotelCardBeanArrayList, Activity ac, FragmentHome fr) {
        this.hotelCardBeanArrayList = hotelCardBeanArrayList;
        this.ac = ac;
        this.fr = fr;
    }


    @NonNull
    @Override
    public HotelCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.hotels_card, parent, false);

        return new HotelCardViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull HotelCardViewHolder holder, int position) {
        HotelCardBeen pcb = hotelCardBeanArrayList.get(position);
        int pos = position;

        Glide.with(ac)
                .load(pcb.getHimgid())
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imgv);

        holder.hName.setText(pcb.getHname());
        holder.hReviews.setText(pcb.getHreviwes());
        holder.hPrice.setText(pcb.gethPrice());
        holder.hamenities.setText(pcb.getHamenities());
        holder.imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ac, HotelSingleView.class);
                i.putExtra("id", pcb.getId());
                ac.startActivity(i);
            }
        });

        if (pcb.isSaved()) {
            holder.saveIcon.setImageResource(R.drawable.heart);
        } else {
            holder.saveIcon.setImageResource(R.drawable.heart2);
        }
        holder.saveIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (fr != null) {
                    fr.handleWatchlist("hotel", String.valueOf(pcb.getId()), pos, pcb);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return hotelCardBeanArrayList.size();
    }
}

class HotelCardViewHolder extends RecyclerView.ViewHolder {

    ImageView imgv;
    TextView hName;
    TextView hamenities;

    TextView hPrice;

    TextView hReviews;

    ImageView saveIcon;

    public HotelCardViewHolder(@NonNull View itemView) {
        super(itemView);

        imgv = itemView.findViewById(R.id.eimg);
        hName = itemView.findViewById(R.id.tName);
        hamenities = itemView.findViewById(R.id.amenities);
        hPrice = itemView.findViewById(R.id.hotelPrice);
        hReviews = itemView.findViewById(R.id.tReviews);
        saveIcon = itemView.findViewById(R.id.imageView4);
    }
}

class TourCardViewAdapter extends RecyclerView.Adapter<TourCardViewHolder> {
    private ArrayList<TourGuideCard> tourGuideCardArrayList;
    private Activity ac;

    private FragmentHome fr;

    public TourCardViewAdapter(ArrayList<TourGuideCard> tourGuideCardArrayList, Activity ac, FragmentHome fr) {
        this.tourGuideCardArrayList = tourGuideCardArrayList;
        this.ac = ac;
        this.fr = fr;
    }


    @NonNull
    @Override
    public TourCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.res_card, parent, false);

        return new TourCardViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull TourCardViewHolder holder, int position) {

        TourGuideCard tgc = tourGuideCardArrayList.get(position);

        int pos = position;

        Glide.with(ac)
                .load(tgc.getImgId())
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imgv);

        holder.tName.setText(tgc.getName());
        holder.tReviews.setText("Rs." + tgc.getReviews());
        if (tgc.isSaved()) {
            holder.saveIcon.setImageResource(R.drawable.heart);
        } else {
            holder.saveIcon.setImageResource(R.drawable.heart2);
        }
        holder.saveIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (fr != null) {
                    fr.handleWatchlist("guide", String.valueOf(tgc.getId()), pos, tgc);
                }
            }
        });
        holder.tbdaynlocation.setText(tgc.getBirth());
        holder.tlanguages.setText(tgc.getLanguages());
        holder.imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ac, TourGuideSingleView.class);
                i.putExtra("id", tgc.getId());
                ac.startActivity(i);
            }
        });

    }

    @Override
    public int getItemCount() {
        return tourGuideCardArrayList.size();
    }
}

class TourCardViewHolder extends RecyclerView.ViewHolder {

    ImageView imgv;
    TextView tName;
    TextView tlanguages;

    TextView tbdaynlocation;

    TextView tReviews;

    ImageView saveIcon;

    public TourCardViewHolder(@NonNull View itemView) {
        super(itemView);

        imgv = itemView.findViewById(R.id.eimg);
        tName = itemView.findViewById(R.id.tName);
        tlanguages = itemView.findViewById(R.id.tLanguages);
        tbdaynlocation = itemView.findViewById(R.id.tLocation);
        tReviews = itemView.findViewById(R.id.tReviews);
        saveIcon = itemView.findViewById(R.id.imageView6);
    }
}

class EventCardViewAdapter extends RecyclerView.Adapter<EventCardViewHolder> {
    private ArrayList<EventCardBeen> eventCardBeenArrayList;
    private Activity ac;

    private FragmentHome fr;

    public EventCardViewAdapter(ArrayList<EventCardBeen> eventCardBeenArrayList1, Activity ac, FragmentHome fr) {
        this.eventCardBeenArrayList = eventCardBeenArrayList1;
        this.ac = ac;
        this.fr = fr;

    }


    @NonNull
    @Override
    public EventCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.events_calender, parent, false);

        return new EventCardViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull EventCardViewHolder holder, int position) {

        EventCardBeen ecb = eventCardBeenArrayList.get(position);

        int pos = position;

        //  holder.imgv.setImageResource(ecb.getImgId());
        Glide.with(ac)
                .load(ecb.getImgId())
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imgv);

        holder.eName.setText(ecb.getTitle());
        holder.eventPart.setText("Rs." + ecb.getParticipents());
        holder.eDate.setText(ecb.getDate());
        holder.imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ac, EventsSingleView.class);
                i.putExtra("id", ecb.getId());
                ac.startActivity(i);
            }
        });
        if (ecb.isSaved()) {
            holder.saveIcon.setImageResource(R.drawable.heart);
        } else {
            holder.saveIcon.setImageResource(R.drawable.heart2);
        }
        holder.saveIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (fr != null) {
                    fr.handleWatchlist("events", String.valueOf(ecb.getId()), pos, ecb);
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return eventCardBeenArrayList.size();
    }
}

class EventCardViewHolder extends RecyclerView.ViewHolder {

    ImageView imgv;
    TextView eName;
    TextView eventPart;

    TextView eDate;

    ImageView saveIcon;


    public EventCardViewHolder(@NonNull View itemView) {
        super(itemView);

        imgv = itemView.findViewById(R.id.eimg);
        eName = itemView.findViewById(R.id.eTitle);
        eventPart = itemView.findViewById(R.id.participents);
        eDate = itemView.findViewById(R.id.eDate);
        saveIcon = itemView.findViewById(R.id.saveIcon);
    }
}

class InitializeDb extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "NumbersDB";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NUMBERS = "numbers";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_NUMBER = "number";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NUMBERS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT, " +
                    COLUMN_NUMBER + " TEXT)";

    public InitializeDb(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_NUMBERS);
        onCreate(sqLiteDatabase);
    }

    public boolean insertNumber(String name, String number) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NUMBERS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        if (count <= 10) {
            values.put(COLUMN_NAME, name);
            values.put(COLUMN_NUMBER, number);

            long result = db.insert(TABLE_NUMBERS, null, values);
            db.close();
            return result != -1;
        }
        return true;
    }

    public List<NumbersBeen> getAllNumbers() {
        List<NumbersBeen> numberList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NUMBERS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String number = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NUMBER));

                numberList.add(new NumbersBeen(id,name,number));

            } while (cursor.moveToNext());
        }
        cursor.close();
        return numberList;
    }
}