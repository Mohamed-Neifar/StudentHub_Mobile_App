package com.example.tp_4;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SeanceAdapter extends RecyclerView.Adapter<SeanceAdapter.SeanceViewHolder> {

    public interface OnSeanceActionListener {
        void onSeanceEdit(Seance seance);
        void onSeanceDelete(Seance seance);
    }

    private List<Seance> seanceList;
    private final OnSeanceActionListener listener;
    private final DatabaseHelper dbHelper;

    public SeanceAdapter(Context context, List<Seance> seanceList, OnSeanceActionListener listener) {
        this.seanceList = seanceList;
        this.listener = listener;
        this.dbHelper = new DatabaseHelper(context);
    }

    public void setSeanceList(List<Seance> seanceList) {
        this.seanceList = seanceList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SeanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seance, parent, false);
        return new SeanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeanceViewHolder holder, int position) {
        Seance seance = seanceList.get(position);
        holder.bind(seance, dbHelper, listener);
    }

    @Override
    public int getItemCount() {
        return seanceList != null ? seanceList.size() : 0;
    }

    static class SeanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvTimeSeance, tvMatiereSeance, tvSalleSeance, tvProfesseurSeance;
        View viewColorBadge;
        ImageView btnDeleteSeance;

        public SeanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTimeSeance = itemView.findViewById(R.id.tvTimeSeance);
            tvMatiereSeance = itemView.findViewById(R.id.tvMatiereSeance);
            tvSalleSeance = itemView.findViewById(R.id.tvSalleSeance);
            tvProfesseurSeance = itemView.findViewById(R.id.tvProfesseurSeance);
            viewColorBadge = itemView.findViewById(R.id.viewColorBadge);
            btnDeleteSeance = itemView.findViewById(R.id.btnDeleteSeance);
        }

        public void bind(Seance seance, DatabaseHelper dbHelper, OnSeanceActionListener listener) {
            String timeText = seance.getHeureDebut() + " - " + seance.getHeureFin();
            tvTimeSeance.setText(timeText);

            if (seance.getSalle() != null && !seance.getSalle().isEmpty()) {
                tvSalleSeance.setVisibility(View.VISIBLE);
                tvSalleSeance.setText("🏛️ " + seance.getSalle());
            } else {
                tvSalleSeance.setVisibility(View.GONE);
            }

            // Subject lookup
            Matiere matiere = dbHelper.getMatiereById(seance.getMatiereId());
            if (matiere != null) {
                tvMatiereSeance.setText(matiere.getNom());
                if (matiere.getProfesseur() != null && !matiere.getProfesseur().isEmpty()) {
                    tvProfesseurSeance.setVisibility(View.VISIBLE);
                    tvProfesseurSeance.setText("Prof: " + matiere.getProfesseur());
                } else {
                    tvProfesseurSeance.setVisibility(View.GONE);
                }

                if (matiere.getCouleur() != null && !matiere.getCouleur().isEmpty()) {
                    try {
                        viewColorBadge.getBackground().setTint(Color.parseColor(matiere.getCouleur()));
                    } catch (Exception ignored) {
                        viewColorBadge.getBackground().setTint(Color.parseColor("#0066FF"));
                    }
                }
            } else {
                tvMatiereSeance.setText("Matière non trouvée");
                tvProfesseurSeance.setVisibility(View.GONE);
            }

            // Click item to edit
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSeanceEdit(seance);
                }
            });

            // Delete action
            btnDeleteSeance.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSeanceDelete(seance);
                }
            });
        }
    }
}