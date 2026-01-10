package com.example.tourease;

import static java.security.AccessController.getContext;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import Model.ReviewCard;

public class Reviews extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_reviews);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ArrayList<ReviewCard> rc = new ArrayList<>();
        rc.add(new ReviewCard("Thishan Krish","4.0 Stars","When you open a BottomSheetDialog, the status bar automatically becomes visible even if you have hidden it in the activity. This happens because the BottomSheetDialog creates a new Window that overrides your original activity settings.","12 January 2025"));
        rc.add(new ReviewCard("Thishan Krish","4.0 Stars","When you open a BottomSheetDialog, the status bar automatically becomes visible even if you have hidden it in the activity. This happens because the BottomSheetDialog creates a new Window that overrides your original activity settings.","12 January 2025"));
        rc.add(new ReviewCard("Thishan Krish","4.0 Stars","When you open a BottomSheetDialog, the status bar automatically becomes visible even if you have hidden it in the activity. This happens because the BottomSheetDialog creates a new Window that overrides your original activity settings.","12 January 2025"));
        rc.add(new ReviewCard("Thishan Krish","4.0 Stars","When you open a BottomSheetDialog, the status bar automatically becomes visible even if you have hidden it in the activity. This happens because the BottomSheetDialog creates a new Window that overrides your original activity settings.","12 January 2025"));

        RecyclerView rv = findViewById(R.id.reviewsView);

        LinearLayoutManager llm3 = new LinearLayoutManager(Reviews.this);
        llm3.setOrientation(RecyclerView.VERTICAL);
        rv.setLayoutManager(llm3);
        rv.setAdapter(new ReviewViewAdapter(rc));
    }
}

class ReviewViewAdapter extends RecyclerView.Adapter<ReviewViewHolder>{

    private ArrayList<ReviewCard> rc;

    public ReviewViewAdapter(ArrayList<ReviewCard> rc) {
        this.rc = rc;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v1 = LayoutInflater.from(parent.getContext()).inflate(R.layout.review_card,null);
        return new ReviewViewHolder(v1);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        holder.name.setText(rc.get(position).getName());
        holder.stars.setText(rc.get(position).getStars());
        holder.date.setText(rc.get(position).getDate());
        holder.review.setText(rc.get(position).getReview());
    }

    @Override
    public int getItemCount() {
        return rc.size();
    }
}
class ReviewViewHolder extends RecyclerView.ViewHolder{

    TextView name;
    TextView stars;
    TextView date;
    TextView review;

    public ReviewViewHolder(@NonNull View itemView) {
        super(itemView);

        name = itemView.findViewById(R.id.reviewname);
        stars = itemView.findViewById(R.id.reviewstars);
        date = itemView.findViewById(R.id.reviewdate);
        review = itemView.findViewById(R.id.review);
    }
}