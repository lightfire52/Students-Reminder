package com.ebookfrenzy.studentsreminder;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.net.Uri;

import androidx.annotation.NonNull;

public class TaskProvider extends ContentProvider {

    public static final String AUTHORITY = "com.ebookfrenzy.studentsreminder.provider";
    public static final Uri CONTENT_URI =
            Uri.parse("content://" + AUTHORITY + "/tasks");

    // The two kinds of valid URI: the whole table, or one task by id
    private static final int TASKS = 1;      // content://.../tasks
    private static final int TASK_ID = 2;    // content://.../tasks/3

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, "tasks", TASKS);
        uriMatcher.addURI(AUTHORITY, "tasks/#", TASK_ID);
    }

    private TaskDao taskDao;

    @Override
    public boolean onCreate() {
        taskDao = TaskDatabase.getDatabase(getContext()).taskDao();
        return true;
    }

    @Override
    public Cursor query(@NonNull Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        if (uriMatcher.match(uri) != TASKS) {
            return null;   // 3a: invalid URI is rejected
        }
        return taskDao.getActiveTasksCursor();
    }

    @Override
    public Uri insert(@NonNull Uri uri, ContentValues values) {
        if (uriMatcher.match(uri) != TASKS || values == null) {
            return null;
        }

        String name = values.getAsString("name");
        String course = values.getAsString("course");
        Long dueDate = values.getAsLong("dueDate");
        String priority = values.getAsString("priority");

        if (name == null || course == null || dueDate == null) {
            return null;   // required fields missing
        }
        if (priority == null) {
            priority = "Medium";
        }

        Task task = new Task(name, course, dueDate, priority, null, null);
        long id = taskDao.insertTask(task);

        getContext().getContentResolver().notifyChange(uri, null);
        return ContentUris.withAppendedId(CONTENT_URI, id);
    }

    @Override
    public int delete(@NonNull Uri uri, String selection, String[] selectionArgs) {
        if (uriMatcher.match(uri) != TASK_ID) {
            return 0;
        }

        int id = (int) ContentUris.parseId(uri);
        int rows = taskDao.deleteTask(id);

        getContext().getContentResolver().notifyChange(uri, null);
        return rows;   // 4b: 0 if that task does not exist
    }

    @Override
    public int update(@NonNull Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        return 0;
    }

    @Override
    public String getType(@NonNull Uri uri) {
        return null;
    }
}