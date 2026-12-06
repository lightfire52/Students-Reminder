package com.ebookfrenzy.studentsreminder;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ebookfrenzy.studentsreminder.databinding.ActivityAddTaskBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddTaskActivity extends AppCompatActivity {

    private ActivityAddTaskBinding binding;
    private TaskDao taskDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private Long dueDate = null;   // null until the user picks a date

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d, yyyy", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAddTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        taskDao = TaskDatabase.getDatabase(this).taskDao();

        binding.dueDateButton.setOnClickListener(view -> pickDate());
        binding.saveButton.setOnClickListener(view -> saveTask());
        binding.cancelButton.setOnClickListener(view -> finish());
    }

    private void pickDate() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, day) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, day, 23, 59, 0);
                    dueDate = chosen.getTimeInMillis();
                    binding.dueDateButton.setText(getString(R.string.due_date_format,
                            dateFormat.format(chosen.getTime())));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        dialog.show();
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

    private void saveTask() {
        String name = binding.nameText.getText().toString().trim();
        String course = binding.courseText.getText().toString().trim();
        String minutes = binding.minutesText.getText().toString().trim();
        String notes = binding.notesText.getText().toString().trim();

        // 8a: required information is missing
        if (name.isEmpty() || course.isEmpty() || dueDate == null) {
            Toast.makeText(this, R.string.fill_required, Toast.LENGTH_SHORT).show();
            return;
        }

        // 6a: optional fields can be left empty
        Integer estimatedMinutes = minutes.isEmpty() ? null : Integer.parseInt(minutes);
        String taskNotes = notes.isEmpty() ? null : notes;

        Task task = new Task(name, course, dueDate, selectedPriority(),
                estimatedMinutes, taskNotes);

        executor.execute(() -> {
            try {
                taskDao.insertTask(task);
            } catch (Exception e) {
                // 9a: database operation fails
                runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                        R.string.save_failed, Toast.LENGTH_LONG).show());
            }
        });

        finish();
    }
}