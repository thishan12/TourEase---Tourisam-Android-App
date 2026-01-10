package com.example.tourease;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

import Model.HotelBookingBean;
import Model.ReviewCard;

public class PendinghotelBookings extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_pendinghotel_bookings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ArrayList<HotelBookingBean> ar = new ArrayList<>();

        RecyclerView rv = view.findViewById(R.id.hotelbookingsview);

        ar.add(new HotelBookingBean("Nothing", "Kavindu Lakshan", "2025-02-07 13:41", "0773098718", "03", "2025-02-07 13:41", "GHJK"));
        ar.add(new HotelBookingBean("Nothing", "Kavindu Lakshan", "2025-02-07 13:41", "0773098718", "03", "2025-02-07 13:41", "GHJK"));
        ar.add(new HotelBookingBean("Nothing", "Kavindu Lakshan", "2025-02-07 13:41", "0773098718", "03", "2025-02-07 13:41", "GHJK"));
        ar.add(new HotelBookingBean("Nothing", "Kavindu Lakshan", "2025-02-07 13:41", "0773098718", "03", "2025-02-07 13:41", "GHJK"));
        ar.add(new HotelBookingBean("Nothing", "Kavindu Lakshan", "2025-02-07 13:41", "0773098718", "03", "2025-02-07 13:41", "GHJK"));

        LinearLayoutManager llm3 = new LinearLayoutManager(getContext());
        llm3.setOrientation(RecyclerView.VERTICAL);
        rv.setLayoutManager(llm3);
        rv.setAdapter(new HotelBookingViewAdapter(ar));
    }
}

class HotelBookingViewAdapter extends RecyclerView.Adapter<HotelBookingsViewHolder> {

    private ArrayList<HotelBookingBean> rc;

    public HotelBookingViewAdapter(ArrayList<HotelBookingBean> rc) {
        this.rc = rc;
    }

    @NonNull
    @Override
    public HotelBookingsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v1 = LayoutInflater.from(parent.getContext()).inflate(R.layout.hotelbookingcard,parent,false);
        return new HotelBookingsViewHolder(v1);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelBookingsViewHolder holder, int position) {
        holder.hbname.setText(rc.get(position).getName());
        holder.hbonb.setText(rc.get(position).getOnb());
        holder.hbout.setText(rc.get(position).getOut());
        holder.hbrooms.setText(rc.get(position).getRooms());
//        holder.hbimg.setImageResource(rc.get(position).getImage());
        holder.accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Toast.makeText(view.getContext(), "Accept", Toast.LENGTH_SHORT).show();
            }
        });
        holder.decline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Toast.makeText(view.getContext(), "Decline", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return rc.size();
    }
}

class HotelBookingsViewHolder extends RecyclerView.ViewHolder {

    TextView hbname;
    TextView hbonb;
    TextView hbout;
    TextView hbrooms;

    Button accept;
    Button decline;
    ImageView hbimg;

    public HotelBookingsViewHolder(@NonNull View itemView) {
        super(itemView);

        hbname = itemView.findViewById(R.id.hbname);
        hbonb = itemView.findViewById(R.id.hbonb);
        hbout = itemView.findViewById(R.id.hbout);
        hbrooms = itemView.findViewById(R.id.hbrooms);
        hbimg = itemView.findViewById(R.id.hbimg);
        accept = itemView.findViewById(R.id.hbaccept);
        decline = itemView.findViewById(R.id.hbdecline);
    }
}