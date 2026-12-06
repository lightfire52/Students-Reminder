package com.ebookfrenzy.studentsreminder;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks")
public class Task {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String name;

    @NonNull
    private String course;

    private long dueDate;

    @NonNull
    private String priority;

    private Integer estimatedMinutes;

    private String notes;

    private boolean completed;

    public Task(@NonNull String name, @NonNull String course, long dueDate,
                @NonNull String priority, Integer estimatedMinutes, String notes) {
        this.name = name;
        this.course = course;
        this.dueDate = dueDate;
        this.priority = priority;
        this.estimatedMinutes = estimatedMinutes;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getName() { return name; }
    public void setName(@NonNull String name) { this.name = name; }

    @NonNull
    public String getCourse() { return course; }
    public void setCourse(@NonNull String course) { this.course = course; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    @NonNull
    public String getPriority() { return priority; }
    public void setPriority(@NonNull String priority) { this.priority = priority; }

    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}