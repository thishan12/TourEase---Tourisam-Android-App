package com.example.tourease;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class HotelOverView extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hotel_over_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        TabLayout tbl = findViewById(R.id.tabLayout2);
        ViewPager2 vp = findViewById(R.id.viewPagerhoteladmin);

        ViewPagerHotelAdmin viewPager = new ViewPagerHotelAdmin(HotelOverView.this);
        vp.setAdapter(viewPager);

        new TabLayoutMediator(tbl, vp, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {

                switch (position) {
                    case 0:
                        View v1 = LayoutInflater.from(HotelOverView.this).inflate(R.layout.tab_title,null);
                        TextView txv = v1.findViewById(R.id.textView15);
                        txv.setText("Pending");
                        tab.setCustomView(v1);

                        break;
                    case 1:
                        View v2 = LayoutInflater.from(HotelOverView.this).inflate(R.layout.tab_title,null);
                        TextView txv2 = v2.findViewById(R.id.textView15);
                        txv2.setText("Accepted");
                        tab.setCustomView(v2);
                        break;
                    case 2:
                        View v3 = LayoutInflater.from(HotelOverView.this).inflate(R.layout.tab_title,null);
                        TextView txv3 = v3.findViewById(R.id.textView15);
                        txv3.setText("Overview");
                        tab.setCustomView(v3);
                        break;
                }
            }
        }).attach();

    }
}

class ViewPagerHotelAdmin extends FragmentStateAdapter {

    public ViewPagerHotelAdmin(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new PendinghotelBookings();
            case 1:
                return new AcceptedHotelBookings();
            case 2:
                return new HotelValidations();
            default:
                return new PendinghotelBookings();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}