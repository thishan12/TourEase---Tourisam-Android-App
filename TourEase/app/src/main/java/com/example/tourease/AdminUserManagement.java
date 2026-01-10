package com.example.tourease;

import static android.app.PendingIntent.getActivity;

import static androidx.core.app.ActivityCompat.startActivityForResult;


import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.Manifest;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Model.District;
import Model.EventCardBeen;
import Model.EventRegisterObj;
import Model.GuideRegisterObj;
import Model.HotelCardBeen;
import Model.HotelRegisterObj;
import Model.Language;
import Model.PlaceCardBean;
import Model.PlaceRegisterObj;
import Model.ReviewCard;
import Model.TourGuideCard;
import Model.UserManagingCard;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AdminUserManagement extends AppCompatActivity {

    public static final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public RecyclerView rv;

    private Uri selectedImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_user_management);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent().getBooleanExtra("isMapSelected", false)) {

        }
        if (ContextCompat.checkSelfPermission(AdminUserManagement.this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(AdminUserManagement.this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    101);
        }


        final ArrayList<UserManagingCard> rc = new ArrayList<>();

        rv = findViewById(R.id.umrecycler);

        SharedPreferences sharedPreferences = getSharedPreferences("TourEase", Context.MODE_PRIVATE);
        String userDataJson = sharedPreferences.getString("UserData", "");

        if (!userDataJson.isEmpty()) {
            Gson gson = new Gson();
            Type type = new TypeToken<HashMap<String, Object>>() {
            }.getType();
            HashMap<String, Object> userData = gson.fromJson(userDataJson, type);

            SearchView sv = findViewById(R.id.searchView);
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String s) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String s) {

                    if (userData != null && userData.containsKey("Id")) {
                        String userId = (String) userData.get("Id");
                        firestore.collection("user")
                                .orderBy("name")
                                .whereNotEqualTo(FieldPath.documentId(), userId).get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if (task.isSuccessful()) {
                                            QuerySnapshot querySnapshot = task.getResult();

                                            rc.clear();

                                            for (DocumentSnapshot document : querySnapshot) {

                                                String name = document.getString("name");

                                                if (name != null && name.toLowerCase().contains(s.toLowerCase())) {

                                                    String role = document.getString("role");
                                                    String phone = document.getString("mobile");
                                                    String email = document.getString("email");
                                                    String status = document.getString("status");
                                                    String image = document.getString("image");
                                                    String id = document.getId();


                                                    rc.add(new UserManagingCard(id, image, name, email, phone, role, status));
                                                }

                                            }
                                            rv.getAdapter().notifyDataSetChanged();
                                        }
                                    }
                                });
                    }

                    return false;
                }
            });

            if (userData != null && userData.containsKey("Id")) {

                String userId = (String) userData.get("Id");
                firestore.collection("user")
                        .orderBy("name")
                        .whereNotEqualTo(FieldPath.documentId(), userId).get()
                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                if (task.isSuccessful()) {
                                    QuerySnapshot querySnapshot = task.getResult();
                                    rc.clear();
                                    for (DocumentSnapshot document : querySnapshot) {

                                        String role = document.getString("role");
                                        String name = document.getString("name");
                                        String phone = document.getString("mobile");
                                        String email = document.getString("email");
                                        String status = document.getString("status");
                                        String image = document.getString("image");
                                        String id = document.getId();


                                        rc.add(new UserManagingCard(id, image, name, email, phone, role, status));
                                    }
                                    rv.getAdapter().notifyDataSetChanged();
                                }
                            }
                        });
            }
        }
        LinearLayoutManager llm3 = new LinearLayoutManager(AdminUserManagement.this);
        llm3.setOrientation(RecyclerView.VERTICAL);
        rv.setLayoutManager(llm3);
        rv.setAdapter(new UserManageAdapter(rc, this, rv));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && requestCode == 100) {
            if (data != null) {
                UserManageAdapter.urs = data.getData();

                selectedImageUri = data.getData();

                if (selectedImageUri != null) {
                    Glide.with(this)
                            .load(selectedImageUri)
                            .transition(DrawableTransitionOptions.withCrossFade())
                            .into(UserManageAdapter.imgv);
                }
//                Uri imageUri = Uri.parse(String.valueOf(urs));


                UserManageAdapter.filepath = getRealPathFromURI(data.getData());

//                ImageView imageView = findViewById(R.id.someImageView);
//                imageView.setImageURI(selectedImageUri);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(AdminUserManagement.this, "Permission Granted Reselect Photo", Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(AdminUserManagement.this, "Permission denied to read your External storage", Toast.LENGTH_SHORT).show();
            }
        }
    }


    public Uri getUri() {
        return selectedImageUri;
    }

    private String getRealPathFromURI(Uri uri) {
        String path = null;
        Cursor cursor = null;
        try {
            String[] proj = {MediaStore.Images.Media.DATA};
            cursor = getContentResolver().query(uri, proj, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                path = cursor.getString(columnIndex);
            }
        } catch (Exception e) {
            Log.e("AdminUserManagement", "Error getting file path", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return path;
    }
}

class UserManageAdapter extends RecyclerView.Adapter<UserManageHolder> {

    private Activity ac;
    private ArrayList<UserManagingCard> rc;

    private RecyclerView rcv;

    private BottomSheetDialog bottomSheetDialog;

    public static Uri urs;

    public static ImageView imgv;
    public static String filepath;
    private String title;
    private String description;
    private String tprice;
    private String phone;
    private String hotelame;
    private String sdate;
    private String stime;

    private String venue;

    private String dis;

    private String lang;

    private ArrayList<Language> langList = new ArrayList<>();

    private ArrayList<District> disList = new ArrayList<>();

    private AutoCompleteTextView acp;

    private AutoCompleteTextView acp1;

    private GuideRegisterObj gro = null;

    private String districtss = "";
    private String languages = "";

    public static final FirebaseFirestore firestore = FirebaseFirestore.getInstance();

    public UserManageAdapter(ArrayList<UserManagingCard> rc, Activity acs, RecyclerView rv) {
        this.rc = rc;
        this.ac = acs;
        rcv = rv;
    }

    @NonNull
    @Override
    public UserManageHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v1 = LayoutInflater.from(parent.getContext()).inflate(R.layout.admin_user_card, parent, false);
        return new UserManageHolder(v1);
    }

    @Override
    public void onBindViewHolder(@NonNull UserManageHolder holder, int position) {

        int pos = position;

        holder.name.setText(rc.get(position).getName());
        holder.email.setText(rc.get(position).getEmail());
        holder.mobile.setText(rc.get(position).getMobile());
        holder.role.setText(rc.get(position).getRole());
        String st = rc.get(position).getActive_button();
        String role = rc.get(position).getRole();

        if (st.equals("Active")) {
            holder.btn.setBackgroundColor(ac.getResources().getColor(android.R.color.holo_green_light));
            holder.btn.setText("Active");
        } else {
            holder.btn.setText("Inactive");
        }

        holder.btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                HashMap<String, Object> map = new HashMap<>();
                if (st.equals("Active")) {
                    map.put("status", "InActive");
                    AdminUserManagement.firestore.collection("user").document(rc.get(pos).getId()).update(map);
                    rc.get(pos).setActive_button("InActive");
                    updateStatus(rc.get(pos).getRole(), rc.get(pos).getId(), "2");

                    ac.runOnUiThread(() -> {
                        ((UserManageAdapter) rcv.getAdapter()).notifyItemChanged(pos);
                    });

                } else {
                    map.put("status", "Active");
                    AdminUserManagement.firestore.collection("user").document(rc.get(pos).getId()).update(map);
                    rc.get(pos).setActive_button("Active");
                    updateStatus(rc.get(pos).getRole(), rc.get(pos).getId(), "1");
                    ac.runOnUiThread(() -> {
                        ((UserManageAdapter) rcv.getAdapter()).notifyItemChanged(pos);
                    });
                }

            }
        });

        Glide.with(ac)
                .load(rc.get(position).getImage())
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(holder.imgv);

        if (role.equals("User")) {
            holder.r1.setChecked(true);
            holder.r1.setEnabled(true);
            holder.r2.setEnabled(true);
            holder.r3.setEnabled(true);
            holder.r4.setEnabled(true);
            holder.r5.setEnabled(true);
        } else {
            if (role.equals("Place")) {
                holder.r2.setChecked(true);
                holder.r2.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {

                        getIds(rc.get(pos).getId(), "place");
                        return false;
                    }
                });
                holder.r1.setEnabled(false);
                holder.r3.setEnabled(false);
                holder.r4.setEnabled(false);
                holder.r5.setEnabled(false);
            } else if (role.equals("Hotel")) {
                holder.r3.setChecked(true);
                holder.r3.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {

                        getIds(rc.get(pos).getId(), "hotel");
                        return false;
                    }
                });
                holder.r1.setEnabled(false);
                holder.r2.setEnabled(false);
                holder.r4.setEnabled(false);
                holder.r5.setEnabled(false);

            } else if (role.equals("Events")) {
                holder.r5.setChecked(true);
                holder.r5.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {

                        getIds(rc.get(pos).getId(), "event");
                        return false;
                    }
                });
                holder.r1.setEnabled(false);
                holder.r3.setEnabled(false);
                holder.r2.setEnabled(false);
                holder.r4.setEnabled(false);
            } else if (role.equals("Guide")) {
                holder.r4.setChecked(true);
                holder.r4.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View view) {

                        getIds(rc.get(pos).getId(), "guide");
                        return false;
                    }
                });
                holder.r1.setEnabled(false);
                holder.r3.setEnabled(false);
                holder.r2.setEnabled(false);
                holder.r5.setEnabled(false);
            }
        }

        if (!role.equals("Place")) {
            holder.r2.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {

                    bottomSheetDialog = new BottomSheetDialog(ac);
                    View v1 = LayoutInflater.from(ac).inflate(R.layout.place_register, null);

                    imgv = v1.findViewById(R.id.imageView37);

                    Button ptoSelect = v1.findViewById(R.id.ptoselect);
                    ptoSelect.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            intent.setType("image/*");
                            ((Activity) ac).startActivityForResult(intent, 100);

                            urs = ((AdminUserManagement) ac).getUri();


                        }
                    });


//                        ac.runOnUiThread(() -> {
//                            Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
//                        });

                    v1.findViewById(R.id.selectlocation).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            EditText titleEdit = v1.findViewById(R.id.placetitle);
                            title = titleEdit.getText().toString();

                            EditText descriptions = v1.findViewById(R.id.placedesciptions);
                            description = descriptions.getText().toString();

                            EditText pri = v1.findViewById(R.id.price);
                            tprice = pri.getText().toString();

                            EditText ph = v1.findViewById(R.id.phonenumber);
                            phone = ph.getText().toString();

                            if (title.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (description.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Description Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (tprice.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Price Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (phone.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Mobile Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (urs == null) {
                                Log.d("AdminUserManagement", "Selected Image URI: " + urs);

                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Image Cannot Be Empty", Toast.LENGTH_SHORT).show();

                                });
                            } else {
                                Intent i = new Intent(ac, MarkLocation.class);

                                PlaceRegisterObj pro = new PlaceRegisterObj(rc.get(pos).getId(), title, description, tprice, phone, String.valueOf(urs), null, null);
                                i.putExtra("placeData", pro);

                                ac.startActivity(i);
                            }

                        }
                    });


                    bottomSheetDialog.setContentView(v1);
                    bottomSheetDialog.show();
                    return false;
                }
            });
        }

        if (!role.equals("Hotel")) {

            holder.r3.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {

                    bottomSheetDialog = new BottomSheetDialog(ac);
                    View v1 = LayoutInflater.from(ac).inflate(R.layout.hotelregister, null);

                    imgv = v1.findViewById(R.id.himageView37);

                    Button ptoSelect = v1.findViewById(R.id.hptoselect);
                    ptoSelect.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            intent.setType("image/*");
                            ((Activity) ac).startActivityForResult(intent, 100);

                            urs = ((AdminUserManagement) ac).getUri();

                        }
                    });


//                        ac.runOnUiThread(() -> {
//                            Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
//                        });

                    v1.findViewById(R.id.hselectlocation).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            EditText titleEdit = v1.findViewById(R.id.hoteltitle);
                            title = titleEdit.getText().toString();

                            EditText descriptions = v1.findViewById(R.id.hoteldesciptions);
                            description = descriptions.getText().toString();

                            EditText pri = v1.findViewById(R.id.hprice);
                            tprice = pri.getText().toString();

                            EditText ame = v1.findViewById(R.id.hotelamenities);
                            hotelame = ame.getText().toString();

                            EditText ph = v1.findViewById(R.id.hphonenumber);
                            phone = ph.getText().toString();

                            if (title.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (description.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Description Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (hotelame.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Amenities Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (tprice.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Price Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (phone.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Mobile Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (urs == null) {
                                Log.d("AdminUserManagement", "Selected Image URI: " + urs);

                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Image Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });

                            } else {
                                Intent i = new Intent(ac, MarkLocation.class);

                                HotelRegisterObj hro = new HotelRegisterObj(rc.get(pos).getId(), title, description, hotelame, tprice, phone, String.valueOf(urs), null, null);
                                i.putExtra("hotelData", hro);

                                ac.startActivity(i);
                            }

                        }
                    });


                    bottomSheetDialog.setContentView(v1);
                    bottomSheetDialog.show();
                    return false;
                }
            });
        }

        if (!role.equals("Events")) {
            holder.r5.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {

                    bottomSheetDialog = new BottomSheetDialog(ac);
                    View v1 = LayoutInflater.from(ac).inflate(R.layout.event_register, null);

                    imgv = v1.findViewById(R.id.himageView37);

                    Button ptoSelect = v1.findViewById(R.id.hptoselect);
                    ptoSelect.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            intent.setType("image/*");
                            ((Activity) ac).startActivityForResult(intent, 100);

                            urs = ((AdminUserManagement) ac).getUri();

                        }
                    });

////                        ac.runOnUiThread(() -> {
////                            Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
////                        });
//
                    v1.findViewById(R.id.onbTimeText).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(ac);
                            View dialogView = ac.getLayoutInflater().inflate(R.layout.time_picker_dialog, null);
                            TimePicker timePicker = dialogView.findViewById(R.id.timePicker);

                            builder.setView(dialogView);
                            AlertDialog dialog = builder.create();

                            dialog.setOnCancelListener(dialogInterface -> {
                                String selectedTime = timePicker.getHour() + ":" + String.format("%02d", timePicker.getMinute());
                                EditText time = v1.findViewById(R.id.onbTimeText);
                                time.setText(selectedTime);
                            });

                            dialog.show();
                        }
                    });
                    v1.findViewById(R.id.onbText).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            AlertDialog.Builder builder = new AlertDialog.Builder(ac);
                            View dialogView = ac.getLayoutInflater().inflate(R.layout.calender_dialog, null);
                            CalendarView calendarView = dialogView.findViewById(R.id.calendarView);
                            calendarView.setMinDate(System.currentTimeMillis() - 1000);

                            builder.setView(dialogView);
                            AlertDialog dialog = builder.create();

                            calendarView.setOnDateChangeListener((views, year, month, dayOfMonth) -> {
                                dialog.dismiss();

                                String selectedDate = year + "-" + (month + 1) + "-" + dayOfMonth;

                                EditText date = v1.findViewById(R.id.onbText);

                                date.setText(selectedDate);
                            });

                            dialog.show();
                        }
                    });

                    v1.findViewById(R.id.hselectlocation).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            EditText titleEdit = v1.findViewById(R.id.hoteltitle);
                            title = titleEdit.getText().toString();

                            EditText descriptions = v1.findViewById(R.id.hoteldesciptions);
                            description = descriptions.getText().toString();

                            EditText pri = v1.findViewById(R.id.hprice);
                            tprice = pri.getText().toString();

                            EditText date = v1.findViewById(R.id.onbText);
                            sdate = date.getText().toString();

                            EditText time = v1.findViewById(R.id.onbTimeText);
                            stime = time.getText().toString();

                            EditText ven = v1.findViewById(R.id.ven);
                            venue = ven.getText().toString();

                            EditText ph = v1.findViewById(R.id.hphonenumber);
                            phone = ph.getText().toString();

                            if (title.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (description.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Description Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (sdate.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Date Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (stime.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Time Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (venue.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Venue Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (tprice.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Price Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (phone.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Mobile Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (urs == null) {
                                Log.d("AdminUserManagement", "Selected Image URI: " + urs);

                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Image Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });

                            } else {
                                Intent i = new Intent(ac, MarkLocation.class);

                                String newd = sdate + " " + stime;

                                EventRegisterObj ero = new EventRegisterObj(title, rc.get(pos).getId(), description, tprice, phone, String.valueOf(urs), newd, venue, null, null);
                                i.putExtra("eventData", ero);

                                ac.startActivity(i);
                            }

                        }
                    });


                    bottomSheetDialog.setContentView(v1);
                    bottomSheetDialog.show();
                    return false;
                }
            });
        }

        if (!role.equals("Guide")) {
            holder.r4.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {

                    bottomSheetDialog = new BottomSheetDialog(ac);
                    View v1 = LayoutInflater.from(ac).inflate(R.layout.tour_guide_register, null);

                    imgv = v1.findViewById(R.id.himageView37);

                    acp = v1.findViewById(R.id.destrict);

                    acp1 = v1.findViewById(R.id.langua);

                    LoadLanAndDis();

                    Button ptoSelect = v1.findViewById(R.id.hptoselect);
                    ptoSelect.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            intent.setType("image/*");
                            ((Activity) ac).startActivityForResult(intent, 100);

                            urs = ((AdminUserManagement) ac).getUri();

                        }
                    });

////                        ac.runOnUiThread(() -> {
////                            Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
////                        });
//

                    v1.findViewById(R.id.hselectlocation).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            EditText titleEdit = v1.findViewById(R.id.hoteltitle);
                            title = titleEdit.getText().toString();

                            EditText descriptions = v1.findViewById(R.id.hoteldesciptions);
                            description = descriptions.getText().toString();

                            EditText pri = v1.findViewById(R.id.hprice);
                            tprice = pri.getText().toString();

                            EditText ph = v1.findViewById(R.id.hphonenumber);
                            phone = ph.getText().toString();

                            dis = acp.getText().toString();

                            lang = acp1.getText().toString();

                            if (title.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Title Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (description.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Description Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (tprice.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Price Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (phone.isEmpty()) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Mobile Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });
                            } else if (urs == null) {
                                Log.d("AdminUserManagement", "Selected Image URI: " + urs);

                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Image Cannot Be Empty", Toast.LENGTH_SHORT).show();
                                });

                            } else if (dis.equals("Select District")) {
                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Select District", Toast.LENGTH_SHORT).show();
                                });
                            } else if (lang.equals("Select Language")) {
                                // Log.d("AdminUserManagement", "Selected Image URI: " + urs);

                                ac.runOnUiThread(() -> {
                                    Toast.makeText(ac, "Select Language", Toast.LENGTH_SHORT).show();
                                });

                            } else {

                                String di = acp.getText().toString();
                                String la = acp1.getText().toString();

                                if (!di.equals("Select District")) {
                                    for (District district : disList) {
                                        if (district.getDistrict().equalsIgnoreCase(di)) {
                                            if (district.getId() != -1) {
                                                districtss = String.valueOf(district.getId());
                                            }
                                        }
                                    }
                                }

                                if (!la.equals("Select Language")) {

                                    for (Language language : langList) {
                                        if (language.getLanguage().equalsIgnoreCase(la)) {
                                            if (language.getId() != -1) {
                                                languages = String.valueOf(language.getId());
                                            }
                                        }
                                    }

                                }

                                gro = new GuideRegisterObj(rc.get(pos).getId(), title, description, tprice, phone, String.valueOf(urs), districtss, languages);
                                uploadImageToCloudinary(urs);

//                                Intent i = new Intent(ac, MarkLocation.class);
//
//                                String newd = sdate + " " + stime;
//
//                                EventRegisterObj ero = new EventRegisterObj(title, rc.get(pos).getId(), description, tprice, phone, String.valueOf(urs), newd, venue, null, null);
//                                i.putExtra("eventData",ero);
//
//                                ac.startActivity(i);


                            }

                        }
                    });


                    bottomSheetDialog.setContentView(v1);
                    bottomSheetDialog.show();
                    return false;
                }
            });
        }

    }

    private void uploadImageToCloudinary(Uri imageUri) {

        String cloudinaryUrl = "https://api.cloudinary.com/v1_1/ds5sq9y4h/image/upload";
        String uploadPreset = "ml_default";

        String filePath = getRealPathFromURI(imageUri);

        if (filePath == null) {
            ac.runOnUiThread(() -> Toast.makeText(ac, "Error: File path not found", Toast.LENGTH_SHORT).show());
            return;
        } else {
            File file = new File(filePath);
            RequestBody fileBody = RequestBody.create(MediaType.parse("image/*"), file);

            MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", file.getName(), fileBody);
            RequestBody presetBody = RequestBody.create(MediaType.parse("text/plain"), uploadPreset);

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(cloudinaryUrl)
                    .post(new MultipartBody.Builder().setType(MultipartBody.FORM)
                            .addPart(filePart)
                            .addPart(MultipartBody.Part.createFormData("upload_preset", uploadPreset))
                            .build())
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    ac.runOnUiThread(() -> Toast.makeText(ac, "Upload failed", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if (response.isSuccessful()) {
                        String jsonResponse = response.body().string();
                        Log.i("Cloudinary Response", jsonResponse);

                        JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();
                        String imageUrl = jsonObject.get("secure_url").getAsString();

                        gro.setUri(imageUrl);
                        SaveGuide();

                    } else {
                        ac.runOnUiThread(() -> Toast.makeText(ac, "Upload failed", Toast.LENGTH_SHORT).show());
                    }
                }
            });
        }


    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = ac.getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor != null) {
            cursor.moveToFirst();
            int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            String filePath = cursor.getString(columnIndex);
            cursor.close();
            return filePath;
        }
        return null;
    }

    private void SaveGuide() {

        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/SaveGuide";

        Gson gson = new Gson();
        String json = gson.toJson(gro);

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json"), json);

        Request req = new Request.Builder()
                .url(url)
                .post(body)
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

                        HashMap<String, Object> map = new HashMap<>();

                        map.put("role", "Guide");

                        firestore.collection("user").document(gro.getId()).update(map).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {

//                                Snackbar sk = Snackbar.make(findViewById(android.R.id.content), "Successfully Saved", BaseTransientBottomBar.LENGTH_LONG);
//                                sk.show();

                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                ac.runOnUiThread(() -> Toast.makeText(ac, "Failed", Toast.LENGTH_SHORT).show());
                            }
                        });

                    } else {
                        ac.runOnUiThread(() -> Toast.makeText( ac, "Failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    ac.runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(ac, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                ac.runOnUiThread(() -> Toast.makeText(ac, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
    public void LoadLanAndDis() {
        OkHttpClient okHttpClient = new OkHttpClient();
        String url = "http://192.168.8.103:8080/TourEaseNew/LoadLanguage";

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
                        Gson gson = new Gson();

                        JsonArray placesArray = jsonResponse.get("lan").getAsJsonArray();
                        List<String> languageNames = new ArrayList<>();

                        for (JsonElement element : placesArray) {
                            JsonObject lanJson = element.getAsJsonObject();
                            int id = lanJson.get("id").getAsInt();
                            String language = lanJson.get("name").getAsString();

                            langList.add(new Language(id, language));
                            languageNames.add(language);
                        }

                        JsonArray disArray = jsonResponse.get("dis").getAsJsonArray();
                        List<String> districtNames = new ArrayList<>();

                        for (JsonElement element : disArray) {
                            JsonObject disJson = element.getAsJsonObject();

                            int id = disJson.get("id").getAsInt();
                            String district = disJson.get("district").getAsString();

                            disList.add(new District(id, district));
                            districtNames.add(district);
                        }

                        ac.runOnUiThread(() -> {

                            ArrayAdapter<String> langAdapter = new ArrayAdapter<>(ac, R.layout.spinner_dropdown, districtNames);
                            acp.setAdapter(langAdapter);

                            ArrayAdapter<String> disAdapter = new ArrayAdapter<>(ac, R.layout.spinner_dropdown, languageNames);
                            acp1.setAdapter(disAdapter);
                        });

                    } else {
                        ac.runOnUiThread(() ->
                                Toast.makeText(ac, "Failed to update languages and districts", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    ac.runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(ac, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                ac.runOnUiThread(() -> Toast.makeText(ac, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    public int getItemCount() {
        return rc.size();
    }


    private void updateStatus(String list, String id, String status) {

        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/UpdateStatus?id=" + id + "&list=" + list + "&status=" + status;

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
                        ac.runOnUiThread(() ->
                                Toast.makeText(ac, "Success", Toast.LENGTH_SHORT).show());
                    } else {
                        ac.runOnUiThread(() ->
                                Toast.makeText(ac, "Failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    ac.runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(ac, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                ac.runOnUiThread(() -> Toast.makeText(ac, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();

    }

    private void getIds(String userId, String list) {

        OkHttpClient okHttpClient = new OkHttpClient();

        String url = "http://192.168.8.103:8080/TourEaseNew/LoadIds?id=" + userId + "&list=" + list;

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
                        if (list.equals("place")) {
                            Intent i = new Intent(ac, PlaceSingleView.class);
                            i.putExtra("id", jsonResponse.get("id").getAsInt());
                            ac.startActivity(i);
                        } else if (list.equals("hotel")) {
                            Intent i = new Intent(ac, HotelSingleView.class);
                            i.putExtra("id", jsonResponse.get("id").getAsInt());
                            ac.startActivity(i);
                        } else if (list.equals("event")) {
                            Intent i = new Intent(ac, EventsSingleView.class);
                            i.putExtra("id", jsonResponse.get("id").getAsInt());
                            ac.startActivity(i);
                        } else if (list.equals("guide")) {
                            Intent i = new Intent(ac, TourGuideSingleView.class);
                            i.putExtra("id", jsonResponse.get("id").getAsInt());
                            ac.startActivity(i);
                        }

                    } else {
                        ac.runOnUiThread(() ->
                                Toast.makeText(ac, "Failed", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    ac.runOnUiThread(() -> {
                        Log.e("TourEase", "Error: " + resp.code());
                        Toast.makeText(ac, "Error fetching data", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
                ac.runOnUiThread(() -> Toast.makeText(ac, "Network error", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}

class UserManageHolder extends RecyclerView.ViewHolder {

    TextView name;
    TextView email;
    TextView mobile;
    TextView role;

    Button btn;

    ImageView imgv;

    RadioButton r1;
    RadioButton r2;
    RadioButton r3;
    RadioButton r4;
    RadioButton r5;

    public UserManageHolder(@NonNull View itemView) {
        super(itemView);

        name = itemView.findViewById(R.id.hbname);
        email = itemView.findViewById(R.id.hbonb);
        mobile = itemView.findViewById(R.id.hbrooms);
        role = itemView.findViewById(R.id.hbout);
        btn = itemView.findViewById(R.id.hbaccept);
        imgv = itemView.findViewById(R.id.hbimg);
        r1 = itemView.findViewById(R.id.radioButton2);
        r2 = itemView.findViewById(R.id.radioButton3);
        r3 = itemView.findViewById(R.id.radioButton4);
        r4 = itemView.findViewById(R.id.radioButton5);
        r5 = itemView.findViewById(R.id.radioButton6);
    }
}
