package com.bookingdokter.app.activities.admin;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.adapters.ScheduleAdapter;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.models.DoctorSchedule;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.ScheduleRepository;
import com.bookingdokter.app.utils.DateTimeUtils;
import com.bookingdokter.app.utils.SessionManager;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleFormActivity extends AppCompatActivity {

    private TextView btnBack, tvDoctorName, tvPickDate, tvPickStart, tvPickEnd;
    private EditText etSlotDuration;
    private Button btnSaveSchedule;
    private RecyclerView rvSchedules;

    private DoctorRepository doctorRepository;
    private ScheduleRepository scheduleRepository;
    private ScheduleAdapter adapter;

    private int doctorId;
    private String selectedDate = DateTimeUtils.getTodayDate();
    private String selectedStartTime = "09:00";
    private String selectedEndTime = "12:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_schedule_form);

        doctorId = getIntent().getIntExtra("doctor_id", -1);
        if (doctorId <= 0) {
            finish();
            return;
        }

        doctorRepository = new DoctorRepository(this);
        scheduleRepository = new ScheduleRepository(this);

        btnBack = findViewById(R.id.btnBackScheduleForm);
        tvDoctorName = findViewById(R.id.tvScheduleDoctorName);
        tvPickDate = findViewById(R.id.tvPickPracticeDate);
        tvPickStart = findViewById(R.id.tvPickStartTime);
        tvPickEnd = findViewById(R.id.tvPickEndTime);
        etSlotDuration = findViewById(R.id.etSlotDuration);
        btnSaveSchedule = findViewById(R.id.btnAddScheduleSession);
        rvSchedules = findViewById(R.id.rvDoctorSchedules);

        Doctor doctor = doctorRepository.getDoctorById(doctorId);
        if (doctor != null) {
            tvDoctorName.setText(doctor.getDoctorName());
        }

        tvPickDate.setText("Date: " + selectedDate);
        tvPickStart.setText("Start: " + selectedStartTime);
        tvPickEnd.setText("End: " + selectedEndTime);

        rvSchedules.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ScheduleAdapter(
                scheduleRepository.getSchedulesByDoctor(doctorId, false),
                schedule -> {
                    int nextStatus = schedule.getIsActive() == 1 ? 0 : 1;
                    String result = scheduleRepository.toggleScheduleStatus(schedule.getScheduleId(), nextStatus);
                    if ("SUCCESS".equals(result)) {
                        Toast.makeText(this, "Schedule status updated.", Toast.LENGTH_SHORT).show();
                        adapter.updateData(scheduleRepository.getSchedulesByDoctor(doctorId, false));
                    } else {
                        Toast.makeText(this, result, Toast.LENGTH_LONG).show();
                    }
                }
        );
        rvSchedules.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        tvPickDate.setOnClickListener(v -> showDatePicker());
        tvPickStart.setOnClickListener(v -> showTimePicker(true));
        tvPickEnd.setOnClickListener(v -> showTimePicker(false));
        btnSaveSchedule.setOnClickListener(v -> handleSaveSchedule());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            tvPickDate.setText("Date: " + selectedDate);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void showTimePicker(boolean isStart) {
        int defaultHour = isStart ? 9 : 12;
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String formatted = String.format(Locale.US, "%02d:%02d", hourOfDay, minute);
            if (isStart) {
                selectedStartTime = formatted;
                tvPickStart.setText("Start: " + selectedStartTime);
            } else {
                selectedEndTime = formatted;
                tvPickEnd.setText("End: " + selectedEndTime);
            }
        }, defaultHour, 0, true).show();
    }

    private void handleSaveSchedule() {
        String durationStr = etSlotDuration.getText().toString().trim();
        int duration = 0;
        try {
            duration = Integer.parseInt(durationStr);
        } catch (NumberFormatException ignored) {
        }

        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setDoctorId(doctorId);
        schedule.setPracticeDate(selectedDate);
        schedule.setStartTime(selectedStartTime);
        schedule.setEndTime(selectedEndTime);
        schedule.setSlotDuration(duration);
        schedule.setIsActive(1);

        String result = scheduleRepository.saveSchedule(schedule);
        if ("SUCCESS".equals(result)) {
            Toast.makeText(this, "Practice schedule saved.", Toast.LENGTH_SHORT).show();
            adapter.updateData(scheduleRepository.getSchedulesByDoctor(doctorId, false));
        } else {
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
        }
    }
}