package com.ebookfrenzy.studentsreminder;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ebookfrenzy.studentsreminder.databinding.ActivityTaskDetailsBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskDetailsActivity extends AppCompatActivity {

    private ActivityTaskDetailsBinding binding;
    private TaskDao taskDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int taskId;
    private Task currentTask;   // null until the task has loaded
    private long dueDate;

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d, yyyy", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityTaskDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        taskDao = TaskDatabase.getDatabase(this).taskDao();

        // Step 5: read the task identifier sent by MainActivity
        Bundle extras = getIntent().getExtras();
        if (extras == null) {
            finish();
            return;
        }
        taskId = extras.getInt("id");

        // Step 6: load the task and fill in the form (only once)
        taskDao.getTaskById(taskId).observe(this, task -> {
            if (task == null) {
                finish();   // the task no longer exists
                return;
            }
            if (currentTask == null) {
                currentTask = task;
                fillForm(task);
            }
        });

        binding.dueDateButton.setOnClickListener(view -> pickDate());
        binding.saveButton.setOnClickListener(view -> saveChanges());
        binding.completeButton.setOnClickListener(view -> markCompleted());
        binding.deleteButton.setOnClickListener(view -> confirmDelete());
        binding.cancelButton.setOnClickListener(view -> finish());   // 8a
    }

    private void fillForm(Task task) {
        binding.nameText.setText(task.getName());
        binding.courseText.setText(task.getCourse());

        dueDate = task.getDueDate();
        binding.dueDateButton.setText(getString(R.string.due_date_format,
                dateFormat.format(new Date(dueDate))));

        switch (task.getPriority()) {
            case "High":
                binding.priorityGroup.check(R.id.priorityHigh);
                break;
            case "Low":
                binding.priorityGroup.check(R.id.priorityLow);
                break;
            default:
                binding.priorityGroup.check(R.id.priorityMedium);
        }

        if (task.getEstimatedMinutes() != null) {
            binding.minutesText.setText(String.valueOf(task.getEstimatedMinutes()));
        }
        if (task.getNotes() != null) {
            binding.notesText.setText(task.getNotes());
        }
    }

    private void pickDate() {
        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(dueDate);   // open on the task's current due date

        new DatePickerDialog(this,
                (picker, year, month, day) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, day, 23, 59, 0);
                    dueDate = chosen.getTimeInMillis();
                    binding.dueDateButton.setText(getString(R.string.due_date_format,
                            dateFormat.format(chosen.getTime())));
                },
                current.get(Calendar.YEAR),
                current.get(Calendar.MONTH),
                current.get(Calendar.DAY_OF_MONTH)).show();
    }

    private String selectedPriority() {
        int checked = binding.priorityGroup.getCheckedRadioButtonId();
        if (checked == R.id.priorityHigh) {
            return "High";
        } else if (checked == R.id.priorityLow) {
            return "Low";
        }
        return "Medium";
    }

    // Steps 7–10: save the edits and return to the list
    private void saveChanges() {
        if (currentTask == null) return;

        String name = binding.nameText.getText().toString().trim();
        String course = binding.courseText.getText().toString().trim();
        String minutes = binding.minutesText.getText().toString().trim();
        String notes = binding.notesText.getText().toString().trim();

        if (name.isEmpty() || course.isEmpty()) {
            Toast.makeText(this, R.string.fill_required, Toast.LENGTH_SHORT).show();
            return;
        }

        currentTask.setName(name);
        currentTask.setCourse(course);
        currentTask.setDueDate(dueDate);
        currentTask.setPriority(selectedPriority());
        currentTask.setEstimatedMinutes(minutes.isEmpty() ? null : Integer.parseInt(minutes));
        currentTask.setNotes(notes.isEmpty() ? null : notes);

        updateAndClose(currentTask);
    }

    // 7b: mark completed, which removes it from the active list
    private void markCompleted() {
        if (currentTask == null) return;
        currentTask.setCompleted(true);
        updateAndClose(currentTask);
    }

    private void updateAndClose(Task task) {
        executor.execute(() -> {
            try {
                taskDao.updateTask(task);
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                        R.string.save_failed, Toast.LENGTH_LONG).show());
            }
        });
        finish();
    }

    // 7a: ask before deleting
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    executor.execute(() -> taskDao.deleteTask(taskId));
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}