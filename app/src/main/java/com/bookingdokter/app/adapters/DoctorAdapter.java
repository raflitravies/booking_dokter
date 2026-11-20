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
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.utils.DateTimeUtils;
import java.util.List;

public class DoctorAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnDoctorActionListener {
        void onBookClick(Doctor doctor);
        void onEditClick(Doctor doctor);
        void onScheduleClick(Doctor doctor);
    }

    private List<Doctor> doctors;
    private final boolean isAdminMode;
    private final OnDoctorActionListener listener;

    public DoctorAdapter(List<Doctor> doctors, boolean isAdminMode, OnDoctorActionListener listener) {
        this.doctors = doctors;
        this.isAdminMode = isAdminMode;
        this.listener = listener;
    }

    public void updateData(List<Doctor> newList) {
        this.doctors = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (isAdminMode) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_doctor_admin, parent, false);
            return new AdminViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_doctor_patient, parent, false);
            return new PatientViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Doctor doctor = doctors.get(position);
        Context ctx = holder.itemView.getContext();

        if (holder instanceof AdminViewHolder) {
            AdminViewHolder vh = (AdminViewHolder) holder;
            vh.tvName.setText(doctor.getDoctorName());
            vh.tvSpec.setText(doctor.getSpecialtyName() + " • " + doctor.getClinicName());

            if (doctor.getIsActive() == 1) {
                vh.tvStatus.setText("ACTIVE");
                vh.tvStatus.setBackgroundResource(R.drawable.bg_badge_green);
                vh.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.status_confirmed_text));
            } else {
                vh.tvStatus.setText("INACTIVE");
                vh.tvStatus.setBackgroundResource(R.drawable.bg_badge_red);
                vh.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.status_cancelled_text));
            }

            vh.btnSchedule.setOnClickListener(v -> listener.onScheduleClick(doctor));
            vh.btnEdit.setOnClickListener(v -> listener.onEditClick(doctor));
        } else if (holder instanceof PatientViewHolder) {
            PatientViewHolder vh = (PatientViewHolder) holder;
            vh.tvName.setText(doctor.getDoctorName());
            vh.tvSpecialty.setText(doctor.getSpecialtyName() + " Specialist");
            vh.tvRating.setText("★ " + doctor.getRating() + " (" + doctor.getReviewCount() + " reviews)");
            vh.tvClinic.setText(doctor.getClinicName());
            vh.tvExperience.setText(doctor.getExperienceYears() + " yrs exp.");
            vh.tvFee.setText(DateTimeUtils.formatCurrency(doctor.getConsultationFee()));
            vh.btnBook.setOnClickListener(v -> listener.onBookClick(doctor));
        }
    }

    @Override
    public int getItemCount() {
        return doctors.size();
    }

    static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSpec, tvStatus;
        Button btnSchedule, btnEdit;

        AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAdminDoctorName);
            tvSpec = itemView.findViewById(R.id.tvAdminDoctorSpec);
            tvStatus = itemView.findViewById(R.id.tvAdminDoctorStatus);
            btnSchedule = itemView.findViewById(R.id.btnDoctorSchedule);
            btnEdit = itemView.findViewById(R.id.btnEditDoctor);
        }
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSpecialty, tvRating, tvClinic, tvExperience, tvFee;
        Button btnBook;

        PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPatientDoctorName);
            tvSpecialty = itemView.findViewById(R.id.tvPatientDoctorSpec);
            tvRating = itemView.findViewById(R.id.tvPatientDoctorRating);
            tvClinic = itemView.findViewById(R.id.tvPatientDoctorClinic);
            tvExperience = itemView.findViewById(R.id.tvPatientDoctorExp);
            tvFee = itemView.findViewById(R.id.tvPatientDoctorFee);
            btnBook = itemView.findViewById(R.id.btnBookDoctorNow);
        }
    }
}