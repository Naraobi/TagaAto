package com.example.tagaato;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class Filter extends AppCompatActivity {

    private EditText skillEdit, barangayEdit;
    private SeekBar priceSeek;
    private TextView priceValue;
    private CheckBox checkMale, checkFemale;

    private Button ratingAll, rating5, rating4, rating3, rating2, rating1;
    private Button resetButton, applyButton;

    private int selectedRating = -1;  // -1 = All ratings
    private String selectedGender = ""; // Male / Female / empty
    private int selectedPrice = -1;     // -1 = no price filter

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        initializeViews();
        handlePriceSeekbar();
        handleGenderSelection();
        handleRatingSelection();
        handleButtons();
    }

    private void initializeViews() {
        skillEdit = findViewById(R.id.filterSkillEdit);
        barangayEdit = findViewById(R.id.filterBarangayEdit);

        priceSeek = findViewById(R.id.filterPriceSeekBar);
        priceValue = findViewById(R.id.filterPriceValue);

        checkMale = findViewById(R.id.checkMale);
        checkFemale = findViewById(R.id.checkFemale);

        ratingAll = findViewById(R.id.ratingAll);
        rating5  = findViewById(R.id.rating5);
        rating4  = findViewById(R.id.rating4);
        rating3  = findViewById(R.id.rating3);
        rating2  = findViewById(R.id.rating2);
        rating1  = findViewById(R.id.rating1);

        resetButton = findViewById(R.id.resetFilterButton);
        applyButton = findViewById(R.id.applyFilterButton);
    }

    private void handlePriceSeekbar() {
        priceSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                // 0 = no max price
                selectedPrice = progress == 0 ? -1 : progress;

                // Update text below the SeekBar
                if (selectedPrice == -1) {
                    priceValue.setText("No max");
                } else {
                    priceValue.setText("₱ " + selectedPrice);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void handleGenderSelection() {
        checkMale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedGender = "Male";
                checkFemale.setChecked(false);
            } else if (!checkFemale.isChecked()) {
                selectedGender = "";
            }
        });

        checkFemale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedGender = "Female";
                checkMale.setChecked(false);
            } else if (!checkMale.isChecked()) {
                selectedGender = "";
            }
        });
    }

    private void handleRatingSelection() {
        ratingAll.setOnClickListener(v -> setRating(-1));
        rating5.setOnClickListener(v -> setRating(5));
        rating4.setOnClickListener(v -> setRating(4));
        rating3.setOnClickListener(v -> setRating(3));
        rating2.setOnClickListener(v -> setRating(2));
        rating1.setOnClickListener(v -> setRating(1));
    }

    private void setRating(int rating) {
        selectedRating = rating;
        resetRatingButtons();

        // Highlight selected button
        int selectedColor = Color.parseColor("#6200EE"); // purple or your color
        switch (rating) {
            case -1: ratingAll.setBackgroundColor(selectedColor); break;
            case 5: rating5.setBackgroundColor(selectedColor); break;
            case 4: rating4.setBackgroundColor(selectedColor); break;
            case 3: rating3.setBackgroundColor(selectedColor); break;
            case 2: rating2.setBackgroundColor(selectedColor); break;
            case 1: rating1.setBackgroundColor(selectedColor); break;
        }
    }

    private void resetRatingButtons() {
        int defaultColor = Color.parseColor("#D3D3D3"); // gray or your default
        ratingAll.setBackgroundColor(defaultColor);
        rating5.setBackgroundColor(defaultColor);
        rating4.setBackgroundColor(defaultColor);
        rating3.setBackgroundColor(defaultColor);
        rating2.setBackgroundColor(defaultColor);
        rating1.setBackgroundColor(defaultColor);
    }

    private void handleButtons() {
        resetButton.setOnClickListener(v -> {
            skillEdit.setText("");
            barangayEdit.setText("");

            priceSeek.setProgress(0);
            priceValue.setText("No max");
            selectedPrice = -1;

            checkMale.setChecked(false);
            checkFemale.setChecked(false);
            selectedGender = "";

            setRating(-1);
        });

        applyButton.setOnClickListener(v -> {
            Intent intent = new Intent(Filter.this, SearchBar.class);

            intent.putExtra("skill", skillEdit.getText().toString().trim());
            intent.putExtra("barangay", barangayEdit.getText().toString().trim());
            intent.putExtra("price", selectedPrice);
            intent.putExtra("gender", selectedGender);
            intent.putExtra("rating", selectedRating);

            startActivity(intent);
            finish();
        });
    }
}
