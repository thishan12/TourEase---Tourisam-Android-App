package com.example.tourease;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

import Model.Validations;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SignIn extends AppCompatActivity {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));

        TextView txtv = findViewById(R.id.signUptext);
        txtv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SignIn.this,SignUp.class));
            }
        });

        TextView txtv1 = findViewById(R.id.forgotPasswordText);
        txtv1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SignIn.this,ForgotPassword.class));
            }
        });

        ImageView imgv = findViewById(R.id.SignUpBack);
        imgv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(SignIn.this, SignUp.class));
            }
        });

        View rootView = findViewById(android.R.id.content);

        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootView.getWindowVisibleDisplayFrame(r);
                int screenHeight = rootView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) { // 15% of screen height
                    LinearLayout ll = findViewById(R.id.linearLayout2);
                    ll.setPadding(15,-190,15,40);
                } else {
                    LinearLayout ll = findViewById(R.id.linearLayout2);
                    ll.setPadding(15,20,15,20);
                }
            }
        });

        Button button = findViewById(R.id.signinbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                TextInputLayout emailInput = findViewById(R.id.signinemail);
                TextInputLayout passwordInput = findViewById(R.id.signinpassword);

                String email = emailInput.getEditText().getText().toString();
                String password = passwordInput.getEditText().getText().toString();

                if (email.isEmpty()) {
                    showErrorWithShake(emailInput, "Email cannot be empty!");
                } else if (!Validations.isEmailValid(email)) {
                    showErrorWithShake(emailInput, "Invalid Email");
                } else if (password.isEmpty()) {
                    showErrorWithShake(passwordInput, "Password cannot be empty!");
                } else if (!Validations.isPasswordValid(password)) {
                    showErrorWithShake(passwordInput, "One uppercase,lowercase letters,one Digit,One Special Characters and Minimum 8 Characters Needs");
                } else {
                    button.setText("SignIn.....");

                    firestore.collection("user").whereEqualTo("email", email).whereEqualTo("password",password).get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {

                            try {
                                if (!task.getResult().isEmpty()) {

                                    DocumentSnapshot document = task.getResult().getDocuments().get(0);

                                    HashMap<String, Object> userData = new HashMap<>(document.getData());

                                    userData.put("Id", document.getId());

                                    String status = (String) userData.get("status");

                                    if(status.equals("Active")){

                                        SaveUser(document.getId());

                                        Gson gson = new Gson();
                                        String userDataJson = gson.toJson(userData);

                                        SharedPreferences sharedPreferences = getSharedPreferences("TourEase", MODE_PRIVATE);
                                        sharedPreferences.edit()
                                                .putString("UserData", userDataJson).commit();

                                        finish();
                                        Intent intent = new Intent(SignIn.this, Home.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);


                                    }else{
                                        button.setText("SignIn");

                                        Toast.makeText(SignIn.this, "InActive User.Get Support", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    button.setText("SignIn");
                                    Toast.makeText(SignIn.this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }
                    });
                }
            }
        });
    }

    public void showErrorWithShake(TextInputLayout textInputLayout, String errorMessage) {
        textInputLayout.setErrorEnabled(true);
        textInputLayout.setError(errorMessage);
        textInputLayout.setErrorIconTintList(ColorStateList.valueOf(Color.RED));
        textInputLayout.setBoxStrokeColor(Color.RED);

        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake_animation);
        textInputLayout.startAnimation(shake);

        new Handler().postDelayed(() -> {
            textInputLayout.setError(null);
            textInputLayout.setErrorEnabled(false);
            textInputLayout.setBoxStrokeColor(getColor(R.color.status_bar_color));
        }, 2000);
    }

    private void SaveUser(String i){

        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/SaveUser?id=" + i;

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
                        runOnUiThread(() ->
                                Toast.makeText(SignIn.this, "Success", Toast.LENGTH_SHORT).show());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(SignIn.this, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();

    }
}