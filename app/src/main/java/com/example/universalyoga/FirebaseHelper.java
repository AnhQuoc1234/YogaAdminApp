package com.example.universalyoga;

import android.util.Log;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

public class FirebaseHelper {

    // Reference to the "classes" node in your Realtime Database
    private final DatabaseReference database;

    // Constructor initializes the Firebase Database reference using the full URL to the database
    public FirebaseHelper() {
        database = FirebaseDatabase.getInstance(
                "https://universalyoga-f0323-default-rtdb.asia-southeast1.firebasedatabase.app"
        ).getReference("classes");
    }

    /**
     * Uploads a yoga class to Firebase under a specific class ID
     * @param id          The unique ID for the class (used as node key)
     * @param day         Day of the class (e.g., "Monday")
     * @param time        Time of the class (e.g., "08:00")
     * @param capacity    Number of students allowed
     * @param duration    Duration of the class in minutes
     * @param price       Price of the class (in your chosen currency)
     * @param type        Type of yoga class (e.g., Hatha, Vinyasa)
     * @param description Class description (free text)
     * @param level       Difficulty level (e.g., Beginner, Intermediate)
     */
    public void uploadClass(String id, String day, String time, int capacity, int duration, double price, String type, String description, String level) {
        // Create a map to hold all class information
        HashMap<String, Object> data = new HashMap<>();
        data.put("day", day);
        data.put("time", time);
        data.put("capacity", capacity);
        data.put("duration", duration);
        data.put("price", price);
        data.put("type", type);
        data.put("description", description);
        data.put("level", level);

        // Debug log before uploading
        Log.d("FirebaseUpload", "Uploading with string ID: " + id);

        // Upload the data to Firebase under the node "classes/id"
        database.child(id).setValue(data)
                .addOnSuccessListener(aVoid -> {
                    // Log on success
                    Log.d("FirebaseUpload", " Uploaded successfully to Firebase under ID: " + id);
                })
                .addOnFailureListener(e -> {
                    // Log if upload fails
                    Log.e("FirebaseUpload", " Failed to upload", e);
                });
    }
}

