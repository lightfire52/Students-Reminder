package com.ebookfrenzy.studentsreminder;

import android.database.Cursor;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    long insertTask(Task task);

    @Update
    void updateTask(Task task);

    @Query("DELETE FROM tasks WHERE id = :id")
    int deleteTask(int id);

    @Query("SELECT * FROM tasks WHERE completed = 0 ORDER BY dueDate ASC")
    LiveData<List<Task>> getActiveTasks();

    @Query("SELECT * FROM tasks WHERE id = :id")
    LiveData<Task> getTaskById(int id);

    @Query("SELECT * FROM tasks WHERE completed = 0 "
            + "ORDER BY CASE priority "
            + "WHEN 'High' THEN 3 WHEN 'Medium' THEN 2 ELSE 1 END DESC, "
            + "dueDate ASC LIMIT 1")
    LiveData<Task> getRecommendedTask();

    @Query("SELECT id, name, course, dueDate, priority FROM tasks "
            + "WHERE completed = 0 ORDER BY dueDate ASC")
    Cursor getActiveTasksCursor();
}