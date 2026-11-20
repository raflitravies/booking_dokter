package com.bookingdokter.app.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bookingdokter.app.R;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.models.DoctorSchedule;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.ScheduleRepository;
import com.bookingdokter.app.utils.DateTimeUtils;
import com.bookingdokter.app.utils.SessionManager;
import com.bookingdokter.app.utils.ValidationUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {

    private TextView btnBack, tvDocName, tvDocSpecClinic, tvDocFee;
    private TextView tvNoDates, tvNoSlots, btnInPerson, btnOnline, tvPainDisplay;
    private LinearLayout layoutDates, layoutSlots;
    private EditText etPatientName, etCustomSymptoms;
    private CheckBox cbFever, cbCough, cbHeadache;
    private SeekBar seekBarPain;
    private Button btnProceedSummary;

    private SessionManager sessionManager;
    private DoctorRepository doctorRepository;
    private ScheduleRepository scheduleRepository;

    private Doctor doctor;
    private String selectedDate = null;
    private String selectedTime = null;
    private int selectedScheduleId = -1;
    private String selectedVisitType = "IN_PERSON";
    private int selectedPainLevel = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"PATIENT".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_booking);

        int doctorId = getIntent().getIntExtra("doctor_id", -1);
        doctorRepository = new DoctorRepository(this);
        scheduleRepository = new ScheduleRepository(this);

        doctor = doctorRepository.getDoctorById(doctorId);
        if (doctor == null || doctor.getIsActive() != 1) {
            Toast.makeText(this, "Doctor is not available.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnBack = findViewById(R.id.btnBackBooking);
        tvDocName = findViewById(R.id.tvBookingDocName);
        tvDocSpecClinic = findViewById(R.id.tvBookingDocSpecClinic);
        tvDocFee = findViewById(R.id.tvBookingDocFee);
        tvNoDates = findViewById(R.id.tvNoDatesAvailable);
        tvNoSlots = findViewById(R.id.tvNoSlotsAvailable);
        layoutDates = findViewById(R.id.layoutAvailableDates);
        layoutSlots = findViewById(R.id.layoutAvailableSlots);
        etPatientName = findViewById(R.id.etBookingPatientName);
        btnInPerson = findViewById(R.id.btnVisitInPerson);
        btnOnline = findViewById(R.id.btnVisitOnline);
        cbFever = findViewById(R.id.cbSymptomFever);
        cbCough = findViewById(R.id.cbSymptomCough);
        cbHeadache = findViewById(R.id.cbSymptomHeadache);
        etCustomSymptoms = findViewById(R.id.etCustomSymptoms);
        tvPainDisplay = findViewById(R.id.tvPainLevelDisplay);
        seekBarPain = findViewById(R.id.seekBarPainLevel);
        btnProceedSummary = findViewById(R.id.btnProceedSummary);

        tvDocName.setText(doctor.getDoctorName());
        tvDocSpecClinic.setText(doctor.getSpecialtyName() + " • " + doctor.getClinicName());
        tvDocFee.setText("Consultation Fee: " + DateTimeUtils.formatCurrency(doctor.getConsultationFee()));
        etPatientName.setText(sessionManager.getFullName());

        btnBack.setOnClickListener(v -> finish());
        btnInPerson.setOnClickListener(v -> selectVisitType("IN_PERSON"));
        btnOnline.setOnClickListener(v -> selectVisitType("ONLINE"));

        seekBarPain.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedPainLevel = progress + 1;
                updatePainLabel(selectedPainLevel);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnProceedSummary.setOnClickListener(v -> proceedToSummary());

        loadAvailableDates();
    }

    private void loadAvailableDates() {
        List<String> dates = scheduleRepository.getAvailableDatesForDoctor(doctor.getDoctorId());
        if (dates.isEmpty()) {
            tvNoDates.setVisibility(View.VISIBLE);
            return;
        }
        tvNoDates.setVisibility(View.GONE);
        selectedDate = dates.get(0);
        renderDateChips(dates);
        loadSlotsForDate(selectedDate);
    }

    private void renderDateChips(List<String> dates) {
        layoutDates.removeAllViews();
        for (String date : dates) {
            TextView chip = new TextView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    110
            );
            params.setMarginEnd(18);
            chip.setLayoutParams(params);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(32, 0, 32, 0);
            chip.setText(DateTimeUtils.formatDisplayDate(date));
            chip.setTextSize(12f);

            if (date.equals(selectedDate)) {
                chip.setBackgroundResource(R.drawable.bg_button_primary);
                chip.setTextColor(ContextCompat.getColor(this, R.color.white));
                chip.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                chip.setBackgroundResource(R.drawable.bg_card_white);
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }

            chip.setOnClickListener(v -> {
                selectedDate = date;
                selectedTime = null;
                selectedScheduleId = -1;
                renderDateChips(dates);
                loadSlotsForDate(date);
            });
            layoutDates.addView(chip);
        }
    }

    private void loadSlotsForDate(String date) {
        List<DoctorSchedule> schedules = scheduleRepository.getSchedulesByDoctorAndDate(doctor.getDoctorId(), date);
        Map<String, Integer> slotToScheduleId = new LinkedHashMap<>();

        for (DoctorSchedule schedule : schedules) {
            List<String> freeSlots = scheduleRepository.getAvailableSlots(schedule);
            for (String slot : freeSlots) {
                if (!slotToScheduleId.containsKey(slot)) {
                    slotToScheduleId.put(slot, schedule.getScheduleId());
                }
            }
        }

        if (slotToScheduleId.isEmpty()) {
            layoutSlots.removeAllViews();
            tvNoSlots.setVisibility(View.VISIBLE);
            return;
        }

        tvNoSlots.setVisibility(View.GONE);
        if (selectedTime == null || !slotToScheduleId.containsKey(selectedTime)) {
            Map.Entry<String, Integer> firstEntry = slotToScheduleId.entrySet().iterator().next();
            selectedTime = firstEntry.getKey();
            selectedScheduleId = firstEntry.getValue();
        }
        renderSlotChips(slotToScheduleId);
    }

    private void renderSlotChips(Map<String, Integer> slotToScheduleId) {
        layoutSlots.removeAllViews();
        for (Map.Entry<String, Integer> entry : slotToScheduleId.entrySet()) {
            String time = entry.getKey();
            int scheduleId = entry.getValue();

            TextView chip = new TextView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    96
            );
            params.setMarginEnd(16);
            chip.setLayoutParams(params);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(34, 0, 34, 0);
            chip.setText(time);
            chip.setTextSize(13f);

            if (time.equals(selectedTime)) {
                chip.setBackgroundResource(R.drawable.bg_button_primary);
                chip.setTextColor(ContextCompat.getColor(this, R.color.white));
                chip.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                chip.setBackgroundResource(R.drawable.bg_card_white);
                chip.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }

            chip.setOnClickListener(v -> {
                selectedTime = time;
                selectedScheduleId = scheduleId;
                renderSlotChips(slotToScheduleId);
            });
            layoutSlots.addView(chip);
        }
    }

    private void selectVisitType(String type) {
        selectedVisitType = type;
        if ("IN_PERSON".equals(type)) {
            btnInPerson.setBackgroundResource(R.drawable.bg_button_primary);
            btnInPerson.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnInPerson.setTypeface(null, android.graphics.Typeface.BOLD);

            btnOnline.setBackgroundResource(R.drawable.bg_card_white);
            btnOnline.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            btnOnline.setTypeface(null, android.graphics.Typeface.NORMAL);
        } else {
            btnOnline.setBackgroundResource(R.drawable.bg_button_primary);
            btnOnline.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnOnline.setTypeface(null, android.graphics.Typeface.BOLD);

            btnInPerson.setBackgroundResource(R.drawable.bg_card_white);
            btnInPerson.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            btnInPerson.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void updatePainLabel(int pain) {
        if (pain <= 3) {
            tvPainDisplay.setText(pain + " / 10 (Low)");
            tvPainDisplay.setBackgroundResource(R.drawable.bg_badge_green);
            tvPainDisplay.setTextColor(ContextCompat.getColor(this, R.color.status_confirmed_text));
        } else if (pain <= 7) {
            tvPainDisplay.setText(pain + " / 10 (Moderate)");
            tvPainDisplay.setBackgroundResource(R.drawable.bg_badge_yellow);
            tvPainDisplay.setTextColor(ContextCompat.getColor(this, R.color.status_pending_text));
        } else {
            tvPainDisplay.setText(pain + " / 10 (High)");
            tvPainDisplay.setBackgroundResource(R.drawable.bg_badge_red);
            tvPainDisplay.setTextColor(ContextCompat.getColor(this, R.color.status_cancelled_text));
        }
    }

    private void proceedToSummary() {
        String patientName = etPatientName.getText().toString().trim();
        if (selectedDate == null || selectedTime == null || selectedScheduleId <= 0) {
            Toast.makeText(this, "Please select an available date and time slot.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ValidationUtils.isNotEmpty(patientName)) {
            etPatientName.setError("Patient name is required");
            etPatientName.requestFocus();
            return;
        }

        ArrayList<String> symptoms = new ArrayList<>();
        if (cbFever.isChecked()) symptoms.add("Fever");
        if (cbCough.isChecked()) symptoms.add("Cough");
        if (cbHeadache.isChecked()) symptoms.add("Headache");

        String customText = etCustomSymptoms.getText().toString().trim();
        if (!customText.isEmpty()) {
            symptoms.add(customText);
        }

        Intent intent = new Intent(this, BookingSummaryActivity.class);
        intent.putExtra("doctor_id", doctor.getDoctorId());
        intent.putExtra("schedule_id", selectedScheduleId);
        intent.putExtra("patient_name", patientName);
        intent.putExtra("appointment_date", selectedDate);
        intent.putExtra("appointment_time", selectedTime);
        intent.putExtra("visit_type", selectedVisitType);
        intent.putExtra("pain_level", selectedPainLevel);
        intent.putStringArrayListExtra("symptoms", symptoms);
        startActivity(intent);
    }
}