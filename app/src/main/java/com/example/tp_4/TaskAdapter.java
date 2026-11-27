package com.example.tp_4;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onTaskStatutChanged(Tache task, boolean isCompleted);
        void onTaskEdit(Tache task);
        void onTaskDelete(Tache task);
    }

    private List<Tache> taskList;
    private final OnTaskActionListener listener;
    private final DatabaseHelper dbHelper;

    public TaskAdapter(Context context, List<Tache> taskList, OnTaskActionListener listener) {
        this.taskList = taskList;
        this.listener = listener;
        this.dbHelper = new DatabaseHelper(context);
    }

    public void setTaskList(List<Tache> taskList) {
        this.taskList = taskList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Tache task = taskList.get(position);
        holder.bind(task, dbHelper, listener);
    }

    @Override
    public int getItemCount() {
        return taskList != null ? taskList.size() : 0;
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbTaskStatut;
        TextView tvTitreTask, tvDescriptionTask, tvPrioriteTask, tvMatiereTask, tvDateEcheanceTask;
        ImageView btnDeleteTask;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cbTaskStatut = itemView.findViewById(R.id.cbTaskStatut);
            tvTitreTask = itemView.findViewById(R.id.tvTitreTask);
            tvDescriptionTask = itemView.findViewById(R.id.tvDescriptionTask);
            tvPrioriteTask = itemView.findViewById(R.id.tvPrioriteTask);
            tvMatiereTask = itemView.findViewById(R.id.tvMatiereTask);
            tvDateEcheanceTask = itemView.findViewById(R.id.tvDateEcheanceTask);
            btnDeleteTask = itemView.findViewById(R.id.btnDeleteTask);
        }

        public void bind(Tache task, DatabaseHelper dbHelper, OnTaskActionListener listener) {
            tvTitreTask.setText(task.getTitre());

            // Handle Checkbox & Strike-through
            boolean isCompleted = (task.getStatut() == 1);
            cbTaskStatut.setOnCheckedChangeListener(null); // Clear previous listener
            cbTaskStatut.setChecked(isCompleted);

            if (isCompleted) {
                tvTitreTask.setPaintFlags(tvTitreTask.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitreTask.setAlpha(0.6f);
            } else {
                tvTitreTask.setPaintFlags(tvTitreTask.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTitreTask.setAlpha(1.0f);
            }

            cbTaskStatut.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onTaskStatutChanged(task, isChecked);
                }
            });

            // Description
            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                tvDescriptionTask.setVisibility(View.VISIBLE);
                tvDescriptionTask.setText(task.getDescription());
            } else {
                tvDescriptionTask.setVisibility(View.GONE);
            }

            // Priority styling
            String priorite = task.getPriorite() != null ? task.getPriorite() : "Moyenne";
            tvPrioriteTask.setText(priorite);
            if ("Haute".equalsIgnoreCase(priorite)) {
                tvPrioriteTask.setBackgroundResource(R.drawable.bg_tag_deadline);
                tvPrioriteTask.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_danger));
            } else if ("Basse".equalsIgnoreCase(priorite)) {
                tvPrioriteTask.setBackgroundResource(R.drawable.bg_tag_in_progress);
                tvPrioriteTask.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.primary_blue));
            } else {
                tvPrioriteTask.setBackgroundResource(R.drawable.bg_tag_todo);
                tvPrioriteTask.setTextColor(Color.parseColor("#D97706"));
            }

            // Due Date
            if (task.getDateEcheance() != null && !task.getDateEcheance().isEmpty()) {
                tvDateEcheanceTask.setVisibility(View.VISIBLE);
                tvDateEcheanceTask.setText("📅 " + task.getDateEcheance());
            } else {
                tvDateEcheanceTask.setVisibility(View.GONE);
            }

            // Subject name lookup
            if (task.getMatiereId() > 0) {
                Matiere matiere = dbHelper.getMatiereById(task.getMatiereId());
                if (matiere != null) {
                    tvMatiereTask.setVisibility(View.VISIBLE);
                    tvMatiereTask.setText(matiere.getNom());
                } else {
                    tvMatiereTask.setVisibility(View.GONE);
                }
            } else {
                tvMatiereTask.setVisibility(View.GONE);
            }

            // Click item to edit
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskEdit(task);
                }
            });

            btnDeleteTask.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskDelete(task);
                }
            });
        }
    }
}