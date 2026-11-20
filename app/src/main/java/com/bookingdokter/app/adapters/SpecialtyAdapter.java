package com.bookingdokter.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.models.Specialty;
import java.util.List;

public class SpecialtyAdapter extends RecyclerView.Adapter<SpecialtyAdapter.ViewHolder> {

    public interface OnSpecialtyEditListener {
        void onEdit(Specialty specialty);
    }

    private List<Specialty> specialties;
    private final OnSpecialtyEditListener listener;

    public SpecialtyAdapter(List<Specialty> specialties, OnSpecialtyEditListener listener) {
        this.specialties = specialties;
        this.listener = listener;
    }

    public void updateData(List<Specialty> newList) {
        this.specialties = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_specialty_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Specialty s = specialties.get(position);
        holder.tvCode.setText(s.getSpecialtyName());
        holder.tvDesc.setText(s.getDescription() != null ? s.getDescription() : "-");

        if (s.getIsActive() == 1) {
            holder.tvStatus.setText("ACTIVE");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_confirmed_text));
        } else {
            holder.tvStatus.setText("INACTIVE");
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_red);
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_cancelled_text));
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(s));
    }

    @Override
    public int getItemCount() {
        return specialties.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvStatus, tvDesc;
        Button btnEdit;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tvSpecialtyCode);
            tvStatus = itemView.findViewById(R.id.tvSpecialtyStatus);
            tvDesc = itemView.findViewById(R.id.tvSpecialtyDesc);
            btnEdit = itemView.findViewById(R.id.btnEditSpecialty);
        }
    }
}