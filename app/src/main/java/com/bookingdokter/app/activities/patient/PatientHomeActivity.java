package com.bookingdokter.app.activities.patient;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.activities.auth.LoginActivity;
import com.bookingdokter.app.adapters.DoctorAdapter;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.models.Specialty;
import com.bookingdokter.app.repositories.AppointmentRepository;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.SpecialtyRepository;
import com.bookingdokter.app.utils.SessionManager;
import java.util.List;

public class PatientHomeActivity extends AppCompatActivity {

    private TextView tvGreeting, btnLogout, tvSearchTrigger, tvSeeAllDoctors;
    private TextView navDoctorsTab, navHistoryTab;
    private LinearLayout layoutSpecialtyChips;
    private RecyclerView rvHomeDoctors;

    private SessionManager sessionManager;
    private SpecialtyRepository specialtyRepository;
    private DoctorRepository doctorRepository;
    private AppointmentRepository appointmentRepository;
    private DoctorAdapter doctorAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"PATIENT".equals(sessionManager.getRole())) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_patient_home);

        specialtyRepository = new SpecialtyRepository(this);
        doctorRepository = new DoctorRepository(this);
        appointmentRepository = new AppointmentRepository(this);

        tvGreeting = findViewById(R.id.tvPatientGreeting);
        btnLogout = findViewById(R.id.btnPatientLogout);
        tvSearchTrigger = findViewById(R.id.tvHomeSearchTrigger);
        tvSeeAllDoctors = findViewById(R.id.tvSeeAllDoctors);
        layoutSpecialtyChips = findViewById(R.id.layoutHomeSpecialtyChips);
        rvHomeDoctors = findViewById(R.id.rvHomeDoctors);
        navDoctorsTab = findViewById(R.id.navDoctorsTab);
        navHistoryTab = findViewById(R.id.navHistoryTab);

        tvGreeting.setText("Hello, " + sessionManager.getFullName());

        rvHomeDoctors.setLayoutManager(new LinearLayoutManager(this));
        List<Doctor> activeDoctors = doctorRepository.getDoctors(true, null, "");
        if (activeDoctors.size() > 5) {
            activeDoctors = activeDoctors.subList(0, 5);
        }

        doctorAdapter = new DoctorAdapter(activeDoctors, false, new DoctorAdapter.OnDoctorActionListener() {
            @Override
            public void onBookClick(Doctor doctor) {
                Intent intent = new Intent(PatientHomeActivity.this, BookingActivity.class);
                intent.putExtra("doctor_id", doctor.getDoctorId());
                startActivity(intent);
            }

            @Override
            public void onEditClick(Doctor doctor) {
            }

            @Override
            public void onScheduleClick(Doctor doctor) {
            }
        });
        rvHomeDoctors.setAdapter(doctorAdapter);

        renderSpecialtyCards();

        tvSearchTrigger.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        tvSeeAllDoctors.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        navDoctorsTab.setOnClickListener(v -> startActivity(new Intent(this, DoctorListActivity.class)));
        navHistoryTab.setOnClickListener(v -> startActivity(new Intent(this, BookingHistoryActivity.class)));

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            redirectToLogin();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn() && "PATIENT".equals(sessionManager.getRole())) {
            checkUnreadNotifications();
        }
    }

    private void checkUnreadNotifications() {
        List<String> notifications = appointmentRepository.getUnreadNotifications(sessionManager.getUserId());
        if (!notifications.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Booking Status Update")
                    .setMessage(TextUtils.join("\n\n", notifications))
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void renderSpecialtyCards() {
        layoutSpecialtyChips.removeAllViews();
        List<Specialty> specialties = specialtyRepository.getAllSpecialties(true);
        for (Specialty spec : specialties) {
            TextView card = new TextView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(20);
            card.setLayoutParams(params);
            card.setBackgroundResource(R.drawable.bg_card_white);
            card.setPadding(36, 26, 36, 26);
            card.setGravity(Gravity.CENTER);
            card.setText(spec.getSpecialtyName());
            card.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            card.setTextSize(13f);
            card.setTypeface(null, android.graphics.Typeface.BOLD);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, DoctorListActivity.class);
                intent.putExtra("specialty_id", spec.getSpecialtyId());
                startActivity(intent);
            });
            layoutSpecialtyChips.addView(card);
        }
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}