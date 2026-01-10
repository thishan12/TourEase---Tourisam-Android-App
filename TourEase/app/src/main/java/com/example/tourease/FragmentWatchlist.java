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
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import Model.EventCardBeen;
import Model.HotelCardBeen;
import Model.PlaceCardBean;
import Model.TourGuideCard;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class FragmentWatchlist extends Fragment {

    private String userId;
    private RecyclerView rcv = null;

    private ArrayList<Object> arrList = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_watchlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getActivity() != null) {
            getActivity().getWindow().setStatusBarColor(
                    ContextCompat.getColor(requireContext(), R.color.status_bar_color)
            );
        }

        Toolbar toolbar = view.findViewById(R.id.toolbar2);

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

        rcv = view.findViewById(R.id.watchlistReView);


        fetchData("place");

        Chip chip2 = view.findViewById(R.id.chip2);
        chip2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

                if (b) {
                    fetchData("place");
                }

            }
        });

        Chip chip3 = view.findViewById(R.id.chip3);
        chip3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

                if (b) {
                    fetchData("hotel");
                }

            }
        });

        Chip chip4 = view.findViewById(R.id.chip4);
        chip4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

                if (b) {

                    fetchData("guide");
                }

            }
        });
        Chip chip5 = view.findViewById(R.id.chip5);
        chip5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {

                if (b) {
                    fetchData("events");
                }

            }
        });
    }

    private void fetchData(String listd) {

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

                String url = "http://192.168.8.103:8080/TourEaseNew/LoadWatchList?id=" + userId + "&list=" + listd;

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

                                if (listd.equals("place")) {

                                    populateData(jsonResponse, "place");

                                } else if (listd.equals("hotel")) {
                                    populateData(jsonResponse, "hotel");

                                } else if (listd.equals("events")) {
                                    populateData(jsonResponse, "events");

                                } else if (listd.equals("guide")) {
                                    populateData(jsonResponse, "guide");

                                }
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

    private void populateData(JsonObject jsonResponse, String list) {

        try {
            Gson gson = new Gson();

            JsonArray Array = jsonResponse.getAsJsonArray("result");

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
                        rcv.setAdapter(new WatchListAdapter(arrList, "place", getActivity(), this));

                    } else if (list.equals("hotel")) {
                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new WatchListAdapter(arrList, "hotel", getActivity(), this));

                    } else if (list.equals("guide")) {
                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new WatchListAdapter(arrList, "guide", getActivity(), this));

                    } else if (list.equals("events")) {
                        rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                        rcv.setAdapter(new WatchListAdapter(arrList, "events", getActivity(), this));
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

            // Corrected URL in handleWatchlist method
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
                                    ((WatchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("hotel")) {
                                HotelCardBeen hc = (HotelCardBeen) been;

                                hc.setSaved(!hc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((WatchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("guide")) {
                                TourGuideCard pc = (TourGuideCard) been;

                                pc.setSaved(!pc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((WatchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
                                });
                            } else if (list.equals("events")) {
                                EventCardBeen hc = (EventCardBeen) been;

                                hc.setSaved(!hc.isSaved());

                                getActivity().runOnUiThread(() -> {
                                    ((WatchListAdapter) rcv.getAdapter()).notifyItemChanged(position);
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
//        placesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
//        placesRecyclerView.setAdapter(new PlaceCardViewAdapter(placeList, getActivity(), this));

}

class WatchListAdapter extends RecyclerView.Adapter<WatchListViewHolder> {
    ArrayList<Object> customArrayList;
    String enviroment;

    Activity ac;
    FragmentWatchlist fw;

    public WatchListAdapter(ArrayList<Object> customArrayList, String pl, Activity ac, FragmentWatchlist fw) {
        this.customArrayList = customArrayList;
        this.enviroment = pl;
        this.ac = ac;
        this.fw = fw;

    }

    @NonNull
    @Override
    public WatchListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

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
            view = LayoutInflater.from(con).inflate(R.layout.trending_places_card, parent, false);
        }

        return new WatchListViewHolder(view, enviroment);

    }

    @Override
    public void onBindViewHolder(@NonNull WatchListViewHolder holder, int position) {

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

class WatchListViewHolder extends RecyclerView.ViewHolder {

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

    public WatchListViewHolder(@NonNull View itemView, String env) {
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