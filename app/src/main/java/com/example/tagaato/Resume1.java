package com.example.tagaato;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Resume1 extends AppCompatActivity {

    private EditText editFirstName, editLastName, editContact, editLocation, editTextDate;
    private AutoCompleteTextView spinnerGender, spinnerMaritalStatus;

    LinearLayout stepContainer;
    private FrameLayout circle1, circle2, circle3;
    private android.view.View rect1, rect2;
    private Calendar selectedCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resume1);

        // Initialize views
        ImageView arrowBack = findViewById(R.id.imageViews);
        Button nextButton = findViewById(R.id.button2);
        editTextDate = findViewById(R.id.EditTexts1);
        editFirstName = findViewById(R.id.EditText0);
        editLastName = findViewById(R.id.EditText);
        editContact = findViewById(R.id.editTextPhone);
        editLocation = findViewById(R.id.EditTexts2);
        spinnerGender = findViewById(R.id.spinnerGender);
        spinnerMaritalStatus = findViewById(R.id.spinnerMaritalStatus);
        stepContainer = findViewById(R.id.progressLayout);

        circle1 = findViewById(R.id.circle1);
        circle2 = findViewById(R.id.circle2);
        circle3 = findViewById(R.id.circle3);
        rect1 = findViewById(R.id.rect1);
        rect2 = findViewById(R.id.rect2);

        highlightStep(1);

        // Load SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);

        // Restore text fields
        restoreEditText(editFirstName, prefs, "firstName", "Enter first name");
        restoreEditText(editLastName, prefs, "lastName", "Enter last name");
        restoreEditText(editContact, prefs, "contact", "Enter contact number");

        // Restore barangay (address) from Location
        String storedBarangay = prefs.getString("barangay", "");
        editLocation.setText(storedBarangay.isEmpty() ? "Select your barangay" : storedBarangay);
        editLocation.setFocusable(false);
        editLocation.setClickable(false);

        // Setup AutoCompleteTextView adapters
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                this, R.array.gender_options, R.layout.spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
        spinnerGender.setInputType(0); // disable keyboard
        spinnerGender.setOnClickListener(v -> spinnerGender.showDropDown());
        spinnerGender.setDropDownBackgroundResource(R.drawable.edit_text);

        ArrayAdapter<CharSequence> maritalAdapter = ArrayAdapter.createFromResource(
                this, R.array.Marital_status, R.layout.spinner_dropdown_item);
        spinnerMaritalStatus.setAdapter(maritalAdapter);
        spinnerMaritalStatus.setInputType(0); // disable keyboard
        spinnerMaritalStatus.setOnClickListener(v -> spinnerMaritalStatus.showDropDown());
        spinnerMaritalStatus.setDropDownBackgroundResource(R.drawable.edit_text);

        // Restore previous selections
        restoreSpinner(spinnerGender, prefs.getString("gender", ""));
        restoreSpinner(spinnerMaritalStatus, prefs.getString("maritalStatus", ""));

        // DatePicker
        editTextDate.setOnClickListener(v -> showDatePicker());

        // Back arrow
        arrowBack.setOnClickListener(v -> finish());

        String role = prefs.getString("role", "");

        if (role.equalsIgnoreCase("client")) {
            stepContainer.setVisibility(FrameLayout.GONE);
        } else {
            stepContainer.setVisibility(FrameLayout.VISIBLE);
            highlightStep(1);
        }

        // Next button → save data
        nextButton.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("firstName", editFirstName.getText().toString());
            editor.putString("lastName", editLastName.getText().toString());
            editor.putString("contact", editContact.getText().toString());
            editor.putString("barangay", editLocation.getText().toString());
            editor.putString("gender", spinnerGender.getText().toString());
            editor.putString("maritalStatus", spinnerMaritalStatus.getText().toString());
            editor.putString("birthDate", editTextDate.getText().toString());
            editor.apply();

            if (role.equalsIgnoreCase("client")) {
                startActivity(new Intent(Resume1.this, UploadPhotos.class));
            } else if (role.equalsIgnoreCase("laborer")) {
                startActivity(new Intent(Resume1.this, Resume2.class));
            } else {
                // Do nothing if role undefined
            }
        });
    }

    private void restoreEditText(EditText editText, SharedPreferences prefs, String key, String hint) {
        String value = prefs.getString(key, "");
        editText.setText(value.isEmpty() ? "" : value);
        if (value.isEmpty()) editText.setHint(hint);
    }

    private void restoreSpinner(AutoCompleteTextView spinner, String value) {
        if (!value.isEmpty()) {
            spinner.setText(value, false); // set text without filtering
        }
    }

    private void showDatePicker() {
        final Calendar today = Calendar.getInstance();
        int year = today.get(Calendar.YEAR);
        int month = today.get(Calendar.MONTH);
        int day = today.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(selectedYear, selectedMonth, selectedDay);

                    Calendar todayMinus18 = Calendar.getInstance();
                    todayMinus18.add(Calendar.YEAR, -18);

                    if (chosen.after(todayMinus18)) {
                        // Do nothing if under 18
                    } else {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        editTextDate.setText(sdf.format(chosen.getTime()));
                        selectedCalendar = chosen;
                    }
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    private void highlightStep(int step) {
        FrameLayout[] circles = {circle1, circle2, circle3};
        android.view.View[] rects = {rect1, rect2};
        for (int i = 0; i < circles.length; i++)
            circles[i].setBackgroundResource(i < step ? R.drawable.circle_yellow : R.drawable.circle_grey);
        for (int i = 0; i < rects.length; i++)
            rects[i].setBackgroundResource(i < step - 1 ? R.drawable.rect_yellow : R.drawable.rect2);
    }
}
