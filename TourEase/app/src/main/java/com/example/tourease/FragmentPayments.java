package com.example.tourease;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class FragmentPayments extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_payments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getActivity() != null) {
            getActivity().getWindow().setStatusBarColor(
                    ContextCompat.getColor(requireContext(), R.color.status_bar_color)
            );
        }

        Toolbar toolbar = view.findViewById(R.id.toolbar5);

        if (toolbar != null) {
            toolbar.setOverflowIcon(ContextCompat.getDrawable(getContext(), R.drawable.menu));
            toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    if(item.getItemId() == R.id.action_Profile){

                        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(getContext());
                        bottomSheetDialog.setContentView(R.layout.profile);
                        bottomSheetDialog.show();

                    }
                    return false;
                }
            });
        }

        TabLayout tbl = view.findViewById(R.id.tabLayout);
        ViewPager2 vp = view.findViewById(R.id.viewPagerTabLayout);

        ViewPager viewPager = new ViewPager(getActivity());
        vp.setAdapter(viewPager);

        new TabLayoutMediator(tbl, vp, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {

                switch (position) {
                    case 0:
                        View v1 = LayoutInflater.from(getContext()).inflate(R.layout.tab_title,null);
                        TextView txv = v1.findViewById(R.id.textView15);
                        txv.setText("Ongoing");
                        tab.setCustomView(v1);

                        break;
                    case 1:
                        View v2 = LayoutInflater.from(getContext()).inflate(R.layout.tab_title,null);
                        TextView txv2 = v2.findViewById(R.id.textView15);
                        txv2.setText("Completed");
                        tab.setCustomView(v2);
                        break;
                }
            }
        }).attach();

    }
}

class ViewPager extends FragmentStateAdapter {

    public ViewPager(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new ActOngoingFragment();
            case 1:
                return new ActCompletedFragment();
            default:
                return new ActOngoingFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}