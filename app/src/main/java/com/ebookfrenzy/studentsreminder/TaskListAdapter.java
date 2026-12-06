package com.ebookfrenzy.studentsreminder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskListAdapter
        extends RecyclerView.Adapter<TaskListAdapter.ViewHolder> {

    // Called when a row is tapped. MainActivity decides what happens.
    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    private final int taskItemLayout;
    private final OnTaskClickListener listener;
    private List<Task> taskList;

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d", Locale.US);

    public TaskListAdapter(int layoutId, OnTaskClickListener listener) {
        this.taskItemLayout = layoutId;
        this.listener = listener;
    }

    public void setTaskList(List<Task> tasks) {
        taskList = tasks;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return taskList == null ? 0 : taskList.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(taskItemLayout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.name.setText(task.getName());
        holder.course.setText(task.getCourse());

        String due = dateFormat.format(new Date(task.getDueDate()));
        holder.details.setText(holder.itemView.getContext()
                .getString(R.string.task_details, due, task.getPriority()));

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView course;
        TextView details;

        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.taskName);
            course = itemView.findViewById(R.id.taskCourse);
            details = itemView.findViewById(R.id.taskDetails);
        }
    }
}