package com.bookingdokter.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.models.DoctorSchedule;
import com.bookingdokter.app.utils.DateTimeUtils;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {

    public interface OnScheduleToggleListener {
        void onToggle(DoctorSchedule schedule);
    }

    private List<DoctorSchedule> schedules;
    private final OnScheduleToggleListener listener;

    public ScheduleAdapter(List<DoctorSchedule> schedules, OnScheduleToggleListener listener) {
        this.schedules = schedules;
        this.listener = listener;
    }

    public void updateData(List<DoctorSchedule> newList) {
        this.schedules = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_schedule_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DoctorSchedule s = schedules.get(position);
        Context ctx = holder.itemView.getContext();

        int slotCount = DateTimeUtils.generateSlots(s.getStartTime(), s.getEndTime(), s.getSlotDuration()).size();
        holder.tvDate.setText(DateTimeUtils.formatDisplayDate(s.getPracticeDate()));
        holder.tvTime.setText(s.getStartTime() + " - " + s.getEndTime() + " • " + s.getSlotDuration() + " min (" + slotCount + " slots)");

        if (s.getIsActive() == 1) {
            holder.btnToggle.setText("ACTIVE");
            holder.btnToggle.setBackgroundResource(R.drawable.bg_badge_green);
            holder.btnToggle.setTextColor(ContextCompat.getColor(ctx, R.color.status_confirmed_text));
        } else {
            holder.btnToggle.setText("INACTIVE");
            holder.btnToggle.setBackgroundResource(R.drawable.bg_badge_red);
            holder.btnToggle.setTextColor(ContextCompat.getColor(ctx, R.color.status_cancelled_text));
        }

        holder.btnToggle.setOnClickListener(v -> listener.onToggle(s));
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTime;
        Button btnToggle;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvItemScheduleDate);
            tvTime = itemView.findViewById(R.id.tvItemScheduleTime);
            btnToggle = itemView.findViewById(R.id.btnToggleSchedule);
        }
    }
}