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
import android.widget.Toast;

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

public class profiletab extends Fragment {

    private ImageView profilePicture, backbutton, coinbutton;
    private TextView name, contactInput, dobInput, addressInput, genderInput, maritalStatusInput, roleInput;
    private MaterialButton logoutButton;

    private String role;
    private String userId;
    private String clientId;
    private String laborerId;
    private SharedPreferences prefs;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        SharedPreferences prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
        role = prefs.getString("role", "").toLowerCase();

        // ✅ If the user is a client → open the ProfilePage fragment instead
        if (role.equals("client")) {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.contentFrame, new ProfilePage()) // your ProfilePage fragment
                    .addToBackStack(null)
                    .commit();
            return null; // stop inflating this fragment
        }

        // ✅ Otherwise (laborer or unknown), load the normal laborer profile layout
        View view = inflater.inflate(R.layout.fragment_profiletab, container, false);

        // Initialize UI components
        profilePicture = view.findViewById(R.id.profile_picture);
        name = view.findViewById(R.id.name);
        contactInput = view.findViewById(R.id.contact_input);
        dobInput = view.findViewById(R.id.dob_input);
        addressInput = view.findViewById(R.id.address_input);
        genderInput = view.findViewById(R.id.gender_input);
        maritalStatusInput = view.findViewById(R.id.marital_status_input);
        roleInput = view.findViewById(R.id.role_input);
        logoutButton = view.findViewById(R.id.button3);
        backbutton = view.findViewById(R.id.imageViews);
        coinbutton = view.findViewById(R.id.images_coins);

        // Hide coin button for laborers
        if (coinbutton != null) coinbutton.setVisibility(View.GONE);

        // Back button logic
        if (backbutton != null) {
            backbutton.setOnClickListener(v -> {
                if (getActivity() != null) {
                    getActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }

        // Logout logic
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

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
    }

    private void loadUserData() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);

        role = prefs.getString("role", "").toLowerCase();
        userId = prefs.getString("user_id", "");
        clientId = prefs.getString("client_id", "");
        laborerId = prefs.getString("laborer_id", "");

        if (role.isEmpty()) {
            Toast.makeText(getContext(), "User role not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String activeId = role.equals("laborer") && !laborerId.isEmpty() ? laborerId :
                role.equals("client") && !clientId.isEmpty() ? clientId : userId;

        if (activeId.isEmpty()) {
            Toast.makeText(getContext(), "User ID missing", Toast.LENGTH_SHORT).show();
            return;
        }

        loadProfileData(activeId);
    }

    private void loadProfileData(String activeId) {
        String url = "https://tagaato.swuitapp.com/TagaAto/fetch_profile.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        if (json.getBoolean("success")) {
                            JSONObject user = json.getJSONObject("user");

                            name.setText(user.optString("full_name", "N/A"));
                            contactInput.setText(user.optString("contact_info", "N/A"));
                            addressInput.setText(user.optString("location", "N/A"));
                            dobInput.setText(user.optString("birth_date", "Not provided"));
                            genderInput.setText(user.optString("gender", "Not provided"));
                            maritalStatusInput.setText(user.optString("marital_status", "Not provided"));
                            roleInput.setText(role);

                            String photoUrl = user.optString("photo", "");
                            if (!photoUrl.isEmpty()) {
                                Glide.with(requireContext())
                                        .load(photoUrl)
                                        .placeholder(R.drawable.circle_grey)
                                        .error(R.drawable.circle_yellow)
                                        .into(profilePicture);
                            }

                            prefs = requireActivity().getSharedPreferences("UserData", Context.MODE_PRIVATE);
                            role = prefs.getString("role", "").toLowerCase();
                            SharedPreferences.Editor editor = prefs.edit();
                            if (role.equals("laborer") && user.has("laborer_id")) {
                                editor.putString("laborer_id", user.getString("laborer_id"));
                            } else if (role.equals("client") && user.has("client_id")) {
                                editor.putString("client_id", user.getString("client_id"));
                            }
                            editor.apply();

                        } else {
                            Toast.makeText(getContext(), json.optString("message", "Profile not found"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Error loading profile", Toast.LENGTH_SHORT).show();
                        Log.e("ProfileError", e.toString());
                    }
                },
                error -> Toast.makeText(getContext(), "Network error: " + error.toString(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", activeId);
                params.put("role", role);
                return params;
            }
        };

        Volley.newRequestQueue(requireContext()).add(request);
    }
}
