package com.bookingdokter.app.activities.patient;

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

public class BookingHistoryActivity extends AppCompatActivity {

    private TextView btnBack, tvEmpty;
    private TextView tabAll, tabPending, tabConfirmed, tabCancelled;
    private RecyclerView rvHistory;

    private SessionManager sessionManager;
    private AppointmentRepository appointmentRepository;
    private AppointmentAdapter adapter;
    private String currentFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"PATIENT".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_booking_history);

        appointmentRepository = new AppointmentRepository(this);
        btnBack = findViewById(R.id.btnBackHistory);
        tvEmpty = findViewById(R.id.tvEmptyHistory);
        tabAll = findViewById(R.id.tabHistoryAll);
        tabPending = findViewById(R.id.tabHistoryPending);
        tabConfirmed = findViewById(R.id.tabHistoryConfirmed);
        tabCancelled = findViewById(R.id.tabHistoryCancelled);
        rvHistory = findViewById(R.id.rvBookingHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AppointmentAdapter(
                appointmentRepository.getAppointmentsByPatient(sessionManager.getUserId(), currentFilter),
                false,
                new AppointmentAdapter.OnAppointmentActionListener() {
                    @Override
                    public void onConfirm(Appointment appointment) {
                    }

                    @Override
                    public void onReject(Appointment appointment) {
                    }

                    @Override
                    public void onCancelByPatient(Appointment appointment) {
                        showCancelDialog(appointment);
                    }
                }
        );
        rvHistory.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        tabAll.setOnClickListener(v -> selectTab("ALL", tabAll));
        tabPending.setOnClickListener(v -> selectTab("PENDING", tabPending));
        tabConfirmed.setOnClickListener(v -> selectTab("CONFIRMED", tabConfirmed));
        tabCancelled.setOnClickListener(v -> selectTab("CANCELLED", tabCancelled));

        loadHistory();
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
        loadHistory();
    }

    private void loadHistory() {
        List<Appointment> list = appointmentRepository.getAppointmentsByPatient(sessionManager.getUserId(), currentFilter);
        adapter.updateData(list);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showCancelDialog(Appointment appointment) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel Appointment")
                .setMessage("Are you sure you want to cancel your booking with " + appointment.getDoctorName() + "?")
                .setPositiveButton("Yes, Cancel", (dialog, which) -> {
                    if (appointmentRepository.cancelAppointmentByPatient(appointment.getAppointmentId(), sessionManager.getUserId())) {
                        Toast.makeText(this, "Appointment cancelled.", Toast.LENGTH_SHORT).show();
                        loadHistory();
                    } else {
                        Toast.makeText(this, "Unable to cancel this appointment.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}