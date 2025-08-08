package com.example.comp1768_logbook;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Date;

public class ToDoList extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ArrayList<Task> tasklist;
    private TaskAdapter taskAdapter;
    private ListView taskListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_to_do_list);

        dbHelper = new DatabaseHelper(this);
        taskListView = findViewById(R.id.tasklist);

        // Load tasks from database
        tasklist = dbHelper.getAllTasks();

        // If no tasks yet, add a test task for demo
        if (tasklist.isEmpty()) {
            tasklist.add(new Task(-1, "Test Task", new Date(), 2, "Test Description"));
        }

        taskAdapter = new TaskAdapter(this, tasklist);
        taskListView.setAdapter(taskAdapter);
    }

    public void onClickAdd(View v) {
        Intent i = new Intent(this, AddTaskActivity.class);
        startActivity(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload tasks from DB in case of changes (add/edit/delete)
        tasklist.clear();
        tasklist.addAll(dbHelper.getAllTasks());
        taskAdapter.notifyDataSetChanged();
    }

    // Inner class for custom adapter
    public class TaskAdapter extends ArrayAdapter<Task> {

        public TaskAdapter(Context context, ArrayList<Task> tasks) {
            super(context, 0, tasks);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Task t = getItem(position);
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.task_item, parent, false);
            }

            TextView tvTaskName = convertView.findViewById(R.id.textView_TaskName);
            TextView tvDeadline = convertView.findViewById(R.id.tv_Deadline);
            TextView tvDuration = convertView.findViewById(R.id.tv_Duration);
            TextView tvDescriptions = convertView.findViewById(R.id.tv_Descriptions);

            tvTaskName.setText(t.name);
            tvDeadline.setText(t.deadline.toString().substring(0, 10));
            tvDuration.setText(String.valueOf(t.duration));
            tvDescriptions.setText(t.descriptions);

            ImageButton btnEdit = convertView.findViewById(R.id.btn_edit);
            ImageButton btnDelete = convertView.findViewById(R.id.btn_delete);

            // Edit button: launch AddTaskActivity for editing with task data
            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), AddTaskActivity.class);
                intent.putExtra("task_id", t.id);
                intent.putExtra("task_name", t.name);
                intent.putExtra("task_deadline", t.deadline.getTime());
                intent.putExtra("task_duration", t.duration);
                intent.putExtra("task_descriptions", t.descriptions);
                getContext().startActivity(intent);
            });

            // Delete button: delete from database and update list
            btnDelete.setOnClickListener(v -> {
                dbHelper.deleteTask(t.id);  // Delete from DB
                tasklist.remove(position);  // Remove from list
                notifyDataSetChanged();
                Toast.makeText(getContext(), "Deleted task: " + t.name, Toast.LENGTH_SHORT).show();
            });

            return convertView;
        }
    }
}
