package com.example.tp_4;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MatiereAdapter extends RecyclerView.Adapter<MatiereAdapter.MatiereViewHolder> {

    public interface OnMatiereActionListener {
        void onItemClick(Matiere matiere);
        void onDeleteClick(Matiere matiere);
    }

    private List<Matiere> matiereList;
    private final OnMatiereActionListener listener;

    public MatiereAdapter(List<Matiere> matiereList, OnMatiereActionListener listener) {
        this.matiereList = matiereList;
        this.listener = listener;
    }

    public void setMatiereList(List<Matiere> matiereList) {
        this.matiereList = matiereList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MatiereViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_matiere, parent, false);
        return new MatiereViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatiereViewHolder holder, int position) {
        Matiere matiere = matiereList.get(position);
        holder.bind(matiere, listener);
    }

    @Override
    public int getItemCount() {
        return matiereList != null ? matiereList.size() : 0;
    }

    static class MatiereViewHolder extends RecyclerView.ViewHolder {
        View viewColorBadge;
        TextView tvNomMatiere, tvCodeMatiere, tvProfesseurMatiere;
        ImageView btnDeleteMatiere;

        public MatiereViewHolder(@NonNull View itemView) {
            super(itemView);
            viewColorBadge = itemView.findViewById(R.id.viewColorBadge);
            tvNomMatiere = itemView.findViewById(R.id.tvNomMatiere);
            tvCodeMatiere = itemView.findViewById(R.id.tvCodeMatiere);
            tvProfesseurMatiere = itemView.findViewById(R.id.tvProfesseurMatiere);
            btnDeleteMatiere = itemView.findViewById(R.id.btnDeleteMatiere);
        }

        public void bind(Matiere matiere, OnMatiereActionListener listener) {
            tvNomMatiere.setText(matiere.getNom());

            if (matiere.getCode() != null && !matiere.getCode().isEmpty()) {
                tvCodeMatiere.setVisibility(View.VISIBLE);
                tvCodeMatiere.setText(matiere.getCode());
            } else {
                tvCodeMatiere.setVisibility(View.GONE);
            }

            if (matiere.getProfesseur() != null && !matiere.getProfesseur().isEmpty()) {
                tvProfesseurMatiere.setText(matiere.getProfesseur());
            } else {
                tvProfesseurMatiere.setText("Prof. Non spécifié");
            }

            // Set color badge
            if (matiere.getCouleur() != null && !matiere.getCouleur().isEmpty()) {
                try {
                    int color = Color.parseColor(matiere.getCouleur());
                    viewColorBadge.getBackground().setTint(color);
                } catch (Exception e) {
                    viewColorBadge.getBackground().setTint(Color.parseColor("#0066FF"));
                }
            } else {
                viewColorBadge.getBackground().setTint(Color.parseColor("#0066FF"));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(matiere);
            });

            btnDeleteMatiere.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(matiere);
            });
        }
    }
}