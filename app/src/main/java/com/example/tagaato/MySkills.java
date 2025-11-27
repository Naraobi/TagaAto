package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class MySkills extends AppCompatActivity {

    ImageView arrowBack;
    LinearLayout skillsContainer;
    Button nextButton;

    // Progress indicator
    LinearLayout stepContainer;
    FrameLayout circle1, circle2, circle3;
    View rect1, rect2;

    // Store typed skills
    List<String> typedSkills = new ArrayList<>();

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_myskills);

        arrowBack = findViewById(R.id.imageViews);
        nextButton = findViewById(R.id.button);
        skillsContainer = findViewById(R.id.skillsContainer);

        // Progress layout views
        stepContainer = findViewById(R.id.progressLayout);
        circle1 = findViewById(R.id.circle1);
        circle2 = findViewById(R.id.circle2);
        circle3 = findViewById(R.id.circle3);
        rect1 = findViewById(R.id.rect1);
        rect2 = findViewById(R.id.rect2);

        // Load role
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        String role = prefs.getString("role", "");

        // Client does NOT see the steps
        if (role.equalsIgnoreCase("client")) {
            stepContainer.setVisibility(View.GONE);
        } else {
            stepContainer.setVisibility(View.VISIBLE);
            highlightStep(3); // ← THIS IS YOUR REQUEST
        }

        // Add the first skill input
        addNewSkillInput();

        // Back arrow
        arrowBack.setOnClickListener(v -> finish());

        // Next button → save skills
        nextButton.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putStringSet("skills", new HashSet<>(typedSkills));
            editor.apply();

            startActivity(new Intent(MySkills.this, UploadPhotos.class));
        });
    }

    // Highlight step indicator
    private void highlightStep(int step) {
        FrameLayout[] circles = {circle1, circle2, circle3};
        View[] rects = {rect1, rect2};

        for (int i = 0; i < circles.length; i++)
            circles[i].setBackgroundResource(i < step ? R.drawable.circle_yellow : R.drawable.circle_grey);

        for (int i = 0; i < rects.length; i++)
            rects[i].setBackgroundResource(i < step - 1 ? R.drawable.rect_yellow : R.drawable.rect2);
    }

    @SuppressLint({"ClickableViewAccessibility", "UseCompatLoadingForDrawables"})
    private void addNewSkillInput() {

        // EditText for skill input
        EditText editText = new EditText(this);
        editText.setHint("Type a skill...");
        editText.setBackground(getDrawable(R.drawable.edit_text));
        editText.setPadding(30, 20, 30, 20);
        editText.setTextColor(getResources().getColor(android.R.color.black));
        editText.setHintTextColor(getResources().getColor(android.R.color.darker_gray));

        // Right-side check icon
        Drawable checkIcon = getDrawable(R.drawable.check2);
        if (checkIcon != null) {
            checkIcon.setBounds(0, 0, checkIcon.getIntrinsicWidth(), checkIcon.getIntrinsicHeight());
            editText.setCompoundDrawables(null, null, checkIcon, null);
        }

        // Detect check icon tap
        editText.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (editText.getCompoundDrawables()[2] != null) {
                    if (event.getRawX() >= (editText.getRight() - editText.getCompoundDrawables()[2].getBounds().width() - editText.getPaddingEnd())) {
                        String skill = editText.getText().toString().trim();
                        if (!skill.isEmpty()) {
                            addSkillChip(skill);
                            typedSkills.add(skill);
                            skillsContainer.removeView(editText);
                            addNewSkillInput();
                        }
                        return true;
                    }
                }
            }
            return false;
        });

        skillsContainer.addView(editText);
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void addSkillChip(String skill) {
        LinearLayout chip = new LinearLayout(this);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setPadding(20, 15, 20, 15);
        chip.setBackground(getDrawable(R.drawable.edit_text));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 10, 0, 0);
        chip.setLayoutParams(params);

        TextView text = new TextView(this);
        text.setText(skill);
        text.setTextSize(14f);
        text.setTextColor(getColor(android.R.color.black));

        TextView remove = new TextView(this);
        remove.setText("  X");
        remove.setTextSize(14f);
        remove.setTextColor(getColor(R.color.red));
        remove.setOnClickListener(v -> {
            skillsContainer.removeView(chip);
            typedSkills.remove(skill);
        });

        chip.addView(text);
        chip.addView(remove);

        skillsContainer.addView(chip);
    }
}
