package com.example.tagaato;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;

public class Main extends AppCompatActivity {

    private ImageButton navHome, navHistory, navPayment, navReview;
    private ImageView searchIcon;
    private String currentRole = "client";
    private String userId, clientId, laborerId;
    private Fragment currentFragment;
    private View coverSection;

    private static final String TAG_HOME_TAB = "HOME_TAB";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        loadUserRole();
        handleIntent(getIntent());
        updateIdsFromIntent(getIntent());
        refreshStoredIds();

        Toast.makeText(this, "Logged in as: " + currentRole, Toast.LENGTH_SHORT).show();

        // Bottom navigation
        navHome.setOnClickListener(v -> switchFragment(new hometab(), navHome, TAG_HOME_TAB));
        navHistory.setOnClickListener(v -> switchFragment(new Activitytab(), navHistory, null));
        navPayment.setOnClickListener(v -> switchFragment(new profiletab(), navPayment, null));
        navReview.setOnClickListener(v -> switchFragment(new Reviewtab(), navReview, null));

        // Show home tab by default
        if (currentFragment == null) {
            switchFragment(new hometab(), navHome, TAG_HOME_TAB);
        }

        // Click search icon → open Searchbar page
        searchIcon.setOnClickListener(v -> {
            Intent intent = new Intent(Main.this, SearchBar.class); // Your Searchbar activity
            startActivity(intent);
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        updateIdsFromIntent(intent);
        refreshStoredIds();
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null) {
            String selectTab = intent.getStringExtra("select_tab");
            if ("activity".equals(selectTab)) {
                switchFragment(new Activitytab(), navHistory, null);
            }
        }
    }

    private void updateIdsFromIntent(Intent intent) {
        if (intent != null) {
            SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            String newUserId = intent.getStringExtra("user_id");
            String newLaborerId = intent.getStringExtra("laborer_id");
            String newClientId = intent.getStringExtra("client_id");

            if (newUserId != null) editor.putString("user_id", newUserId);
            if (newLaborerId != null) editor.putString("laborer_id", newLaborerId);
            if (newClientId != null) editor.putString("client_id", newClientId);

            editor.apply();
        }
    }

    private void refreshStoredIds() {
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);

        currentRole = prefs.getString("role", "client");
        userId = prefs.getString("user_id", null);
        clientId = prefs.getString("client_id", null);
        laborerId = prefs.getString("laborer_id", null);

        if (currentRole.equals("laborer") && laborerId == null) {
            Toast.makeText(this, "Warning: No laborer_id found!", Toast.LENGTH_SHORT).show();
        } else if (currentRole.equals("client") && clientId == null) {
            Toast.makeText(this, "Warning: No client_id found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void initViews() {
        navHome = findViewById(R.id.nav_home);
        navHistory = findViewById(R.id.nav_history);
        navPayment = findViewById(R.id.nav_payment);
        navReview = findViewById(R.id.nav_review);
        searchIcon = findViewById(R.id.searchicon);
        coverSection = findViewById(R.id.coverSection);
    }

    private void loadUserRole() {
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        currentRole = prefs.getString("role", "client");
    }

    private void switchFragment(Fragment fragment, ImageButton selectedNav, String tag) {
        if (fragment == null) return;

        // Pass user data to fragment
        Bundle args = new Bundle();
        args.putString("role", currentRole);
        args.putString("user_id", userId);
        args.putString("client_id", clientId);
        args.putString("laborer_id", laborerId);
        fragment.setArguments(args);

        resetNavIcons();
        if (selectedNav != null)
            selectedNav.setColorFilter(ContextCompat.getColor(this, android.R.color.white));

        currentFragment = fragment;

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.contentFrame, fragment, tag);
        transaction.addToBackStack(tag);
        transaction.commitAllowingStateLoss();

        // Handle header visibility
        if ("laborer".equalsIgnoreCase(currentRole)) {
            coverSection.setVisibility(fragment instanceof profiletab ? View.GONE : View.VISIBLE);
        } else {
            coverSection.setVisibility(fragment instanceof profiletab ? View.GONE : View.VISIBLE);
        }

        // Show search icon only in hometab
        if (fragment instanceof hometab) {
            searchIcon.setVisibility(View.VISIBLE);
        } else {
            searchIcon.setVisibility(View.GONE);
        }
    }


    private void resetNavIcons() {
        navHome.setColorFilter(ContextCompat.getColor(this, android.R.color.black));
        navHistory.setColorFilter(ContextCompat.getColor(this, android.R.color.black));
        navPayment.setColorFilter(ContextCompat.getColor(this, android.R.color.black));
        navReview.setColorFilter(ContextCompat.getColor(this, android.R.color.black));
    }
}
