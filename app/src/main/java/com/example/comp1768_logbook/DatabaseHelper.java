package com.example.comp1768_logbook;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Tasks.db";
    private static final int DATABASE_VERSION = 1;

    // Table and column names
    private static final String TABLE_NAME = "task_details";
    private static final String ID_COLUMN = "task_id";
    private static final String NAME_COLUMN = "task_name";
    private static final String DEADLINE_COLUMN = "task_deadline";
    private static final String DURATION_COLUMN = "task_duration";
    private static final String DESCRIPTIONS_COLUMN = "task_descriptions";

    // Date format used for storing and retrieving dates
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create the database table
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + TABLE_NAME + " (" +
                ID_COLUMN + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                NAME_COLUMN + " TEXT, " +
                DEADLINE_COLUMN + " TEXT, " +
                DURATION_COLUMN + " INTEGER, " +
                DESCRIPTIONS_COLUMN + " TEXT);";
        db.execSQL(createTableQuery);
    }

    // Handle database upgrades
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(this.getClass().getName(), "Upgrading database to version " + newVersion + ". All old data will be lost.");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Insert a new task
    public long insertTask(String task_name, String deadline, int duration, String descriptions) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NAME_COLUMN, task_name);
        values.put(DEADLINE_COLUMN, deadline);
        values.put(DURATION_COLUMN, duration);
        values.put(DESCRIPTIONS_COLUMN, descriptions);
        return db.insert(TABLE_NAME, null, values);
    }

    // Insert a task from a Task object
    public long insertTask(Task task) {
        return insertTask(task.name, DATE_FORMAT.format(task.deadline), task.duration, task.descriptions);
    }

    // Update a task
    public int updateTask(int id, String task_name, String deadline, int duration, String descriptions) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NAME_COLUMN, task_name);
        values.put(DEADLINE_COLUMN, deadline);
        values.put(DURATION_COLUMN, duration);
        values.put(DESCRIPTIONS_COLUMN, descriptions);
        return db.update(TABLE_NAME, values, ID_COLUMN + " = ?", new String[]{String.valueOf(id)});
    }

    // Update from a Task object
    public int updateTask(Task task) {
        return updateTask(task.id, task.name, DATE_FORMAT.format(task.deadline), task.duration, task.descriptions);
    }

    // Delete a task
    public int deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, ID_COLUMN + " = ?", new String[]{String.valueOf(id)});
    }

    // Get all tasks as an ArrayList
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_NAME, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(ID_COLUMN));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(NAME_COLUMN));
                String deadlineStr = cursor.getString(cursor.getColumnIndexOrThrow(DEADLINE_COLUMN));
                int duration = cursor.getInt(cursor.getColumnIndexOrThrow(DURATION_COLUMN));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DESCRIPTIONS_COLUMN));

                Date deadline = null;
                try {
                    deadline = DATE_FORMAT.parse(deadlineStr);
                } catch (ParseException e) {
                    e.printStackTrace(); // Log or handle parse error
                }

                Task task = new Task(id, name, deadline, duration, description);
                tasks.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return tasks;
    }
}
