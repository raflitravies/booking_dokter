package com.bookingdokter.app.activities.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.adapters.AppointmentAdapter;
import com.bookingdokter.app.models.Appointment;
import com.bookingdokter.app.repositories.AppointmentRepository;
import com.bookingdokter.app.utils.SessionManager;
import java.util.List;

public class IncomingBookingActivity extends AppCompatActivity {

    private RecyclerView rvBookings;
    private TextView tvEmpty, btnBack;
    private TextView tabAll, tabPending, tabConfirmed, tabCancelled;

    private AppointmentRepository appointmentRepository;
    private AppointmentAdapter adapter;
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_incoming_booking);

        appointmentRepository = new AppointmentRepository(this);
        rvBookings = findViewById(R.id.rvIncomingBookings);
        tvEmpty = findViewById(R.id.tvEmptyIncoming);
        btnBack = findViewById(R.id.btnBackIncoming);

        tabAll = findViewById(R.id.tabAllBookings);
        tabPending = findViewById(R.id.tabPendingBookings);
        tabConfirmed = findViewById(R.id.tabConfirmedBookings);
        tabCancelled = findViewById(R.id.tabCancelledBookings);

        rvBookings.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AppointmentAdapter(
                appointmentRepository.getAllAppointmentsForAdmin(currentFilter),
                true,
                new AppointmentAdapter.OnAppointmentActionListener() {
                    @Override
                    public void onConfirm(Appointment appointment) {
                        confirmBookingDialog(appointment);
                    }

                    @Override
                    public void onReject(Appointment appointment) {
                        rejectBookingDialog(appointment);
                    }

                    @Override
                    public void onCancelByPatient(Appointment appointment) {
                    }
                }
        );
        rvBookings.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        tabAll.setOnClickListener(v -> selectTab("ALL", tabAll));
        tabPending.setOnClickListener(v -> selectTab("PENDING", tabPending));
        tabConfirmed.setOnClickListener(v -> selectTab("CONFIRMED", tabConfirmed));
        tabCancelled.setOnClickListener(v -> selectTab("CANCELLED", tabCancelled));

        loadBookings();
    }

    private void selectTab(String filter, TextView selectedTab) {
        currentFilter = filter;
        TextView[] tabs = {tabAll, tabPending, tabConfirmed, tabCancelled};
        for (TextView tab : tabs) {
            tab.setBackgroundResource(R.drawable.bg_card_white);
            tab.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }
        selectedTab.setBackgroundResource(R.drawable.bg_button_primary);
        selectedTab.setTextColor(ContextCompat.getColor(this, R.color.white));
        loadBookings();
    }

    private void loadBookings() {
        List<Appointment> list = appointmentRepository.getAllAppointmentsForAdmin(currentFilter);
        adapter.updateData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmBookingDialog(Appointment appointment) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Appointment")
                .setMessage("Approve booking for " + appointment.getPatientName() + "?")
                .setPositiveButton("Confirm", (dialog, which) -> {
                    if (appointmentRepository.confirmAppointment(appointment.getAppointmentId())) {
                        Toast.makeText(this, "Appointment confirmed & notification sent.", Toast.LENGTH_SHORT).show();
                        loadBookings();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void rejectBookingDialog(Appointment appointment) {
        new AlertDialog.Builder(this)
                .setTitle("Reject Appointment")
                .setMessage("Reject booking for " + appointment.getPatientName() + "? The slot will become available again.")
                .setPositiveButton("Reject", (dialog, which) -> {
                    if (appointmentRepository.rejectAppointment(appointment.getAppointmentId())) {
                        Toast.makeText(this, "Appointment rejected.", Toast.LENGTH_SHORT).show();
                        loadBookings();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}