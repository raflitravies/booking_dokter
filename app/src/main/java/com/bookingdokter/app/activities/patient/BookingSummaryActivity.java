package com.bookingdokter.app.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bookingdokter.app.R;
import com.bookingdokter.app.models.Appointment;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.repositories.AppointmentRepository;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.utils.DateTimeUtils;
import com.bookingdokter.app.utils.SessionManager;
import java.util.ArrayList;

public class BookingSummaryActivity extends AppCompatActivity {

    private TextView btnBack, tvDocName, tvDocSpec, tvPatientName, tvDateTime, tvVisitType, tvSymptoms, tvPainBadge, tvFee;
    private Button btnConfirm, btnEdit;

    private SessionManager sessionManager;
    private DoctorRepository doctorRepository;
    private AppointmentRepository appointmentRepository;

    private int doctorId, scheduleId, painLevel;
    private String patientName, appointmentDate, appointmentTime, visitType;
    private ArrayList<String> symptoms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"PATIENT".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_booking_summary);

        doctorRepository = new DoctorRepository(this);
        appointmentRepository = new AppointmentRepository(this);

        doctorId = getIntent().getIntExtra("doctor_id", -1);
        scheduleId = getIntent().getIntExtra("schedule_id", -1);
        patientName = getIntent().getStringExtra("patient_name");
        appointmentDate = getIntent().getStringExtra("appointment_date");
        appointmentTime = getIntent().getStringExtra("appointment_time");
        visitType = getIntent().getStringExtra("visit_type");
        painLevel = getIntent().getIntExtra("pain_level", 5);
        symptoms = getIntent().getStringArrayListExtra("symptoms");

        Doctor doctor = doctorRepository.getDoctorById(doctorId);
        if (doctor == null) {
            finish();
            return;
        }

        btnBack = findViewById(R.id.btnBackSummary);
        tvDocName = findViewById(R.id.tvSummaryDocName);
        tvDocSpec = findViewById(R.id.tvSummaryDocSpec);
        tvPatientName = findViewById(R.id.tvSummaryPatientName);
        tvDateTime = findViewById(R.id.tvSummaryDateTime);
        tvVisitType = findViewById(R.id.tvSummaryVisitType);
        tvSymptoms = findViewById(R.id.tvSummarySymptoms);
        tvPainBadge = findViewById(R.id.tvSummaryPainBadge);
        tvFee = findViewById(R.id.tvSummaryFee);
        btnConfirm = findViewById(R.id.btnConfirmFinalBooking);
        btnEdit = findViewById(R.id.btnEditBookingData);

        tvDocName.setText(doctor.getDoctorName());
        tvDocSpec.setText(doctor.getSpecialtyName() + " • " + doctor.getClinicName());
        tvPatientName.setText(patientName);
        tvDateTime.setText(DateTimeUtils.formatDisplayDate(appointmentDate) + " • " + appointmentTime);
        tvVisitType.setText("ONLINE".equals(visitType) ? "Online Consultation" : "In-Person Visit");
        tvFee.setText(DateTimeUtils.formatCurrency(doctor.getConsultationFee()));

        if (symptoms != null && !symptoms.isEmpty()) {
            tvSymptoms.setText(TextUtils.join(", ", symptoms));
        } else {
            tvSymptoms.setText("None reported");
        }

        if (painLevel <= 3) {
            tvPainBadge.setText(painLevel + " / 10 (Low)");
            tvPainBadge.setBackgroundResource(R.drawable.bg_badge_green);
            tvPainBadge.setTextColor(ContextCompat.getColor(this, R.color.status_confirmed_text));
        } else if (painLevel <= 7) {
            tvPainBadge.setText(painLevel + " / 10 (Moderate)");
            tvPainBadge.setBackgroundResource(R.drawable.bg_badge_yellow);
            tvPainBadge.setTextColor(ContextCompat.getColor(this, R.color.status_pending_text));
        } else {
            tvPainBadge.setText(painLevel + " / 10 (High)");
            tvPainBadge.setBackgroundResource(R.drawable.bg_badge_red);
            tvPainBadge.setTextColor(ContextCompat.getColor(this, R.color.status_cancelled_text));
        }

        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> submitFinalBooking());
    }

    private void submitFinalBooking() {
        Appointment appointment = new Appointment();
        appointment.setPatientId(sessionManager.getUserId());
        appointment.setDoctorId(doctorId);
        appointment.setScheduleId(scheduleId);
        appointment.setPatientName(patientName);
        appointment.setAppointmentDate(appointmentDate);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setVisitType(visitType);
        appointment.setPainLevel(painLevel);
        appointment.setSymptoms(symptoms);

        String result = appointmentRepository.createAppointment(appointment);
        if ("SUCCESS".equals(result)) {
            Toast.makeText(this, "Appointment submitted! Waiting for Admin approval.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, BookingHistoryActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
        }
    }
}