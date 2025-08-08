package com.example.universalyoga;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ViewClassesActivity extends AppCompatActivity {

    ListView listViewCourses;
    SearchView searchView;
    Button btnManageInstances;

    DatabaseHelper dbHelper;
    ArrayList<String> classList;
    ArrayList<Integer> idList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_classes);

        // Bind views
        searchView = findViewById(R.id.searchView);
        listViewCourses = findViewById(R.id.listViewCourses);
        btnManageInstances = findViewById(R.id.btnManageInstances);

        // Setup
        dbHelper = new DatabaseHelper(this);
        classList = new ArrayList<>();
        idList = new ArrayList<>();

        // Load and display data
        loadClasses();

        // Handle search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // we use real-time filtering
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) {
                    adapter.getFilter().filter(newText);
                }
                return true;
            }
        });

        //  manage instances
        btnManageInstances.setOnClickListener(view -> {
            Intent intent = new Intent(ViewClassesActivity.this, ManageInstancesActivity.class);
            startActivity(intent);
        });

        // Delete class on long press
        listViewCourses.setOnItemLongClickListener((adapterView, view, position, id) -> {
            int selectedId = idList.get(position);
            showDeleteDialog(selectedId);
            return true;
        });
    }

    private void loadClasses() {
        classList.clear();
        idList.clear();

        Cursor cursor = dbHelper.getAllClasses();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No classes found.", Toast.LENGTH_SHORT).show();
            return;
        }

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String day = cursor.getString(1);
            String time = cursor.getString(2);
            String type = cursor.getString(6);
            String level = cursor.getString(8);

            String item = "ID: " + id + "\n" + day + " - " + time + " - " + type + " (" + level + ")";
            classList.add(item);
            idList.add(id);
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, classList);
        listViewCourses.setAdapter(adapter);
    }

    private void showDeleteDialog(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Class")
                .setMessage("Are you sure you want to delete this class?")
                .setPositiveButton("Yes", (dialogInterface, i) -> {
                    boolean success = dbHelper.deleteClass(id);
                    if (success) {
                        Toast.makeText(ViewClassesActivity.this, "Class deleted", Toast.LENGTH_SHORT).show();
                        loadClasses();
                    } else {
                        Toast.makeText(ViewClassesActivity.this, "Error deleting class", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}
