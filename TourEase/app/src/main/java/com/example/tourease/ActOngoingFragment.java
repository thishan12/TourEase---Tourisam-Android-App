package com.example.tourease;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ParseException;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import java.util.concurrent.TimeUnit;

import Model.EventActCard;
import Model.GuideActCard;
import Model.HotelsActCard;
import Model.InterfaceRecycler;
import Model.PlacesActCard;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ActOngoingFragment extends Fragment {

    private RecyclerView rcv;
    private String userId;
    private ArrayList<InterfaceRecycler> pcb = new ArrayList<>();

    private String startDate;
    private String endDate;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_act_ongoing, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fetchData();

        rcv = view.findViewById(R.id.ongoingReView);
        if (rcv != null) {
            LinearLayoutManager llm = new LinearLayoutManager(view.getContext());
            llm.setOrientation(RecyclerView.VERTICAL);
            rcv.setLayoutManager(llm);
            rcv.setAdapter(new OngoingListAdapter(pcb, getActivity()));

        } else {
            Log.e("FragmentActOngoing", "RecyclerView is null!");
        }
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
                String url = "http://192.168.8.103:8080/TourEaseNew/LoadActivities?id=" + userId;

                Request req = new Request.Builder().url(url).build();

                new Thread(() -> {
                    try {
                        Response resp = okHttpClient.newCall(req).execute();
                        if (resp.isSuccessful() && resp.body() != null) {
                            String responseText = resp.body().string();
                            Log.i("TourEase New", responseText);
                            JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

                            boolean success = jsonResponse.get("status").getAsBoolean();
                            if (success) {
                                populateData(jsonResponse);
                            } else {
                                showToast("Failed to retrieve data");
                            }
                        } else {
                            Log.e("TourEase", "Error: " + resp.code());
                            showToast("Error fetching data");
                        }
                    } catch (IOException e) {
                        Log.e("TourEase", "Network error", e);
                        showToast("Network error");
                    }
                }).start();
            }
        }
    }

    private void populateData(JsonObject jsonResponse) {
        try {
            Gson gson = new Gson();
            JsonArray placeArray = jsonResponse.getAsJsonArray("place");

            for (JsonElement element : placeArray) {
                JsonObject placeJson = element.getAsJsonObject();

                if (placeJson.has("id") && !placeJson.get("id").isJsonNull()) {
                    int id = placeJson.get("id").getAsInt();
                    String location = placeJson.getAsJsonObject("location").get("location").getAsString();
                    String lng = placeJson.getAsJsonObject("location").get("lng").getAsString();
                    String total = placeJson.get("total").getAsString();
                    String name = placeJson.get("name").getAsString();
                    String tickets = placeJson.get("tickets").getAsString();
                    String phone = placeJson.get("phone").getAsJsonObject().get("phoneNum").getAsString();
                    String datetime = placeJson.get("datetime").getAsString();
                    String code = placeJson.get("code").getAsString();

                    pcb.add(new PlacesActCard(datetime, "", code, tickets, total, name, phone,location,lng));
                } else {
                    Log.e("DataError", "Place ID is missing");
                }
            }

            JsonArray hotelArray = jsonResponse.getAsJsonArray("hotel");

            for (JsonElement element : hotelArray) {

                JsonObject hotelJson = element.getAsJsonObject();

                if (hotelJson.has("id") && !hotelJson.get("id").isJsonNull()) {
                    int id = hotelJson.get("id").getAsInt();
                    String location = hotelJson.getAsJsonObject("location").get("location").getAsString();
                    String total = hotelJson.get("total").getAsString();
                    String name = hotelJson.get("name").getAsString();
                    String ame = hotelJson.get("amenities").getAsString();
                    String rooms = hotelJson.get("rooms").getAsString();
                    String phone = hotelJson.get("phone").getAsJsonObject().get("phoneNum").getAsString();
                    String datetime = hotelJson.get("datetime").getAsString();
                    String code = hotelJson.get("code").getAsString();
                    String on = hotelJson.get("on").getAsString();
                    String out = hotelJson.get("out").getAsString();

                    pcb.add(new HotelsActCard(datetime, "", on, ame, out, rooms, code, location, phone, total, name));

                } else {
                    Log.e("DataError", "Place ID is missing");
                }
            }

            JsonArray eventArray = jsonResponse.getAsJsonArray("event");

            for (JsonElement element : eventArray) {

                JsonObject eventJson = element.getAsJsonObject();

                if (eventJson.has("id") && !eventJson.get("id").isJsonNull()) {
                    int id = eventJson.get("id").getAsInt();
                    String location = eventJson.getAsJsonObject("location").get("location").getAsString();
                    String lng = eventJson.getAsJsonObject("location").get("lng").getAsString();
                    String total = eventJson.get("price").getAsString();
                    String name = eventJson.get("name").getAsString();
                    String date = eventJson.get("date").getAsString();
                    String tickets = eventJson.get("tickets").getAsString();
                    String phone = eventJson.get("phone").getAsString();
                    String startDate = eventJson.get("startDate").getAsString();
                    String code = eventJson.get("code").getAsString();


                    pcb.add(new EventActCard(date,"",name,code,total,tickets,phone,startDate,location,lng));

                } else {
                    Log.e("DataError", "Place ID is missing");
                }
            }
            JsonArray guideArray = jsonResponse.getAsJsonArray("travelGuide");

            for (JsonElement element : guideArray) {

                JsonObject guideJson = element.getAsJsonObject();

                if (guideJson.has("id") && !guideJson.get("id").isJsonNull()) {
                    int id = guideJson.get("id").getAsInt();

                    String total = guideJson.get("price").getAsString();
                    String name = guideJson.get("name").getAsString();
                    String date = guideJson.get("leaveDate").getAsString();
                    String phone = guideJson.get("phone").getAsString();
                    String startDates = guideJson.get("startDate").getAsString();
                    String code = guideJson.get("code").getAsString();

                    startDate = startDates;
                    endDate = date+" "+"12:00:00";

                    pcb.add(new GuideActCard(phone,name,"",date,startDate,code,String.valueOf(calculateGuidePrice()*Double.parseDouble(total))));

                } else {
                    Log.e("DataError", "Place ID is missing");
                }
            }
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    rcv.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
                    rcv.setAdapter(new OngoingListAdapter(pcb, getActivity()));
                });
            }
        } catch (Exception e) {
            Log.e("DataError", "Error populating data", e);
            showToast("Error processing data");
        }
    }

    private void showToast(String message) {
        if (isAdded() && getActivity() != null) {
            getActivity().runOnUiThread(() -> Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show());
        }
    }

    private int calculateGuidePrice() {

        if (!startDate.isEmpty()) {

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            try {


                Date date1 = sdf.parse(startDate);
                Date date2 = sdf.parse(endDate);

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

}

class OngoingListAdapter extends RecyclerView.Adapter<OngoingListViewHolder> {
    ArrayList<InterfaceRecycler> customArrayList;
    private Activity ac;

    private static final int TYPE_PLACES = 0;
    private static final int TYPE_HOTELS = 1;
    private static final int TYPE_GUIDES = 2;
    private static final int TYPE_EVENTS = 3;

    public OngoingListAdapter(ArrayList<InterfaceRecycler> customArrayList, Activity acv) {
        this.customArrayList = customArrayList;
        this.ac = acv;
    }

    @Override
    public int getItemViewType(int position) {
        return customArrayList.get(position).getItemType();
    }

    @NonNull
    @Override
    public OngoingListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context con = parent.getContext();
        View view;

        if (viewType == TYPE_PLACES) {
            view = LayoutInflater.from(con).inflate(R.layout.places_act_card, parent, false);
        } else if (viewType == TYPE_HOTELS) {
            view = LayoutInflater.from(con).inflate(R.layout.hotels_act_card, parent, false);
        } else if (viewType == TYPE_GUIDES) {
            view = LayoutInflater.from(con).inflate(R.layout.guide_act_card, parent, false);
        } else {
            view = LayoutInflater.from(con).inflate(R.layout.event_act_card, parent, false);
        }

        return new OngoingListViewHolder(view, viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull OngoingListViewHolder holder, int position) {

        InterfaceRecycler pcb = customArrayList.get(position);

        if (pcb.getItemType() == TYPE_PLACES) {
            PlacesActCard pc = (PlacesActCard) pcb;
            holder.actpdate.setText(pc.getDate());
            holder.actptime.setText(pc.getTime());
            holder.actpsecretcode.setText(pc.getCode());
            holder.actptickets.setText(pc.getTickets() + " Tickets");
            holder.actpprice.setText("Rs. " + pc.getTotal());
            holder.pname.setText(pc.getPname());
            holder.callbtn.setOnClickListener(view -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + pc.getPnumber()));
                ac.startActivity(dialIntent);
            });
            holder.loca.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent i = new Intent(ac, LoadMap.class);
                    i.putExtra("lat", pc.getLat());
                    i.putExtra("lng",pc.getLng());
                    ac.startActivity(i);
                }
            });
        } else if (pcb.getItemType() == TYPE_HOTELS) {

            HotelsActCard hac = (HotelsActCard) pcb;

            holder.actpdate.setText(hac.getDate());
            holder.actpsecretcode.setText(hac.getSecretCode());
            holder.actptickets.setText(hac.getRoomno());
            holder.actpprice.setText(hac.getTotal());
            holder.onboarding.setText(hac.getOnboardingdatentime());
            holder.out.setText(hac.getOutdatentime());
            holder.details.setText(hac.getDetails());
            holder.pname.setText(hac.getHotelname());

            holder.callbtn.setOnClickListener(view -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + hac.getHotelnumber()));
                ac.startActivity(dialIntent);
            });

        } else if (pcb.getItemType() == TYPE_EVENTS) {

            EventActCard hac = (EventActCard) pcb;

            holder.actpdate.setText(hac.getEdate());
            holder.actpsecretcode.setText(hac.getEcode());
            holder.actptickets.setText(hac.getEtickets()+ "Tickets");
            holder.actpprice.setText(hac.getEtotal());
            holder.onboarding.setText(hac.getEdatentime());
            holder.pname.setText(hac.getEname());

            holder.callbtn.setOnClickListener(view -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + hac.getEnumber()));
                ac.startActivity(dialIntent);
            });

            holder.loca.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent i = new Intent(ac, LoadMap.class);
                    i.putExtra("lat", hac.getLat());
                    i.putExtra("lng",hac.getLng());
                    ac.startActivity(i);
                }
            });
        } else if (pcb.getItemType() == TYPE_GUIDES) {

            GuideActCard hac = (GuideActCard) pcb;

            holder.actpdate.setText(hac.getGdate());
            holder.actpsecretcode.setText(hac.getGcode());
            holder.actpprice.setText(hac.getGprice());
            holder.onboarding.setText(hac.getGbookeddate());
            holder.pname.setText(hac.getGname());

            holder.callbtn.setOnClickListener(view -> {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                dialIntent.setData(Uri.parse("tel:" + hac.getGnumber()));
                ac.startActivity(dialIntent);
            });

        }

    }

    @Override
    public int getItemCount() {
        return customArrayList.size();
    }
}

class OngoingListViewHolder extends RecyclerView.ViewHolder {
    TextView actpdate;
    TextView actptime;
    TextView actpsecretcode;
    TextView actptickets;
    TextView actpprice;
    TextView onboarding;
    TextView out;
    TextView details;
    ImageView callbtn;
    TextView pname;

    TextView loca;
    private static final int TYPE_PLACES = 0;
    private static final int TYPE_HOTELS = 1;
    private static final int TYPE_GUIDES = 2;
    private static final int TYPE_EVENTS = 3;

    public OngoingListViewHolder(@NonNull View itemView, int type) {
        super(itemView);
        if (type == TYPE_PLACES) {
            actpdate = itemView.findViewById(R.id.actpdate);
            actptime = itemView.findViewById(R.id.actptime);
            actpsecretcode = itemView.findViewById(R.id.actpticketsd);
            actptickets = itemView.findViewById(R.id.tickes);
            actpprice = itemView.findViewById(R.id.actpprice);
            pname = itemView.findViewById(R.id.placeName);
            callbtn = itemView.findViewById(R.id.gcall2);
            loca = itemView.findViewById(R.id.textView25);
        } else if (type == TYPE_HOTELS) {
            actpdate = itemView.findViewById(R.id.acthdate);
            actptime = itemView.findViewById(R.id.acthtime);
            actpsecretcode = itemView.findViewById(R.id.hsecretcode);
            actptickets = itemView.findViewById(R.id.roomno);
            actpprice = itemView.findViewById(R.id.acthprice);
            onboarding = itemView.findViewById(R.id.onb);
            out = itemView.findViewById(R.id.out);
            details = itemView.findViewById(R.id.details);
            pname = itemView.findViewById(R.id.hotelName);
            callbtn = itemView.findViewById(R.id.gcall3);
        } else if (type == TYPE_GUIDES) {
            actpdate = itemView.findViewById(R.id.actgdate);
            actptime = itemView.findViewById(R.id.actgtime);
            actpsecretcode = itemView.findViewById(R.id.actgticketsd);
            actpprice = itemView.findViewById(R.id.actgprice);
            onboarding = itemView.findViewById(R.id.gdatentime);
            pname = itemView.findViewById(R.id.gName);
            callbtn = itemView.findViewById(R.id.gcall);
        } else if (type == TYPE_EVENTS) {
            actpdate = itemView.findViewById(R.id.actedate);
            actptime = itemView.findViewById(R.id.actetime);
            actpsecretcode = itemView.findViewById(R.id.acteticketsd);
            actptickets = itemView.findViewById(R.id.eventtickets);
            actpprice = itemView.findViewById(R.id.acteprice);
            onboarding = itemView.findViewById(R.id.eventdatentime);
            pname = itemView.findViewById(R.id.eventName);
            callbtn = itemView.findViewById(R.id.gcall4);
            loca = itemView.findViewById(R.id.textView25);
        }
    }
}