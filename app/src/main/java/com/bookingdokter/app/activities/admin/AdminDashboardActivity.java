package com.bookingdokter.app.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bookingdokter.app.R;
import com.bookingdokter.app.activities.auth.LoginActivity;
import com.bookingdokter.app.repositories.AppointmentRepository;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.SpecialtyRepository;
import com.bookingdokter.app.utils.DateTimeUtils;
import com.bookingdokter.app.utils.SessionManager;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTodayBookings, tvPendingBookings, tvActiveDoctors, tvActiveSpecialties, tvBadgePendingMenu, tvSubtitle;
    private LinearLayout cardManageBookings, cardManageDoctors, cardManageSpecialties;
    private Button btnLogout;

    private SessionManager sessionManager;
    private AppointmentRepository appointmentRepository;
    private DoctorRepository doctorRepository;
    private SpecialtyRepository specialtyRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);

        appointmentRepository = new AppointmentRepository(this);
        doctorRepository = new DoctorRepository(this);
        specialtyRepository = new SpecialtyRepository(this);

        tvSubtitle = findViewById(R.id.tvAdminSubtitle);
        tvTodayBookings = findViewById(R.id.tvTodayBookingsCount);
        tvPendingBookings = findViewById(R.id.tvPendingBookingsCount);
        tvActiveDoctors = findViewById(R.id.tvActiveDoctorsCount);
        tvActiveSpecialties = findViewById(R.id.tvActiveSpecialtiesCount);
        tvBadgePendingMenu = findViewById(R.id.tvBadgePendingMenu);

        cardManageBookings = findViewById(R.id.cardManageBookings);
        cardManageDoctors = findViewById(R.id.cardManageDoctors);
        cardManageSpecialties = findViewById(R.id.cardManageSpecialties);
        btnLogout = findViewById(R.id.btnAdminLogout);

        tvSubtitle.setText(sessionManager.getFullName() + " • " + DateTimeUtils.formatDisplayDate(DateTimeUtils.getTodayDate()));

        cardManageBookings.setOnClickListener(v ->
                startActivity(new Intent(this, IncomingBookingActivity.class)));

        cardManageDoctors.setOnClickListener(v ->
                startActivity(new Intent(this, ManageDoctorActivity.class)));

        cardManageSpecialties.setOnClickListener(v ->
                startActivity(new Intent(this, ManageSpecialtyActivity.class)));

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            redirectToLogin();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn() && "ADMIN".equals(sessionManager.getRole())) {
            refreshDashboardStats();
        }
    }

    private void refreshDashboardStats() {
        int todayCount = appointmentRepository.getTodayBookingCount();
        int pendingCount = appointmentRepository.getPendingBookingCount();
        int doctorCount = doctorRepository.getActiveDoctorCount();
        int specialtyCount = specialtyRepository.getActiveSpecialtyCount();

        tvTodayBookings.setText(String.valueOf(todayCount));
        tvPendingBookings.setText(String.valueOf(pendingCount));
        tvBadgePendingMenu.setText(String.valueOf(pendingCount));
        tvActiveDoctors.setText(String.valueOf(doctorCount));
        tvActiveSpecialties.setText(String.valueOf(specialtyCount));
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}