package com.bookingdokter.app.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.models.Appointment;
import com.bookingdokter.app.utils.DateTimeUtils;
import java.util.List;
import java.util.Locale;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    public interface OnAppointmentActionListener {
        void onConfirm(Appointment appointment);
        void onReject(Appointment appointment);
        void onCancelByPatient(Appointment appointment);
    }

    private List<Appointment> appointments;
    private final boolean isAdminMode;
    private final OnAppointmentActionListener listener;

    public AppointmentAdapter(List<Appointment> appointments, boolean isAdminMode, OnAppointmentActionListener listener) {
        this.appointments = appointments;
        this.isAdminMode = isAdminMode;
        this.listener = listener;
    }

    public void updateData(List<Appointment> newList) {
        this.appointments = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_incoming_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Appointment appt = appointments.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvPatientName.setText(appt.getPatientName());
        holder.tvCode.setText(String.format(Locale.US, "#APT-%04d", appt.getAppointmentId()));
        holder.tvDoctorName.setText(appt.getDoctorName());
        holder.tvSpecialty.setText(appt.getSpecialtyName());
        holder.tvDateTime.setText(DateTimeUtils.formatDisplayDate(appt.getAppointmentDate()) + " • " + appt.getAppointmentTime());

        String visitLabel = "ONLINE".equals(appt.getVisitType()) ? "Online Consultation" : "In-Person Visit (" + appt.getClinicName() + ")";
        holder.tvVisitType.setText("Visit Type: " + visitLabel);

        String status = appt.getStatus();
        holder.tvStatus.setText(status);
        if ("CONFIRMED".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.status_confirmed_text));
        } else if ("CANCELLED".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_red);
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.status_cancelled_text));
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_yellow);
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.status_pending_text));
        }

        int pain = appt.getPainLevel();
        if (pain <= 3) {
            holder.tvPainBadge.setText("Pain Level: " + pain + "/10 (Low)");
            holder.tvPainBadge.setBackgroundResource(R.drawable.bg_badge_green);
            holder.tvPainBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_confirmed_text));
        } else if (pain <= 7) {
            holder.tvPainBadge.setText("Pain Level: " + pain + "/10 (Moderate)");
            holder.tvPainBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
            holder.tvPainBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_pending_text));
        } else {
            holder.tvPainBadge.setText("Pain Level: " + pain + "/10 (High)");
            holder.tvPainBadge.setBackgroundResource(R.drawable.bg_badge_red);
            holder.tvPainBadge.setTextColor(ContextCompat.getColor(ctx, R.color.status_cancelled_text));
        }

        if (appt.getSymptoms() != null && !appt.getSymptoms().isEmpty()) {
            holder.tvSymptoms.setVisibility(View.VISIBLE);
            holder.tvSymptoms.setText("Symptoms: " + TextUtils.join(", ", appt.getSymptoms()));
        } else {
            holder.tvSymptoms.setVisibility(View.GONE);
        }

        if ("PENDING".equals(status)) {
            holder.layoutActions.setVisibility(View.VISIBLE);
            if (isAdminMode) {
                holder.btnConfirm.setVisibility(View.VISIBLE);
                holder.btnReject.setText("Reject");
                holder.btnConfirm.setOnClickListener(v -> listener.onConfirm(appt));
                holder.btnReject.setOnClickListener(v -> listener.onReject(appt));
            } else {
                holder.btnConfirm.setVisibility(View.GONE);
                holder.btnReject.setText("Cancel Booking");
                holder.btnReject.setOnClickListener(v -> listener.onCancelByPatient(appt));
            }
        } else {
            holder.layoutActions.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatientName, tvCode, tvStatus, tvDoctorName, tvSpecialty, tvDateTime, tvVisitType, tvPainBadge, tvSymptoms;
        LinearLayout layoutActions;
        Button btnConfirm, btnReject;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPatientName = itemView.findViewById(R.id.tvBookingPatientName);
            tvCode = itemView.findViewById(R.id.tvBookingCode);
            tvStatus = itemView.findViewById(R.id.tvBookingStatusBadge);
            tvDoctorName = itemView.findViewById(R.id.tvBookingDoctorName);
            tvSpecialty = itemView.findViewById(R.id.tvBookingSpecialtyBadge);
            tvDateTime = itemView.findViewById(R.id.tvBookingDateTime);
            tvVisitType = itemView.findViewById(R.id.tvBookingVisitType);
            tvPainBadge = itemView.findViewById(R.id.tvPainLevelBadge);
            tvSymptoms = itemView.findViewById(R.id.tvBookingSymptoms);
            layoutActions = itemView.findViewById(R.id.layoutAdminActions);
            btnConfirm = itemView.findViewById(R.id.btnConfirmBooking);
            btnReject = itemView.findViewById(R.id.btnRejectBooking);
        }
    }
}