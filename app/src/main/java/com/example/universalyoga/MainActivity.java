package com.example.universalyoga;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.FirebaseApp;

public class MainActivity extends AppCompatActivity {

    EditText etDay, etTime, etCapacity, etDuration, etPrice, etDescription, etLevel;
    Spinner spinnerType;
    Button btnSubmit, btnViewCourses;

    DatabaseHelper dbHelper;
    FirebaseHelper firebaseHelper;
    private FirebaseAnalytics mFirebaseAnalytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Initialize Firebase
        FirebaseApp.initializeApp(this);
        firebaseHelper = new FirebaseHelper();
        dbHelper = new DatabaseHelper(this);
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);

        //Log test event
        Bundle analyticsBundle = new Bundle();
        analyticsBundle.putString(FirebaseAnalytics.Param.METHOD, "app_start");
        mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.LOGIN, analyticsBundle);

        //Bind UI
        etDay = findViewById(R.id.etDay);
        etTime = findViewById(R.id.etTime);
        etCapacity = findViewById(R.id.etCapacity);
        etDuration = findViewById(R.id.etDuration);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        etLevel = findViewById(R.id.etLevel);
        spinnerType = findViewById(R.id.spinnerType);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnViewCourses = findViewById(R.id.btnViewCourses);

        //Spinner setup
        String[] classTypes = {"Flow Yoga", "Aerial Yoga", "Family Yoga","Hatha Yoga","Power Yoga","Yin Yoga","Yang Yoga"};         ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, classTypes
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(spinnerAdapter);

        //Submit button logic
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validateInput()) {
                    try {
                        String day = etDay.getText().toString().trim();
                        String time = etTime.getText().toString().trim();
                        int capacity = Integer.parseInt(etCapacity.getText().toString().trim());
                        int duration = Integer.parseInt(etDuration.getText().toString().trim());
                        double price = Double.parseDouble(etPrice.getText().toString().trim());
                        String type = spinnerType.getSelectedItem().toString();
                        String description = etDescription.getText().toString().trim();
                        String level = etLevel.getText().toString().trim();

                        // Save to local SQLite
                        boolean inserted = dbHelper.insertClass(day, time, capacity, duration, price, type, description, level);

                        if (inserted) {
                            // Generate string ID using timestamp
                            String id = String.valueOf(System.currentTimeMillis());

                            // Upload to Firebase with string ID
                            firebaseHelper.uploadClass(id, day, time, capacity, duration, price, type, description, level);

                            Toast.makeText(MainActivity.this, "Class saved & uploaded", Toast.LENGTH_SHORT).show();
                            Log.d("FirebaseUpload", "Sent to Firebase with ID: " + id);
                            clearFields();
                        } else {
                            Toast.makeText(MainActivity.this, "Error saving class", Toast.LENGTH_SHORT).show();
                            Log.e("SQLite", "Failed to insert into local DB");
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(MainActivity.this, "Invalid number input", Toast.LENGTH_LONG).show();
                        Log.e("InputError", "Number format issue", e);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Unexpected error", Toast.LENGTH_LONG).show();
                        Log.e("SubmitError", "Unexpected exception", e);
                    }
                }
            }
        });

        //View Courses button
        btnViewCourses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, ViewClassesActivity.class);
                startActivity(intent);

                Bundle bundle = new Bundle();
                bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, "ViewCoursesClicked");
                bundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "button");
                mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);
            }
        });
    }

    //Input validation
    private boolean validateInput() {
        if (etDay.getText().toString().trim().isEmpty()) {
            etDay.setError("Day is required");
            return false;
        }
        if (etTime.getText().toString().trim().isEmpty()) {
            etTime.setError("Time is required");
            return false;
        }
        if (etCapacity.getText().toString().trim().isEmpty()) {
            etCapacity.setError("Capacity is required");
            return false;
        }
        if (etDuration.getText().toString().trim().isEmpty()) {
            etDuration.setError("Duration is required");
            return false;
        }
        if (etPrice.getText().toString().trim().isEmpty()) {
            etPrice.setError("Price is required");
            return false;
        }
        return true;
    }

    // Clear all form fields
    private void clearFields() {
        etDay.setText("");
        etTime.setText("");
        etCapacity.setText("");
        etDuration.setText("");
        etPrice.setText("");
        etDescription.setText("");
        etLevel.setText("");
        spinnerType.setSelection(0);
    }
}