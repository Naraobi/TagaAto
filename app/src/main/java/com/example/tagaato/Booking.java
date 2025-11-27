package com.example.tagaato;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class Booking extends AppCompatActivity {

    private EditText JobName, Jobtype, Jobdate, locationtype;
    private ImageView backArrow;
    private Calendar calendar;
    private List<String> selectedTimes = new ArrayList<>();

    private long postId;
    private String laborerId;
    private String clientId;
    private String salary;
    private ActivityResultLauncher<Intent> coinShopLauncher;

    private CircleImageView profileImage;
    private TextView titleText, subtitle, subsalary;

    private String jobNameFromIntent;
    private String jobTypeFromIntent;
    private String jobDateFromIntent;

    private TextView tvCoinCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tobook);

        initViews();
        retrieveIntentData();
        setupTimeButtons();
        setupDatePicker();
        setupBackArrow();
        setupConfirmButton();
        prefillBookingFields();

        coinShopLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String updatedCoins = data.getStringExtra("TOTAL_COINS");
                            if (updatedCoins != null) {
                                tvCoinCount.setText(updatedCoins);
                                getSharedPreferences("UserData", MODE_PRIVATE)
                                        .edit()
                                        .putString("tvCoinCount", updatedCoins)
                                        .apply();
                            }
                        }
                    }
                }
        );
    }

    private void initViews() {
        titleText = findViewById(R.id.titleText);
        subtitle = findViewById(R.id.subtitle);
        subsalary = findViewById(R.id.subsalary);
        JobName = findViewById(R.id.JobName);
        Jobtype = findViewById(R.id.Jobtype);
        Jobdate = findViewById(R.id.Jobdate);
        locationtype = findViewById(R.id.locationtype);
        backArrow = findViewById(R.id.imageViews);
        profileImage = findViewById(R.id.profileImage);
    }

    private void getPostDetails(int postId) {
        String url = "https://tagaato.swuitapp.com/TagaAto/get_post_details.php?post_id=" + postId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            JSONObject post = json.getJSONObject("post");

                            JobName.setText(post.getString("jobName"));
                            Jobtype.setText(post.getString("jobType"));
                            subtitle.setText(post.getString("available_days"));
                            titleText.setText(post.getString("username"));
                            subsalary.setText("₱" + post.getString("salary"));
                            laborerId = post.getString("laborer_id");

                            salary = post.getString("salary");

                            String photoUrl = post.getString("photo");
                            if (!photoUrl.isEmpty()) {
                                Glide.with(Booking.this).load(photoUrl).into(profileImage);
                            }

                            findViewById(R.id.button3).setEnabled(true);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        // Parsing error handled silently
                    }
                },
                error -> {
                    Log.e("Booking", "Volley Error: " + error.getMessage());
                    // Network error handled silently
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void retrieveIntentData() {
        Intent intent = getIntent();

        postId = intent.getLongExtra("post_id", 0);
        salary = intent.getStringExtra("salary");
        jobNameFromIntent = intent.getStringExtra("jobName");
        jobTypeFromIntent = intent.getStringExtra("jobType");
        jobDateFromIntent = intent.getStringExtra("jobDate");

        String laborerNameFromIntent = intent.getStringExtra("laborer_name");
        String availableDaysFromIntent = intent.getStringExtra("available_days");
        String photoUrlFromIntent = intent.getStringExtra("photo");

        String laborerIdFromIntent = intent.getStringExtra("laborer_id");
        if (laborerIdFromIntent != null && !laborerIdFromIntent.isEmpty()) {
            laborerId = laborerIdFromIntent;
        }

        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String role = prefs.getString("role", "").trim();

        String loggedInLaborerId = prefs.getString("laborer_id", "0");
        String loggedInClientId = prefs.getString("client_id", "0");

        if ("laborer".equalsIgnoreCase(role)) {
            laborerId = loggedInLaborerId;
            clientId = intent.getStringExtra("client_id");
            if (clientId == null || clientId.isEmpty()) {
                finish();
                return;
            }
        } else if ("client".equalsIgnoreCase(role)) {
            clientId = loggedInClientId;
            if (laborerId == null || laborerId.isEmpty()) {
                laborerId = intent.getStringExtra("laborer_id");
            }
            if (laborerId == null || laborerId.isEmpty()) {
                finish();
                return;
            }
        } else {
            finish();
            return;
        }

        if (postId != 0) {
            getPostDetails((int) postId);
        } else {
            if (laborerNameFromIntent != null) titleText.setText(laborerNameFromIntent);
            if (availableDaysFromIntent != null) subtitle.setText(availableDaysFromIntent);
            if (photoUrlFromIntent != null && !photoUrlFromIntent.isEmpty()) {
                Glide.with(this).load(photoUrlFromIntent).into(profileImage);
            }
        }

        Log.d("BookingActivity", "Role=" + role + ", laborerId=" + laborerId + ", clientId=" + clientId + ", postId=" + postId);
    }

    private void setupTimeButtons() {
        int[] buttonIds = {
                R.id.myButton, R.id.myButton1, R.id.myButton2, R.id.myButton3,
                R.id.myButton4, R.id.myButton5, R.id.myButton6, R.id.myButton7, R.id.myButton8
        };

        String[] times = {"9:00", "10:00", "11:00", "1:00", "2:00", "3:00", "4:00", "5:00", "6:00"};

        for (int i = 0; i < buttonIds.length; i++) {
            MaterialButton btn = findViewById(buttonIds[i]);
            String time = times[i];
            btn.setOnClickListener(v -> toggleTimeButton(btn, time));
        }
    }

    private void toggleTimeButton(MaterialButton button, String time) {
        boolean isSelected = !button.isSelected();
        button.setSelected(isSelected);

        if (isSelected) selectedTimes.add(time);
        else selectedTimes.remove(time);

        // Toast removed
    }

    private void setupDatePicker() {
        calendar = Calendar.getInstance();
        if (jobDateFromIntent != null && !jobDateFromIntent.isEmpty()) {
            Jobdate.setText(jobDateFromIntent);
        }
        Jobdate.setOnClickListener(v -> new DatePickerDialog(
                Booking.this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateLabel();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show());
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Jobdate.setText(sdf.format(calendar.getTime()));
    }

    private void setupBackArrow() {
        backArrow.setOnClickListener(v -> finish());
    }

    private void setupConfirmButton() {
        findViewById(R.id.button3).setOnClickListener(v -> showConfirmDialog());
    }

    private void showConfirmDialog() {
        if (laborerId == null || laborerId.isEmpty()) return;

        String url = "https://tagaato.swuitapp.com/TagaAto/get_modal_details.php?laborer_id=" + laborerId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            JSONObject data = json.getJSONObject("data");

                            String laborerName = data.getString("laborerName");
                            String jobName = data.getString("JobName");
                            String location = data.getString("location");

                            showBookingDialog(laborerName, jobName, location);

                        } else {
                            // Toast removed
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        // Toast removed
                    }
                },
                error -> {
                    // Toast removed
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void showBookingDialog(String laborerName, String jobName, String location) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_confirm_booking, null);
        builder.setView(dialogView);

        final android.app.AlertDialog dialog = builder.create();
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        TextView tvCoinCount = dialogView.findViewById(R.id.tvCoinCount);
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String coinBalance = prefs.getString("tvCoinCount", "0");
        tvCoinCount.setText(coinBalance);

        TextView tvConfirmMessage = dialogView.findViewById(R.id.tvConfirmMessage);
        TextView tvJobName = dialogView.findViewById(R.id.tvJobName);
        TextView tvLocation = dialogView.findViewById(R.id.tvLocation);
        TextView tvService = dialogView.findViewById(R.id.tvservice);
        TextView tvTerm = dialogView.findViewById(R.id.tvTerm);
        View btnAddCoin = dialogView.findViewById(R.id.btnAddCoin);
        android.widget.Button btnConfirm = dialogView.findViewById(R.id.button3);

        tvConfirmMessage.setText(laborerName);
        tvJobName.setText(jobName);
        tvLocation.setText(location);

        tvTerm.setOnClickListener(v -> {
            Intent intent = new Intent(Booking.this, TermsandConditions2.class);
            startActivity(intent);
            dialog.dismiss();
        });

        int serviceFee = 10;
        tvService.setText("Service Fee: " + serviceFee + " Coins");

        btnAddCoin.setOnClickListener(v -> {
            Intent intent = new Intent(Booking.this, CoinShop.class);
            intent.putExtra("TOTAL_COINS", coinBalance);
            startActivity(intent);
            dialog.dismiss();
        });

        btnConfirm.setOnClickListener(v -> {
            int updatedCoinBalance = Integer.parseInt(prefs.getString("tvCoinCount", "0"));

            if (updatedCoinBalance == 0) {
                Intent intent = new Intent(Booking.this, CoinShop.class);
                intent.putExtra("TOTAL_COINS", coinBalance);
                startActivity(intent);
                dialog.dismiss();
                return;
            }

            if (updatedCoinBalance >= serviceFee) {
                int newBalance = updatedCoinBalance - serviceFee;
                prefs.edit().putString("tvCoinCount", String.valueOf(newBalance)).apply();

                confirmBooking();
                // Toast removed
                dialog.dismiss();
            } else {
                Intent intent = new Intent(Booking.this, CoinShop.class);
                intent.putExtra("TOTAL_COINS", coinBalance);
                startActivity(intent);
                dialog.dismiss();
            }
        });

        dialog.show();

        View btnCancel = dialog.findViewById(R.id.Term);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        } else {
            View fallback = dialogView.findViewById(R.id.Term);
            if (fallback != null) fallback.setOnClickListener(v -> dialog.dismiss());
        }
    }

    private void applyDeduction(String clientId, String bookingId) {
        String url = "https://tagaato.swuitapp.com/TagaAto/deduction.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        // Toasts removed
                    } catch (JSONException e) {
                        e.printStackTrace();
                        // Toast removed
                    }
                },
                error -> {
                    // Toast removed
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("client_id", clientId);
                params.put("booking_id", bookingId);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void confirmBooking() {
        String jobName = JobName.getText().toString().trim();
        String jobType = Jobtype.getText().toString().trim();
        String date = Jobdate.getText().toString().trim();
        String location = locationtype.getText().toString().trim();
        String timeslots = String.join(",", selectedTimes);

        if (jobName.isEmpty() || jobType.isEmpty() || date.isEmpty() || location.isEmpty()) {
            return;
        }
        sendBookingToServer(jobName, jobType, date, location, salary, timeslots);
    }

    private void sendBookingToServer(String jobName, String jobType, String date, String location,
                                     String salary, String timeslots) {
        String url = "https://tagaato.swuitapp.com/TagaAto/add_booking.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            String bookingId = json.getString("booking_id");
                            applyDeduction(clientId, bookingId);

                            Intent intent = new Intent(Booking.this, Main.class);
                            intent.putExtra("select_tab", "activity");
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(intent);
                            finish();
                        } else {
                            // Toast removed
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        // Toast removed
                    }
                },
                error -> {
                    // Toast removed
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("post_id", String.valueOf(postId));
                params.put("laborer_id", laborerId);
                params.put("client_id", clientId);
                params.put("jobName", jobName);
                params.put("jobType", jobType);
                params.put("date", date);
                params.put("location", location);
                params.put("salary", salary != null ? salary : "");
                params.put("timeslots", timeslots);
                params.put("status", "Pending");
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void prefillBookingFields() {
        JobName.setText(jobNameFromIntent != null ? jobNameFromIntent : "");
        Jobtype.setText(jobTypeFromIntent != null ? jobTypeFromIntent : "");
        if (salary != null && !salary.isEmpty() && !"null".equalsIgnoreCase(salary)) {
            subsalary.setText("₱" + salary);
        } else {
            subsalary.setText("No salary listed");
        }
    }
}
