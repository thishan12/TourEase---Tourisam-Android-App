package com.example.tourease;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.mohammedalaa.seekbar.DoubleValueSeekBarView;
import com.mohammedalaa.seekbar.OnDoubleValueSeekBarChangeListener;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import Model.District;
import Model.EventCardBeen;
import Model.HotelCardBeen;
import Model.Language;
import Model.PlaceCardBean;
import Model.TourGuideCard;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


public class FragmentOffers extends Fragment {

    private String userId;

    private ArrayList<Language> langList = new ArrayList<>();

    private ArrayList<District> disList = new ArrayList<>();

    private AutoCompleteTextView acp;

    private AutoCompleteTextView acp1;

    private String list = "hotel";

    private String searchkeys = "";

    private String pricestarts = "";
    private String priceends = "";
    private String districtss = "";
    private String languages = "";

    private ArrayList<Object> arrList = new ArrayList<>();

    private RecyclerView rcv = null;

    private BottomSheetDialog bsd = null;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_offers, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rcv = view.findViewById(R.id.searchReView);
        Toolbar toolbar = view.findViewById(R.id.toolbar3);

        if (toolbar != null) {
            toolbar.setOverflowIcon(ContextCompat.getDrawable(getContext(), R.drawable.menu));

            toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    if (item.getItemId() == R.id.action_Profile) {

                        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
                        bottomSheetDialog.setContentView(R.layout.profile);
                        bottomSheetDialog.show();

                    }
                    return false;
                }
            });
        }

        view.findViewById(R.id.button5).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view1) {

                bsd = new BottomSheetDialog(requireContext());
                View v1 = LayoutInflater.from(getContext()).inflate(R.layout.bsheet, null);
                DoubleValueSeekBarView dbs = v1.findViewById(R.id.seekBar2);
                dbs.setOnRangeSeekBarViewChangeListener(new OnDoubleValueSeekBarChangeListener() {
                    @Override
                    public void onValueChanged(@Nullable DoubleValueSeekBarView doubleValueSeekBarView, int i, int i1, boolean b) {
                        TextView tv = v1.findViewById(R.id.textView13);
                        pricestarts = String.valueOf(i);
                        priceends = String.valueOf(i1);

                        tv.setText("Min Val - Rs." + String.valueOf(i) + " - Max Val - Rs." + String.valueOf(i1));
                    }

                    @Override
                    public void onStartTrackingTouch(@Nullable DoubleValueSeekBarView doubleValueSeekBarView, int i, int i1) {

                    }

                    @Override
                    public void onStopTrackingTouch(@Nullable DoubleValueSeekBarView doubleValueSeekBarView, int i, int i1) {

                    }
                });

                v1.findViewById(R.id.button4).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (bsd != null) {

                            String di = acp.getText().toString();
                            String la = acp1.getText().toString();

                            if (!di.equals("Select District")) {
                                for (District district : disList) {
                                    if (district.getDistrict().equalsIgnoreCase(di)) {
                                        if (district.getId() != -1) {
                                            districtss = String.valueOf(district.getId());
                                        }
                                    }
                                }
                            }

                            if (!la.equals("Select Language")) {

                                for (Language language : langList) {
                                    if (language.getLanguage().equalsIgnoreCase(la)) {
                                        if (language.getId() != -1) {
                                            languages = String.valueOf(language.getId());
                                        }
                                    }
                                }

                            }

                            fetchData();
                            bsd.dismiss();
                        }
                    }
                });

                String districts[] = new String[]{};


                ArrayAdapter<String> ard = new ArrayAdapter(getContext(), R.layout.spinner_dropdown, districts);

                acp = v1.findViewById(R.id.autoCompleteTextView);
                acp.setAdapter(ard);
                acp1 = v1.findViewById(R.id.autoCompleteTextView2);
                acp1.setAdapter(ard);

                TextInputLayout lan = v1.findViewById(R.id.lanla);
                TextInputLayout dis = v1.findViewById(R.id.dislay);

                if (list.equals("guide")) {
                    lan.setEnabled(true);
                    dis.setEnabled(true);
                } else {
                    lan.setEnabled(false);
                    dis.setEnabled(false);
                }

                bsd.setContentView(v1);

                bsd.show();

                LoadLanAndDis();

            }
        });


//
        Spinner sp = view.findViewById(R.id.spinner);

        String enviroments[] = new String[]{"Places", "Hotels", "Tour Guides", "Events"};

        ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, enviroments);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);

        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view1, int i, long l) {

                String text = enviroments[i];

                switch (text) {
                    case "Places":
                        list = "place";
                        fetchData();
                        break;
                    case "Hotels":
                        list = "hotel";
                        fetchData();
                        break;
                    case "Tour Guides":
                        list = "guide";
                        fetchData();
                        break;
                    case "Events":
                        list = "events";
                        fetchData();
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                Toast.makeText(getContext(), "You Need To set Environment", Toast.LENGTH_SHORT).show();
            }
        });

        SearchView searchView = view.findViewById(R.id.searchView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {


                searchkeys = newText;

                fetchData();

                return true;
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
                String url = "http://192.168.8.103:8080/TourEaseNew/Search?id=" + userId + "&list=" + list + "&start=" + pricestarts + "&end=" + priceends + "&district=" + districtss + "&language=" + languages + "&keyword=" + searchkeys;

                Log.i("TourEase New", "Fetching data from URL: " + url);

                Request req = new Request.Builder().url(url).build();

                new Thread(() -> {
                    try {
                        Response resp = okHttpClient.newCall(req).execute();
                        if (resp.isSuccessful() && resp.body() != null) {
                            String responseText = resp.body().string();
                            Log.i("TourEase New", "Response: " + responseText);

                            JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();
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
        } else {
            Log.e("TourEase", "User  data is empty");
        }
    }

    public void LoadLanAndDis() {
        OkHttpClient okHttpClient = new OkHttpClient();
        String url = "http://192.168.8.103:8080/TourEaseNew/LoadLanguage";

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
                        Gson gson = new Gson();

                        JsonArray placesArray = jsonResponse.get("lan").getAsJsonArray();
                        List<String> languageNames = new ArrayList<>();

                        for (JsonElement element : placesArray) {
                            JsonObject lanJson = element.getAsJsonObject();
                            int id = lanJson.get("id").getAsInt();
                            String language = lanJson.get("name").getAsString();

                            langList.add(new Language(id, language));
                            languageNames.add(language);
                        }

                        JsonArray disArray = jsonResponse.get("dis").getAsJsonArray();
                        List<String> districtNames = new ArrayList<>();

                        for (JsonElement element : disArray) {
                            JsonObject disJson = element.getAsJsonObject();

                            int id = disJson.get("id").getAsInt();
                            String district = disJson.get("district").getAsString();

                            disList.add(new District(id, district));
                            districtNames.add(district);
                        }

                        requireActivity().runOnUiThread(() -> {

                            ArrayAdapter<String> langAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_dropdown, districtNames);
                            acp.setAdapter(langAdapter);

                            ArrayAdapter<String> disAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_dropdown, languageNames);
                            acp1.setAdapter(disAdapter);
                        });

                    } else {
                        getActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(), "Failed to update languages and districts", Toast.LENGTH_SHORT).show());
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

    private void populateData(JsonObject jsonResponse) {

        try {
            Gson gson = new Gson();

            JsonArray Array = jsonResponse.getAsJsonArray("results");

            if (list.equals("place")) {
                arrList = new ArrayList<>();
                for (JsonElement element : Array) {
                    JsonObject placeJson = element.getAsJsonObject();

                    int id = placeJson.get("id").getAsInt();
                    JsonObject img = placeJson.getAsJsonObject("image");
                    String imgurl = img.get("path").getAsString();
                    String price = placeJson.get("ticketPrice").getAsString();
                    String name = placeJson.get("name").getAsString();
                    boolean watchlist = placeJson.get("watchlist").getAsBoolean();

                    arrList.add(new PlaceCardBean(id, watchlist, imgurl, name, "Rs." + price));
                }

            } else if (list.equals("hotel")) {
                arrList = new ArrayList<>();
                for (JsonElement element : Array) {
                    JsonObject hotelJson = element.getAsJsonObject();

                    int id = hotelJson.get("id").getAsInt();
                    JsonObject img = hotelJson.getAsJsonObject("image");
                    String imgurl = img.get("path").getAsString();
                    String price = hotelJson.get("price").getAsString();
                    String name = hotelJson.get("name").getAsString();
                    String ame = hotelJson.get("amenities").getAsString();
                    boolean watchlist = hotelJson.get("watchlist").getAsBoolean();

                    arrList.add(new HotelCardBeen(imgurl, name, "12 Reviews", ame, "Rs." + price, id, watchlist));
                }

            } else if (list.equals("guide")) {
                arrList = new ArrayList<>();
                for (JsonElement element : Array) {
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

                    arrList.add(new TourGuideCard(id, imgurl, name, distric, language, price, watchlist));
                }

            } else if (list.equals("events")) {
                arrList = new ArrayList<>();

                for (JsonElement element : Array) {
                    JsonObject eventJson = element.getAsJsonObject();

                    int id = eventJson.get("id").getAsInt();
                    JsonObject img = eventJson.getAsJsonObject("image");
                    String imgurl = img.get("path").getAsString();
                    String price = eventJson.get("price").getAsString();
                    String name = eventJson.get("name").getAsString();
                    String date = eventJson.get("dateTime").getAsString();
                    boolean watchlist = eventJson.get("watchlist").getAsBoolean();

                    arrList.add(new EventCardBeen(id, watchlist, imgurl, price, name, date));
                }
            }

            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (list.equals("place")) {

                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new SearchListAdapter(arrList, "place", getActivity(), this));

                    } else if (list.equals("hotel")) {
                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new SearchListAdapter(arrList, "hotel", getActivity(), this));

                    } else if (list.equals("guide")) {
                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new SearchListAdapter(arrList, "guide", getActivity(), this));

                    } else if (list.equals("events")) {
                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new SearchListAdapter(arrList, "events", getActivity(), this));
                    }
                });
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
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
                                    ((SearchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("hotel")) {
                                HotelCardBeen hc = (HotelCardBeen) been;

                                hc.setSaved(!hc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((SearchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("guide")) {
                                TourGuideCard pc = (TourGuideCard) been;

                                pc.setSaved(!pc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((SearchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("events")) {
                                EventCardBeen hc = (EventCardBeen) been;

                                hc.setSaved(!hc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((SearchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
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
}

class SearchListAdapter extends RecyclerView.Adapter<SearchListViewHolder> {
    ArrayList<Object> customArrayList;
    String enviroment;

    Activity ac;
    FragmentOffers fw;

    public SearchListAdapter(ArrayList<Object> customArrayList, String pl, Activity ac, FragmentOffers fw) {
        this.customArrayList = customArrayList;
        this.enviroment = pl;
        this.ac = ac;
        this.fw = fw;
    }

    @NonNull
    @Override
    public SearchListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        Context con = parent.getContext();

        View view;

        if (enviroment.equals("place")) {
            view = LayoutInflater.from(con).inflate(R.layout.trending_places_card, parent, false);
        } else if (enviroment.equals("hotel")) {
            view = LayoutInflater.from(con).inflate(R.layout.hotels_card, parent, false);
        } else if (enviroment.equals("guide")) {
            view = LayoutInflater.from(con).inflate(R.layout.res_card, parent, false);
        } else if (enviroment.equals("events")) {
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.events_calender, parent, false);
        } else {
            view = LayoutInflater.from(con).inflate(R.layout.hotels_card, parent, false);
        }

        return new SearchListViewHolder(view, enviroment);

    }

    @Override
    public void onBindViewHolder(@NonNull SearchListViewHolder holder, int position) {

        if (enviroment.equals("place")) {

            int pos = position;

            PlaceCardBean pcb = (PlaceCardBean) customArrayList.get(position);

            Glide.with(ac)
                    .load(pcb.getImgId())
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .into(holder.imgv);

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
                    if (fw != null) {
                        fw.handleWatchlist("place", String.valueOf(pcb.getId()), pos, pcb);
                    }
                }
            });

        } else if (enviroment.equals("hotel")) {

            HotelCardBeen pcb = (HotelCardBeen) customArrayList.get(position);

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
                    if (fw != null) {
                        fw.handleWatchlist("hotel", String.valueOf(pcb.getId()), pos, pcb);
                    }
                }
            });

        } else if (enviroment.equals("guide")) {

            TourGuideCard tgc = (TourGuideCard) customArrayList.get(position);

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
                    if (fw != null) {
                        fw.handleWatchlist("guide", String.valueOf(tgc.getId()), pos, tgc);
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

        } else if (enviroment.equals("events")) {
            EventCardBeen ecb = (EventCardBeen) customArrayList.get(position);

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
                    if (fw != null) {
                        fw.handleWatchlist("events", String.valueOf(ecb.getId()), pos, ecb);
                    }
                }
            });
        }

    }

    @Override
    public int getItemCount() {
        return customArrayList.size();
    }
}

class SearchListViewHolder extends RecyclerView.ViewHolder {

    ImageView imgv;
    TextView plaeName;
    TextView location;

    TextView hName;
    TextView hamenities;

    TextView hPrice;

    TextView hReviews;

    TextView tName;
    TextView tlanguages;

    TextView tbdaynlocation;

    TextView tReviews;
    TextView eName;
    TextView eventPart;

    TextView eDate;

    ImageView saveIcon;

    public SearchListViewHolder(@NonNull View itemView, String env) {
        super(itemView);

        if (env.equals("place")) {
            imgv = itemView.findViewById(R.id.peimg);
            plaeName = itemView.findViewById(R.id.tName);
            location = itemView.findViewById(R.id.amenities);
            saveIcon = itemView.findViewById(R.id.imageView9);
        } else if (env.equals("hotel")) {
            imgv = itemView.findViewById(R.id.eimg);
            hName = itemView.findViewById(R.id.tName);
            hamenities = itemView.findViewById(R.id.amenities);
            hPrice = itemView.findViewById(R.id.hotelPrice);
            hReviews = itemView.findViewById(R.id.tReviews);
            saveIcon = itemView.findViewById(R.id.imageView4);
        } else if (env.equals("guide")) {
            imgv = itemView.findViewById(R.id.eimg);
            tName = itemView.findViewById(R.id.tName);
            tlanguages = itemView.findViewById(R.id.tLanguages);
            tbdaynlocation = itemView.findViewById(R.id.tLocation);
            tReviews = itemView.findViewById(R.id.tReviews);
            saveIcon = itemView.findViewById(R.id.imageView6);
        } else if (env.equals("events")) {
            imgv = itemView.findViewById(R.id.eimg);
            eName = itemView.findViewById(R.id.eTitle);
            eventPart = itemView.findViewById(R.id.participents);
            eDate = itemView.findViewById(R.id.eDate);
            saveIcon = itemView.findViewById(R.id.saveIcon);
        }
    }
}