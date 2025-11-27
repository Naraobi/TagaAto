package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log; // ✅ Using logs instead of Toasts
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ProfilePage extends Fragment {

    private CardView cardView1, cardView2;
    private TextView nameTextView;
    private ImageView profileImageView;
    private ViewGroup dropdownContainer;
    private boolean isDropdownVisible = false;

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profilepage, container, false);

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "").toLowerCase();
        Log.d("ProfileDebug", "onCreateView - Role: " + role);

        if (!role.equals("client")) {
            Log.e("ProfileDebug", "Access blocked - role is not client");
            requireActivity().getSupportFragmentManager().popBackStack();
            return view;
        }

        // Initialize views
        cardView1 = view.findViewById(R.id.cardView1);
        cardView2 = view.findViewById(R.id.cardView2);
        nameTextView = view.findViewById(R.id.client_name);
        profileImageView = view.findViewById(R.id.profile_picture);
        dropdownContainer = view.findViewById(R.id.dropdown_container);

        // Restore cached name & image
        String cachedName = prefs.getString("cached_name", "");
        String cachedPhoto = prefs.getString("cached_photo", "");
        Log.d("ProfileDebug", "Cached Name: " + cachedName + ", Cached Photo: " + cachedPhoto);

        if (!cachedName.isEmpty()) nameTextView.setText(cachedName);
        if (!cachedPhoto.isEmpty()) {
            Glide.with(requireContext())
                    .load(cachedPhoto)
                    .placeholder(R.drawable.circle_grey)
                    .into(profileImageView);
        }

        // CardView1 click
        cardView1.setOnClickListener(v -> {
            String userId = prefs.getString("user_id", "");
            Log.d("ProfileDebug", "CardView1 clicked - userId: " + userId);

            Fragment clientProfile = new ClientProfile();
            Bundle args = new Bundle();
            args.putString("user_id", userId);
            args.putString("role", role);
            clientProfile.setArguments(args);

            FragmentTransaction transaction = requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction();
            transaction.replace(R.id.contentFrame, clientProfile);
            transaction.addToBackStack(null);
            transaction.commit();
        });

        // Dropdown logic
        cardView2.setOnClickListener(v -> toggleDropdown(inflater));

        return view;
    }

    private void toggleDropdown(LayoutInflater inflater) {
        if (isDropdownVisible) {
            TransitionManager.beginDelayedTransition(dropdownContainer, new AutoTransition());
            dropdownContainer.removeAllViews();
            isDropdownVisible = false;
        } else {
            View dropdownView = inflater.inflate(R.layout.profilepage_dropdown, dropdownContainer, false);
            TransitionManager.beginDelayedTransition(dropdownContainer, new AutoTransition());
            dropdownContainer.addView(dropdownView);
            isDropdownVisible = true;

            CardView editProfile = dropdownView.findViewById(R.id.editreport);
            CardView logout = dropdownView.findViewById(R.id.editlogout);

            editProfile.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), Report.class);
                startActivity(intent);
            });

            logout.setOnClickListener(v -> {
                Log.d("ProfileDebug", "Logging out...");

                SharedPreferences prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(requireContext(), LOGIN.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                requireActivity().finish();
            });
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        String userId = prefs.getString("user_id", "");
        String role = prefs.getString("role", "").toLowerCase();

        Log.d("ProfileDebug", "onViewCreated - userId: " + userId + ", role: " + role);

        if (!role.equals("client")) {
            Log.e("ProfileDebug", "User is not a client - exiting fragment");
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        if (!userId.isEmpty()) {
            Log.d("ProfileDebug", "Fetching profile for userId: " + userId);
            loadProfilePreview(userId);
        } else {
            Log.e("ProfileDebug", "user_id is empty in SharedPreferences!");
        }
    }

    private void loadProfilePreview(String userId) {
        String url = "https://tagaato.swuitapp.com/TagaAto/fetch_profile.php";
        Log.d("ProfileDebug", "loadProfilePreview() called with userId: " + userId);
        Log.d("ProfileDebug", "Fetching from URL: " + url);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("ProfileDebug", "Server Response: " + response);

                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            JSONObject user = json.getJSONObject("user");

                            String name = user.optString("full_name", "N/A");
                            String photoUrl = user.optString("photo", "");

                            Log.d("ProfileDebug", "Parsed Name: " + name);
                            Log.d("ProfileDebug", "Parsed Photo URL: " + photoUrl);

                            nameTextView.setText(name);

                            if (!photoUrl.isEmpty()) {
                                if (!photoUrl.startsWith("http")) {
                                    photoUrl = "https://tagaato.swuitapp.com/TagaAto/" + photoUrl;
                                    Log.d("ProfileDebug", "Adjusted Photo URL: " + photoUrl);
                                }

                                Glide.with(requireContext())
                                        .load(photoUrl)
                                        .placeholder(R.drawable.circle_grey)
                                        .into(profileImageView);
                            } else {
                                Log.w("ProfileDebug", "Photo URL is empty, using placeholder.");
                            }

                            SharedPreferences prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("cached_name", name);
                            editor.putString("cached_photo", photoUrl);
                            editor.putString("client_id", user.optString("client_id", ""));
                            editor.apply();

                        } else {
                            Log.e("ProfileDebug", "Profile fetch failed: success=false");
                        }

                    } catch (Exception e) {
                        Log.e("ProfileDebug", "JSON Parse Error: " + e.getMessage());
                        e.printStackTrace();
                    }
                },
                error -> Log.e("ProfileDebug", "Network Error: " + error.getMessage())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", userId);
                params.put("role", "client");
                Log.d("ProfileDebug", "POST Params: " + params);
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }
}
