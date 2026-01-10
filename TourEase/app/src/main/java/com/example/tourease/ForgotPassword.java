package com.example.tourease;

import android.content.Intent;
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
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Objects;

import Model.Validations;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ForgotPassword extends AppCompatActivity {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    private Button sendc;
    private TextInputLayout emailtext;

    private String fbId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.status_bar_color));

        ImageView imgv = findViewById(R.id.SignUpBack);
        imgv.setOnClickListener(view -> startActivity(new Intent(ForgotPassword.this, SignIn.class)));

        sendc = findViewById(R.id.sendcodebtn);
        emailtext = findViewById(R.id.forgotemail);

        adjustLayoutForKeyboard();

        sendc.setOnClickListener(view -> handleSendCode());

        Button btn = findViewById(R.id.forgotbtn);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                btn.setText("Resetting...");

                TextInputLayout codeInput = findViewById(R.id.verificationcode);
                String code = Objects.requireNonNull(codeInput.getEditText()).getText().toString().trim();

                TextInputLayout newInput = findViewById(R.id.newpassword);
                String newPassword = Objects.requireNonNull(newInput.getEditText()).getText().toString().trim();

                if (code.isEmpty() || newPassword.isEmpty() || !Validations.isPasswordValid(newPassword)) {
                    btn.setText(R.string.txt10);
                    showErrorWithShake(code.isEmpty() ? codeInput : newInput, "Invalid input!");
                    return;
                }


                new Thread(() -> {
                    try {
                        OkHttpClient okHttpClient = new OkHttpClient();
                        Request req = new Request.Builder()
                                .url("http://192.168.8.103:8080/TourEaseNew/Verifycode?id="+fbId+"&code="+code)
                                .build();

                        Response resp = okHttpClient.newCall(req).execute();
                        if (resp.isSuccessful() && resp.body() != null) {
                            String responseText = resp.body().string();
                            JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

                            boolean success = jsonResponse.get("status").getAsBoolean();

                            if (success) {
                                HashMap<String, Object> doc = new HashMap<>();
                                doc.put("password", newPassword);

                                firestore.collection("user").document(fbId).update(doc)
                                        .addOnSuccessListener(aVoid -> runOnUiThread(() -> {
                                            btn.setText("Password Reset");
                                            startActivity(new Intent(ForgotPassword.this, SignIn.class));
                                        }))
                                        .addOnFailureListener(e -> runOnUiThread(() -> {
                                            btn.setText(R.string.txt10);
                                            Toast.makeText(ForgotPassword.this, "Failed to reset password", Toast.LENGTH_SHORT).show();
                                        }));

                            } else {
                                runOnUiThread(() -> {
                                    btn.setText(R.string.txt10);
                                    Toast.makeText(ForgotPassword.this, "Wrong Code", Toast.LENGTH_SHORT).show();
                                });
                            }

                        } else {
                            runOnUiThread(() -> btn.setText(R.string.txt10));
                            Log.e("TourEase", "Error: " + resp.code());
                        }

                    } catch (Exception e) {
                        runOnUiThread(() -> btn.setText(R.string.txt10));
                        Log.e("TourEase", "Network error", e);
                    }
                }).start();
            }
        });
    }

    private void adjustLayoutForKeyboard() {
        View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootView.getWindowVisibleDisplayFrame(r);
                int screenHeight = rootView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;
                LinearLayout ll = findViewById(R.id.linearLayout3);
                if (keypadHeight > screenHeight * 0.15) { // If keyboard is visible
                    ll.setPadding(15, -200, 15, 40);
                } else {
                    ll.setPadding(15, 20, 15, 20);
                }
            }
        });
    }

    private void handleSendCode() {
        String email = Objects.requireNonNull(emailtext.getEditText()).getText().toString().trim();

        if (email.isEmpty()) {
            showErrorWithShake(emailtext, "Email cannot be empty!");
            return;
        }

        if (!Validations.isEmailValid(email)) {
            showErrorWithShake(emailtext, "Invalid Email");
            return;
        }

        sendc.setText("Sending Code...");

        firestore.collection("user").whereEqualTo("email", email).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {

                DocumentSnapshot document = task.getResult().getDocuments().get(0);

                String fid = document.getId();
                fbId = fid;
                if (fid != null && !fid.isEmpty()) {
                    sendVerificationCode(fid, email);
                } else {
                    runOnUiThread(() -> {
                        sendc.setText("Send Code");
                        showErrorWithShake(emailtext, "Invalid user data.");
                    });
                }
            } else {
                runOnUiThread(() -> {
                    sendc.setText("Send Code");
                    showErrorWithShake(emailtext, "Invalid Email");
                });
            }
        });
    }

    private void sendVerificationCode(String fid, String email) {
        new Thread(() -> {
            try {
                OkHttpClient okHttpClient = new OkHttpClient();
                Request req = new Request.Builder()
                        .url("http://192.168.8.103:8080/TourEaseNew/Verify?id=" + fid + "&email=" + email)
                        .build();

                Response resp = okHttpClient.newCall(req).execute();

                if (resp.isSuccessful()) {
                    String responseText = resp.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseText).getAsJsonObject();

                    boolean success = jsonResponse.get("status").getAsBoolean();

                    if(success){
                        runOnUiThread(() -> {
                            sendc.setText(success ? "Code Sent" : "Send Code");
                            Toast.makeText(ForgotPassword.this,"Verification code sent!", Toast.LENGTH_SHORT).show();
                        });

                    }else{
                        runOnUiThread(() -> {
                            sendc.setText(success ? "Code Sent" : "Send Code");
                            Toast.makeText(ForgotPassword.this,"There is an error, try again", Toast.LENGTH_SHORT).show();
                        });

                    }

                } else {
                    runOnUiThread(() ->{
                        sendc.setText("Send Code");
                        Toast.makeText(ForgotPassword.this,"Errors", Toast.LENGTH_SHORT).show();

                    });
                }

            } catch (Exception e) {
                runOnUiThread(() ->{
                    sendc.setText("Send Code");
                });
            }
        }).start();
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
}
