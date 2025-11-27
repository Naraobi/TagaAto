package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

public class Location extends AppCompatActivity {

    private MaterialAutoCompleteTextView dropdownBarangay;
    private TextInputLayout dropdownBarangaysLayout; // parent layout
    private MaterialButton btnNext, btnNorth, btnAnother;
    private ImageView arrowBack;
    private TextView labelBarangay;

    private final String PREFS_NAME = "UserData";
    private final String KEY_BARANGAY = "barangay";

    private final String[] northBarangays = {
            "Adlaon", "Agsungot", "Apas", "Bacayan", "Banilad", "Binaliw", "Budla-an", "Busay",
            "Cambinocot", "Camputhaw", "Capitol Site", "Carreta", "Central", "Cogon Ramos", "Day-as",
            "Ermita", "Guba", "Hippodromo", "Kalubihan", "Kamagayan", "Kasambagan", "Lahug",
            "Lorega San Miguel", "Lusaran", "Luz", "Mabini", "Mabolo", "Malubog", "Pahina Central",
            "Parian", "Paril", "Pit-os", "Pulangbato", "Sambag I", "Sambag II", "San Antonio",
            "San Jose", "San Roque", "Santa Cruz", "Sirao", "T. Padilla", "Talamban", "Taptap",
            "Tejero", "Tinago", "Zapatera"
    };

    private final String[] anotherBarangays = {
            "Babag", "Basak Pardo", "Basak San Nicolas", "Bonbon", "Buhisan", "Bulacao Pardo",
            "Buot-Taup", "Calamba", "Cogon Pardo", "Duljo-Fatima", "Guadalupe", "Inayawan",
            "Kalunasan", "Kinasang-an Pardo", "Labangon", "Mambaling", "Pahina San Nicolas",
            "Pamutan", "Pardo", "Pasil", "Pung-ol Sibugay", "Punta Princesa", "Quiot Pardo",
            "San Nicolas Central", "Sawang Calero", "Sinsin", "Suba", "Sudlon I", "Sudlon II",
            "Tagbao", "Tisa", "To-ong Pardo"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        // Views
        arrowBack = findViewById(R.id.imageViews);
        dropdownBarangay = findViewById(R.id.dropdownBarangay);
        dropdownBarangaysLayout = findViewById(R.id.dropdownBarangays);
        btnNext = findViewById(R.id.myButton3);
        btnNorth = findViewById(R.id.myButton);
        btnAnother = findViewById(R.id.myButton1);
        labelBarangay = findViewById(R.id.textView5);

        // Hide dropdown initially
        labelBarangay.setVisibility(View.GONE);
        dropdownBarangaysLayout.setVisibility(View.GONE);

        // Back arrow returns to previous page
        arrowBack.setOnClickListener(v -> finish());

        // Disable typing inside dropdown
        dropdownBarangay.setInputType(InputType.TYPE_NULL);

        // Require district selection before showing dropdown
        dropdownBarangay.setOnClickListener(v -> {
            if (!btnNorth.isSelected() && !btnAnother.isSelected()) {
                return; // Do nothing if no district selected
            }
            dropdownBarangay.showDropDown();
        });

        // NORTH district button
        btnNorth.setOnClickListener(v -> selectDistrict(true));

        // ANOTHER district button
        btnAnother.setOnClickListener(v -> selectDistrict(false));

        // When user selects a barangay
        dropdownBarangay.setOnItemClickListener((AdapterView<?> parent, View view, int position, long id) -> {
            String selected = parent.getItemAtPosition(position).toString();
            // Do nothing; toast removed
        });

        // NEXT button
        btnNext.setOnClickListener(v -> validateAndContinue());
    }

    private void selectDistrict(boolean isNorth) {
        btnNorth.setSelected(isNorth);
        btnAnother.setSelected(!isNorth);

        // Show label and dropdown layout
        labelBarangay.setVisibility(View.VISIBLE);
        dropdownBarangaysLayout.setVisibility(View.VISIBLE);

        loadBarangays(isNorth ? northBarangays : anotherBarangays);
    }

    private void validateAndContinue() {
        if (!btnNorth.isSelected() && !btnAnother.isSelected()) {
            return; // Do nothing if no district selected
        }

        String selectedBarangay = dropdownBarangay.getText().toString().trim();
        if (selectedBarangay.isEmpty()) {
            return; // Do nothing if no barangay selected
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_BARANGAY, selectedBarangay).apply();

        startActivity(new Intent(this, Rolepickup.class));
    }

    private void loadBarangays(String[] barangays) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                barangays
        );
        dropdownBarangay.setAdapter(adapter);
        dropdownBarangay.setText(""); // Clear previous selection
    }
}
