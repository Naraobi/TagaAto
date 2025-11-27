package com.example.tagaato;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.text.method.TransformationMethod;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreateAccount extends AppCompatActivity {

    TextView LoginIn, Terms;
    Button btnSignUp;
    CheckBox checkBoxTerms;
    ImageView arrowBack;

    // Input fields
    EditText editTextFirstName, editTextMiddleName, editTextLastName,
            editTextPhone, editTextPassword, editTextConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_createaccount);

        // Initialize views
        arrowBack = findViewById(R.id.imageViews);
        LoginIn = findViewById(R.id.tvLogin);
        btnSignUp = findViewById(R.id.button3);
        Terms = findViewById(R.id.textViewTerms);
        checkBoxTerms = findViewById(R.id.checkBoxTerms);

        // Initialize EditTexts
        editTextFirstName = findViewById(R.id.editTextName);
        editTextMiddleName = findViewById(R.id.editTextEmail1); // optional
        editTextLastName = findViewById(R.id.editTextEmail);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextPassword1);

        // Restrict phone input to max 10 digits
        editTextPhone.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});

        // Back arrow
        arrowBack.setOnClickListener(v -> finish());

        // ✅ Show/Hide password toggle for both password fields
        setupPasswordToggle(editTextPassword);
        setupPasswordToggle(editTextConfirmPassword);

        // Sign Up button
        btnSignUp.setOnClickListener(v -> attemptSignUp());

        // Terms & Conditions
        Terms.setOnClickListener(v -> {
            Intent intent = new Intent(CreateAccount.this, TermsConditions.class);
            startActivityForResult(intent, 100);
        });

        // Login link
        LoginIn.setOnClickListener(v -> {
            Intent intent = new Intent(CreateAccount.this, LOGIN.class);
            startActivity(intent);
        });
    }

    @SuppressLint({"ClickableViewAccessibility", "UseCompatLoadingForDrawables"})
    private void setupPasswordToggle(EditText editText) {
        // Assuming drawableEnd is the closed eye icon initially
        editText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_END = 2; // right drawable
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (editText.getRight() - editText.getCompoundDrawables()[DRAWABLE_END].getBounds().width())) {
                    TransformationMethod current = editText.getTransformationMethod();
                    if (current instanceof PasswordTransformationMethod) {
                        // Show password
                        editText.setTransformationMethod(null);
                        editText.setCompoundDrawablesWithIntrinsicBounds(
                                null, null, getDrawable(R.drawable.eye_open), null);
                    } else {
                        // Hide password
                        editText.setTransformationMethod(new PasswordTransformationMethod());
                        editText.setCompoundDrawablesWithIntrinsicBounds(
                                null, null, getDrawable(R.drawable.eye_closed), null);
                    }
                    editText.setSelection(editText.getText().length());
                    return true;
                }
            }
            return false;
        });
    }

    private void attemptSignUp() {
        String firstName = editTextFirstName.getText().toString().trim();
        String middleName = editTextMiddleName.getText().toString().trim(); // optional
        String lastName = editTextLastName.getText().toString().trim();
        String phone = editTextPhone.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        String confirmPassword = editTextConfirmPassword.getText().toString();

        // Validate required fields
        if (TextUtils.isEmpty(firstName) || TextUtils.isEmpty(lastName) ||
                TextUtils.isEmpty(phone) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "Please fill in the required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Phone validation
        if (!phone.matches("\\d{10}")) {
            Toast.makeText(this, "Phone number must be exactly 10 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        // Password validation (at least 12 chars, 1 special character)
        String passwordPattern = "^(?=.*[!@#$%^&*(),.?\":{}|<>]).{12,}$";
        if (!password.matches(passwordPattern)) {
            Toast.makeText(this, "Password must be at least 12 characters and contain 1 special character", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!checkBoxTerms.isChecked()) {
            Toast.makeText(this, "Please accept Terms & Conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save user info in SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserData", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("firstName", firstName);
        editor.putString("middleName", middleName);
        editor.putString("lastName", lastName);
        editor.putString("contact", phone);
        editor.putString("password", password);
        editor.apply();

        // Go to Verify Phone
        startActivity(new Intent(CreateAccount.this, Location.class));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            if (resultCode == RESULT_OK && data != null && data.getBooleanExtra("accepted", false)) {
                checkBoxTerms.setChecked(true);
            } else {
                checkBoxTerms.setChecked(false);
            }
        }
    }
}
