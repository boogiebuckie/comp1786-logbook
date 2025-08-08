package com.example.comp1768_logbook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private int editingTaskId = -1; // default: new task

    private EditText taskNameEditText, durationEditText, descriptionEditText;
    private DatePicker datePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_task);

        dbHelper = new DatabaseHelper(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_task_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        taskNameEditText = findViewById(R.id.taskName_edit);
        durationEditText = findViewById(R.id.duration_ed);
        descriptionEditText = findViewById(R.id.dp_editText);
        datePicker = findViewById(R.id.datePicker);

        // Set DatePicker to today by default
        Calendar c = Calendar.getInstance();
        datePicker.init(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH), null);

        // Check if this is an edit
        Intent intent = getIntent();
        if (intent.hasExtra("task_id")) {
            editingTaskId = intent.getIntExtra("task_id", -1);
            if (editingTaskId != -1) {
                // Pre-fill fields for editing
                taskNameEditText.setText(intent.getStringExtra("task_name"));
                durationEditText.setText(String.valueOf(intent.getIntExtra("task_duration", 0)));
                descriptionEditText.setText(intent.getStringExtra("task_descriptions"));

                long deadlineMillis = intent.getLongExtra("task_deadline", 0);
                if (deadlineMillis != 0) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTimeInMillis(deadlineMillis);
                    datePicker.updateDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
                }
            }
        }
    }

    // Called when user clicks Add/Save button
    public void onClickAddTask(View v) {
        try {
            String name = taskNameEditText.getText().toString().trim();
            String description = descriptionEditText.getText().toString().trim();
            int duration = Integer.parseInt(durationEditText.getText().toString().trim());

            // Build deadline string in dd/MM/yyyy format
            String deadlineStr = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                    datePicker.getDayOfMonth(),
                    datePicker.getMonth() + 1,
                    datePicker.getYear());

            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter task name", Toast.LENGTH_SHORT).show();
                return;
            }

            if (editingTaskId == -1) {
                // Insert new task
                dbHelper.insertTask(name, deadlineStr, duration, description);
                Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
            } else {
                // Update existing task
                dbHelper.updateTask(editingTaskId, name, deadlineStr, duration, description);
                Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
            }

            // Go back to ToDoList activity
            Intent intent = new Intent(this, ToDoList.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clear other activities
            startActivity(intent);
            finish();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid duration", Toast.LENGTH_SHORT).show();
        }
    }
}
