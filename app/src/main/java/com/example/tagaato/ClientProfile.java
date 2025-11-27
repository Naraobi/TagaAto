package com.example.tagaato;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ClientProfile extends Fragment {

    private ImageView profilePicture, backButton, coinButton;
    private TextView name, contactInput, dobInput, addressInput, genderInput, maritalStatusInput, roleInput;
    private MaterialButton logoutButton;
    private SharedPreferences prefs;

    private String clientId;
    private String role;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_clientprofile, container, false);

        // Initialize UI components
        profilePicture = view.findViewById(R.id.profile_picture);
        name = view.findViewById(R.id.name);
        contactInput = view.findViewById(R.id.contact_input);
        dobInput = view.findViewById(R.id.dob_input);
        addressInput = view.findViewById(R.id.address_input);
        genderInput = view.findViewById(R.id.gender_input);
        maritalStatusInput = view.findViewById(R.id.marital_status_input);
        roleInput = view.findViewById(R.id.role_input);
        backButton = view.findViewById(R.id.imageViews);
        coinButton = view.findViewById(R.id.images_coins);

        // Show coin button for client
        if (coinButton != null) coinButton.setVisibility(View.VISIBLE);

        // Click listener to open CoinProfile activity
        View.OnClickListener openCoins = v -> {
            Intent intent = new Intent(requireContext(), CoinProfile.class);
            intent.putExtra("client_id", clientId);
            startActivity(intent);
        };

        if (coinButton != null) coinButton.setOnClickListener(openCoins);

        // Back button
        if (backButton != null) {
            backButton.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }

        // Logout
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> {
                SharedPreferences.Editor editor = requireActivity()
                        .getSharedPreferences("UserData", Context.MODE_PRIVATE)
                        .edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(getActivity(), LOGIN.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                requireActivity().finish();
            });
        }

        // Read user_id and role from arguments passed by ProfilePage
        if (getArguments() != null) {
            clientId = getArguments().getString("user_id", "");
            role = getArguments().getString("role", "client").toLowerCase();
            Log.d("ClientProfileDebug", "Arguments found - clientId: " + clientId + ", role: " + role);
        }

        // Fallback to SharedPreferences if arguments are missing
        if (clientId == null || clientId.isEmpty()) {
            prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
            clientId = prefs.getString("client_id", "");
            role = prefs.getString("role", "client").toLowerCase();
            Log.d("ClientProfileDebug", "Fallback - clientId from prefs: " + clientId + ", role: " + role);
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadClientData();
    }

    private void loadClientData() {
        Log.d("ClientProfileDebug", "loadClientData() called");
        Log.d("ClientProfileDebug", "clientId being used: " + clientId);
        Log.d("ClientProfileDebug", "role being used: " + role);

        if (clientId.isEmpty()) {
            Log.e("ClientProfileDebug", "Client ID is empty, cannot fetch profile");
            return;
        }

        String url = "https://tagaato.swuitapp.com/TagaAto/fetch_profile.php";
        Log.d("ClientProfileDebug", "Making POST request to: " + url);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("ClientProfileDebug", "Server Response: " + response);
                    try {
                        JSONObject json = new JSONObject(response);

                        if (json.getBoolean("success")) {
                            JSONObject user = json.getJSONObject("user");
                            Log.d("ClientProfileDebug", "Parsed user JSON: " + user.toString());

                            String fullName = user.optString("full_name", "N/A");
                            String contact = user.optString("contact_info", "N/A");
                            String location = user.optString("location", "N/A");
                            String dob = user.optString("birth_date", "Not provided");
                            String genderStr = user.optString("gender", "Not provided");
                            String marital = user.optString("marital_status", "Not provided");
                            String photoUrl = user.optString("photo", "");

                            name.setText(fullName);
                            contactInput.setText(contact);
                            addressInput.setText(location);
                            dobInput.setText(dob);
                            genderInput.setText(genderStr);
                            maritalStatusInput.setText(marital);
                            roleInput.setText("Client");

                            if (!photoUrl.isEmpty()) {
                                if (!photoUrl.startsWith("http")) {
                                    photoUrl = "https://tagaato.swuitapp.com/TagaAto/" + photoUrl;
                                    Log.d("ClientProfileDebug", "Adjusted Photo URL: " + photoUrl);
                                }
                                Glide.with(requireContext())
                                        .load(photoUrl)
                                        .placeholder(R.drawable.circle_grey)
                                        .error(R.drawable.circle_yellow)
                                        .into(profilePicture);
                            }

                        } else {
                            String msg = json.optString("message", "Profile not found");
                            Log.e("ClientProfileDebug", "Profile fetch failed: " + msg);
                        }

                    } catch (Exception e) {
                        Log.e("ClientProfileDebug", "Error parsing response", e);
                    }
                },
                error -> Log.e("ClientProfileDebug", "Network error: " + error.toString())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", clientId);
                params.put("role", "client");
                Log.d("ClientProfileDebug", "POST Params: " + params.toString());
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }

}
