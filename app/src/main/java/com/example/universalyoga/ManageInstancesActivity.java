package com.example.universalyoga;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ManageInstancesActivity extends AppCompatActivity {

    // UI Elements
    Spinner spinnerCourses;
    EditText etDate, etTeacher, etComments;
    Button btnAddInstance;
    ListView listViewInstances;
    TextView emptyView;

    // Database Helper
    DatabaseHelper dbHelper;

    // Lists to store Course and Instance IDs
    ArrayList<Integer> courseIdList = new ArrayList<>();
    ArrayList<Integer> instanceIdList = new ArrayList<>();

    // Adapters for Spinner and ListView
    ArrayAdapter<String> courseAdapter;
    ArrayAdapter<String> instanceAdapter;

    // Tracks the currently selected course
    int selectedCourseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_instances);

        // Initialize DB helper
        dbHelper = new DatabaseHelper(this);

        // Bind UI components
        spinnerCourses = findViewById(R.id.spinnerCourses);
        etDate = findViewById(R.id.etDate);
        etTeacher = findViewById(R.id.etTeacher);
        etComments = findViewById(R.id.etComments);
        btnAddInstance = findViewById(R.id.btnAddInstance);
        listViewInstances = findViewById(R.id.listViewInstances);

        // Optional empty view for ListView
        listViewInstances.setEmptyView(new TextView(this));

        // Handle course selection from spinner
        spinnerCourses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                selectedCourseId = courseIdList.get(position);  // Get selected course ID
                loadInstances(selectedCourseId);                // Load instances for selected course
                Toast.makeText(getApplicationContext(), "Course ID " + selectedCourseId + " selected", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        // Handle "Add Instance" button click
        btnAddInstance.setOnClickListener(view -> {
            if (selectedCourseId == -1) {
                Toast.makeText(this, "Select a course first", Toast.LENGTH_SHORT).show();
                return;
            }

            String date = etDate.getText().toString().trim();
            String teacher = etTeacher.getText().toString().trim();
            String comments = etComments.getText().toString().trim();

            // Validate input
            if (date.isEmpty()) {
                etDate.setError("Date is required");
                return;
            }
            if (teacher.isEmpty()) {
                etTeacher.setError("Teacher is required");
                return;
            }

            // Insert into DB
            btnAddInstance.setEnabled(false);
            boolean inserted = dbHelper.insertInstance(selectedCourseId, date, teacher, comments);
            btnAddInstance.setEnabled(true);

            if (inserted) {
                Toast.makeText(this, "Instance added", Toast.LENGTH_SHORT).show();
                // Reset fields and refresh list
                etDate.setText("");
                etTeacher.setText("");
                etComments.setText("");
                loadInstances(selectedCourseId);
            } else {
                Toast.makeText(this, "Error adding instance", Toast.LENGTH_SHORT).show();
            }
        });

        // Long press to delete an instance
        listViewInstances.setOnItemLongClickListener((adapterView, view, position, id) -> {
            int instanceId = instanceIdList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Delete Instance")
                    .setMessage("Are you sure you want to delete this class instance?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        boolean deleted = dbHelper.deleteInstance(instanceId);
                        if (deleted) {
                            Toast.makeText(this, "Instance deleted", Toast.LENGTH_SHORT).show();
                            loadInstances(selectedCourseId);
                        } else {
                            Toast.makeText(this, "Error deleting", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourses(); // Refresh course list every time activity resumes
    }

    // Load courses into spinner
    private void loadCourses() {
        courseIdList.clear();
        ArrayList<String> courseNames = new ArrayList<>();

        Cursor cursor = dbHelper.getAllClasses();
        if (cursor.getCount() == 0) {
            courseNames.add("No classes");
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String day = cursor.getString(1);
                String time = cursor.getString(2);
                String type = cursor.getString(6);

                courseIdList.add(id);
                courseNames.add("[" + id + "] " + type + " - " + day + " " + time);
            }
        }

        courseAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, courseNames);
        spinnerCourses.setAdapter(courseAdapter);
    }

    // Load instances for a selected course
    private void loadInstances(int courseId) {
        instanceIdList.clear();
        ArrayList<String> instanceList = new ArrayList<>();

        Cursor cursor = dbHelper.getInstancesByCourse(courseId);
        if (cursor.getCount() == 0) {
            instanceList.add("No instances");
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String date = cursor.getString(2);
                String teacher = cursor.getString(3);
                String comments = cursor.getString(4);

                instanceIdList.add(id);
                instanceList.add("ID: " + id + "\nDate: " + date + "\nTeacher: " + teacher + "\n" + comments);
            }
        }

        instanceAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, instanceList);
        listViewInstances.setAdapter(instanceAdapter);
    }
}
