package com.example.tourease;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class SuperAdmin extends Fragment {

    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    private int user = 0;
    private int place = 0;
    private int hotel = 0;
    private int events = 0;
    private int guide = 0;

    int userPercentage = 0;
    int placePercentage = 0;
    int hotelPercentage = 0;
    int eventsPercentage = 0;
    int guidePercentage = 0;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_super_admin, container, false);
    }

    @Override

    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.button2).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getActivity(),AdminUserManagement.class));
            }
        });
        firestore.collection("user")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();

                            for (DocumentSnapshot document : querySnapshot) {
                                String role = document.getString("role");

                                switch (role) {
                                    case "User":
                                        user++;
                                        break;
                                    case "Place":
                                        place++;
                                        break;
                                    case "Hotel":
                                        hotel++;
                                        break;
                                    case "Events":
                                        events++;
                                        break;
                                    case "Guide":
                                        guide++;
                                        break;
                                }
                            }

                            int totalCount = user + place + hotel + events + guide;

                            if (totalCount > 0) {
                                userPercentage = (int) Math.round((user / (double) totalCount) * 100);
                                placePercentage = (int) Math.round((place / (double) totalCount) * 100);
                                hotelPercentage = (int) Math.round((hotel / (double) totalCount) * 100);
                                eventsPercentage = (int) Math.round((events / (double) totalCount) * 100);
                                guidePercentage = (int) Math.round((guide / (double) totalCount) * 100);

                                setUpPieChart(view);
                            } else {
                                Toast.makeText(getContext(), "No Users Found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            System.err.println("Error getting documents: " + task.getException());
                        }
                    }
                });
    }

    private void setUpPieChart(View view) {
        PieChart pc = view.findViewById(R.id.piechart1);

        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        pieEntries.add(new PieEntry(userPercentage, "Users"));
        pieEntries.add(new PieEntry(placePercentage, "Places"));
        pieEntries.add(new PieEntry(hotelPercentage, "Hotels"));
        pieEntries.add(new PieEntry(guidePercentage, "TourGuides"));
        pieEntries.add(new PieEntry(eventsPercentage, "Events"));

        PieDataSet pds = new PieDataSet(pieEntries, "");

        ArrayList<Integer> colorArrayList = new ArrayList<>();
        colorArrayList.add(getContext().getColor(R.color.selected_chip));
        colorArrayList.add(getContext().getColor(R.color.signin_btn_1));
        colorArrayList.add(getContext().getColor(R.color.purl));
        colorArrayList.add(getContext().getColor(R.color.green));
        colorArrayList.add(getContext().getColor(R.color.sta));

        pds.setColors(colorArrayList);

        pds.setValueTextSize(18);
        pds.setValueTextColor(Color.WHITE);

        PieData pieData = new PieData(pds);
        pc.setData(pieData);

        pc.animateY(1400, Easing.EaseInOutQuad);

        pc.setUsePercentValues(true);
        pc.setCenterText("User Chart");
        pc.setCenterTextSize(20f);

        pc.invalidate();
    }
}