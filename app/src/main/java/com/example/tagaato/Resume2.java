package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class Resume2 extends AppCompatActivity {

    ImageView arrowBack;
    Button nextButton;

    CheckBox checkUndergrad;
    private FrameLayout circle1, circle2, circle3;
    private android.view.View rect1, rect2;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resume2);

        // Dropdown fields
        AutoCompleteTextView educationDropdown = findViewById(R.id.EditText0);
        AutoCompleteTextView yearDropdown = findViewById(R.id.EditTexts1);
        EditText universityField = findViewById(R.id.EditTexts0);
        EditText degreeField = findViewById(R.id.EditTexts2);
        checkUndergrad = findViewById(R.id.checkUndergrad);
        circle1 = findViewById(R.id.circle1);
        circle2 = findViewById(R.id.circle2);
        circle3 = findViewById(R.id.circle3);
        rect1 = findViewById(R.id.rect1);
        rect2 = findViewById(R.id.rect2);

        // Highlight step 2
        highlightStep(2);

        // Education list
        String[] educationLevels = {"No Formal Education", "Elementary", "High School", "College"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                educationLevels
        );
        educationDropdown.setDropDownBackgroundResource(R.drawable.edit_text);
        educationDropdown.setAdapter(adapter);
        educationDropdown.setOnClickListener(v -> educationDropdown.showDropDown());

        // Year list
        List<String> yearsList = new ArrayList<>();
        for (int i = 2025; i >= 1990; i--) {
            yearsList.add(String.valueOf(i));
        }
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                yearsList
        );
        yearDropdown.setDropDownBackgroundResource(R.drawable.edit_text);
        yearDropdown.setAdapter(yearAdapter);
        yearDropdown.setOnClickListener(v -> yearDropdown.showDropDown());

        // Back + Next
        arrowBack = findViewById(R.id.imageViews);
        nextButton = findViewById(R.id.buttons2);

        arrowBack.setOnClickListener(v -> finish());

        nextButton.setOnClickListener(v -> {
            String education = educationDropdown.getText().toString().trim();
            String university = universityField.getText().toString().trim();
            String year = yearDropdown.getText().toString().trim();
            String degree = degreeField.getText().toString().trim();

            if (education.isEmpty() || university.isEmpty() || year.isEmpty() || degree.isEmpty()) {
                return; // silently do nothing if fields are empty
            }

            SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            editor.putString("highest_education", education);
            editor.putString("university", university);
            editor.putString("graduation_year", year);
            editor.putString("degree", degree);

            editor.apply();

            Intent nextIntent = new Intent(Resume2.this, MySkills.class);
            startActivity(nextIntent);
        });

        checkUndergrad.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                degreeField.setText("Undergraduate");
                degreeField.setEnabled(false); // disable typing
            } else {
                degreeField.setText("");
                degreeField.setEnabled(true); // allow typing again
            }
        });
    }

    private void highlightStep(int step) {
        FrameLayout[] circles = {circle1, circle2, circle3};
        android.view.View[] rects = {rect1, rect2};

        for (int i = 0; i < circles.length; i++) {
            circles[i].setBackgroundResource(i < step ? R.drawable.circle_yellow : R.drawable.circle_grey);
        }

        for (int i = 0; i < rects.length; i++) {
            rects[i].setBackgroundResource(i < step - 1 ? R.drawable.rect_yellow : R.drawable.rect2);
        }
    }
}
