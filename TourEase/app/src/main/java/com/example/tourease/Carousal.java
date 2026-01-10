package com.example.tourease;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class Carousal extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_carousal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ViewPager2 vp = findViewById(R.id.viewPager2);

        ArrayList<Model.Carousal> carousalArrayList = new ArrayList<>();

        carousalArrayList.add(new Model.Carousal("Discover the Best of Sri Lanka", R.raw.tourease_logo, "Discover the best of Sri Lanka with ease. From stunning beaches to historic landmarks, explore top destinations and immerse yourself in the island's rich culture and natural beauty, all in one place.", "Next"));
        carousalArrayList.add(new Model.Carousal("Book with Secure and Reliable Payments", R.raw.secure_payments, "Book tours, activities, and more with confidence. Our secure payment system ensures that all your transactions are safe, making it easy to enjoy your travel without worrying about security.", "Next"));
        carousalArrayList.add(new Model.Carousal("Navigate Sri Lanka with Easy and Accurate Directions", R.raw.find_best_route, "Navigate Sri Lanka with ease using our smart route finder. Get accurate directions, avoid traffic, and explore hidden gems with real-time navigation, whether you’re driving or walking.", "Next"));
        carousalArrayList.add(new Model.Carousal("Share Your Experiences by Adding Reviews", R.raw.add_reviews, "Bookmark your favorite spots and activities for future trips. Keep all your top destinations in one place, making it easy to plan and revisit your most-loved places whenever you wish.", "Next"));
        carousalArrayList.add(new Model.Carousal("Save Your Favorite Places for Future Adventures", R.raw.save_posts, "Bookmark your favorite spots and activities for future trips. Keep all your top destinations in one place, making it easy to plan and revisit your most-loved places whenever you wish.", "Get Started"));

        vp.setAdapter(new carousalAdapter(carousalArrayList, vp));
    }
}

class carousalAdapter extends RecyclerView.Adapter<carousalViewHolder> {

    private ArrayList<Model.Carousal> carousalArrayList;
    Context con;

    private ViewPager2 viewPager;

    public carousalAdapter(ArrayList<Model.Carousal> ca, ViewPager2 viewPager) { // Modified constructor
        this.carousalArrayList = ca;
        this.viewPager = viewPager;
    }


    @NonNull
    @Override
    public carousalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        con = parent.getContext();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.carousal, parent, false);
        return new carousalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull carousalViewHolder holder, int position) {

        Model.Carousal ci = carousalArrayList.get(position);

        // holder.imgv.setImageResource(ci.getGif());

        Glide.with(con)
                .asGif()
                .load(ci.getGif()) // Load from drawable
                .into(holder.imgv);

        holder.txtv.setText(ci.getTitle());
        holder.txtv2.setText(ci.getDescription());
        holder.button.setText(ci.getButton());

        holder.button.setOnClickListener(view -> {
            // Check if current item is last
            if (viewPager.getCurrentItem() == carousalArrayList.size() - 1) {
                Context context = view.getContext();
                context.startActivity(new Intent(context, SignUp.class));
            } else {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1, true);
            }
        });
    }

    @Override
    public int getItemCount() {
        return carousalArrayList.size();
    }
}

class carousalViewHolder extends RecyclerView.ViewHolder {

    ImageView imgv;

    TextView txtv;

    TextView txtv2;

    Button button;

    public carousalViewHolder(@NonNull View itemView) {
        super(itemView);

        imgv = itemView.findViewById(R.id.imageView2);
        txtv = itemView.findViewById(R.id.textView);
        txtv2 = itemView.findViewById(R.id.textView2);
        button = itemView.findViewById(R.id.button);
    }


}

