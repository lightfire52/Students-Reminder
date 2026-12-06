package com.ebookfrenzy.studentsreminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ebookfrenzy.studentsreminder.databinding.ActivityMainBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private TaskDao taskDao;
    private TaskListAdapter adapter;
    private Task recommendedTask;

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        taskDao = TaskDatabase.getDatabase(this).taskDao();

        // List of active tasks; tapping a row opens its details
        adapter = new TaskListAdapter(R.layout.task_list_item,
                task -> openDetails(task.getId()));
        binding.taskRecycler.setLayoutManager(new LinearLayoutManager(this));
        binding.taskRecycler.setAdapter(adapter);

        taskDao.getActiveTasks().observe(this, tasks -> {
            adapter.setTaskList(tasks);
            binding.emptyText.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // Keep the recommendation up to date as tasks change
        taskDao.getRecommendedTask().observe(this, task -> {
            recommendedTask = task;
            if (binding.recommendationText.getVisibility() == View.VISIBLE) {
                showRecommendation();
            }
        });

        binding.recommendButton.setOnClickListener(view -> showRecommendation());

        binding.recommendationText.setOnClickListener(view -> {
            if (recommendedTask != null) {
                openDetails(recommendedTask.getId());
            }
        });

        binding.addButton.setOnClickListener(view -> {
            Intent i = new Intent(this, AddTaskActivity.class);
            startActivity(i);
        });
    }

    private void showRecommendation() {
        if (recommendedTask == null) {
            binding.recommendationText.setText(R.string.no_outstanding);
        } else {
            String due = dateFormat.format(new Date(recommendedTask.getDueDate()));
            binding.recommendationText.setText(getString(R.string.recommendation_format,
                    recommendedTask.getName(),
                    recommendedTask.getCourse(),
                    due,
                    recommendedTask.getPriority()));
        }
        binding.recommendationText.setVisibility(View.VISIBLE);
    }

    private void openDetails(int taskId) {
        Intent i = new Intent(this, TaskDetailsActivity.class);
        i.putExtra("id", taskId);
        startActivity(i);
    }
}