package com.example.universalyoga;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database name and version
    private static final String DATABASE_NAME = "yoga.db";
    private static final int DATABASE_VERSION = 2;

    // Table: yoga_classes
    public static final String TABLE_CLASSES = "yoga_classes";
    public static final String COLUMN_CLASS_ID = "id";
    public static final String COLUMN_DAY = "day";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_CAPACITY = "capacity";
    public static final String COLUMN_DURATION = "duration";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_LEVEL = "level";

    // Table: class_instances
    public static final String TABLE_INSTANCES = "class_instances";
    public static final String COLUMN_INSTANCE_ID = "id";
    public static final String COLUMN_INSTANCE_COURSE_ID = "course_id";
    public static final String COLUMN_INSTANCE_DATE = "date";
    public static final String COLUMN_INSTANCE_TEACHER = "teacher";
    public static final String COLUMN_INSTANCE_COMMENTS = "comments";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Called when the database is first created
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createClassesTable = "CREATE TABLE " + TABLE_CLASSES + " (" +
                COLUMN_CLASS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_DAY + " TEXT NOT NULL, " +
                COLUMN_TIME + " TEXT NOT NULL, " +
                COLUMN_CAPACITY + " INTEGER NOT NULL, " +
                COLUMN_DURATION + " INTEGER NOT NULL, " +
                COLUMN_PRICE + " REAL NOT NULL, " +
                COLUMN_TYPE + " TEXT NOT NULL, " +
                COLUMN_DESCRIPTION + " TEXT, " +
                COLUMN_LEVEL + " TEXT)";

        String createInstancesTable = "CREATE TABLE " + TABLE_INSTANCES + " (" +
                COLUMN_INSTANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_INSTANCE_COURSE_ID + " INTEGER NOT NULL, " +
                COLUMN_INSTANCE_DATE + " TEXT NOT NULL, " +
                COLUMN_INSTANCE_TEACHER + " TEXT NOT NULL, " +
                COLUMN_INSTANCE_COMMENTS + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_INSTANCE_COURSE_ID + ") REFERENCES " + TABLE_CLASSES + "(" + COLUMN_CLASS_ID + "))";

        db.execSQL(createClassesTable);
        db.execSQL(createInstancesTable);
    }

    // Called when the database version is upgraded
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSTANCES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLASSES);
        onCreate(db);
    }

    // ===== Yoga Class Methods =====

    public boolean insertClass(String day, String time, int capacity, int duration,
                               double price, String type, String description, String level) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DAY, day);
        values.put(COLUMN_TIME, time);
        values.put(COLUMN_CAPACITY, capacity);
        values.put(COLUMN_DURATION, duration);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_LEVEL, level);
        long result = db.insert(TABLE_CLASSES, null, values);
        db.close();
        return result != -1;
    }

    public Cursor getAllClasses() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CLASSES, null);
    }

    public boolean deleteClass(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CLASSES, COLUMN_CLASS_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ===== Class Instance Methods =====

    public boolean insertInstance(int courseId, String date, String teacher, String comments) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_INSTANCE_COURSE_ID, courseId);
        values.put(COLUMN_INSTANCE_DATE, date);
        values.put(COLUMN_INSTANCE_TEACHER, teacher);
        values.put(COLUMN_INSTANCE_COMMENTS, comments);
        long result = db.insert(TABLE_INSTANCES, null, values);
        db.close();
        return result != -1;
    }

    public Cursor getInstancesByCourse(int courseId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_INSTANCES + " WHERE " +
                COLUMN_INSTANCE_COURSE_ID + "=?", new String[]{String.valueOf(courseId)});
    }

    public boolean deleteInstance(int instanceId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_INSTANCES, COLUMN_INSTANCE_ID + "=?", new String[]{String.valueOf(instanceId)});
        db.close();
        return rows > 0;
    }
    // ===== Search Methods =====
    public Cursor searchByTeacher(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM classes WHERE id IN (SELECT course_id FROM instances WHERE teacher LIKE ?)",
                new String[]{"%" + name + "%"}
        );
    }

    public Cursor searchByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM classes WHERE id IN (SELECT course_id FROM instances WHERE date LIKE ?)",
                new String[]{"%" + date + "%"}
        );
    }

    public Cursor searchByDay(String day) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM classes WHERE day LIKE ?",
                new String[]{"%" + day + "%"}
        );
}}

