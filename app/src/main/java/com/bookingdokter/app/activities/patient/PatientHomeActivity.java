package com.bookingdokter.app.activities.patient;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bookingdokter.app.R;
import com.bookingdokter.app.activities.auth.LoginActivity;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.models.DoctorSchedule;
import com.bookingdokter.app.models.Specialty;
import com.bookingdokter.app.repositories.AppointmentRepository;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.ScheduleRepository;
import com.bookingdokter.app.repositories.SpecialtyRepository;
import com.bookingdokter.app.utils.DateTimeUtils;
import com.bookingdokter.app.utils.PatientNavHelper;
import com.bookingdokter.app.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PatientHomeActivity extends AppCompatActivity {

    private TextView tvPatientInitial, tvSearchTrigger, tvSeeAllDoctors, tvMonthYear, tvEmptySchedule;
    private ImageView ivNotificationBell;
    private GridLayout gridCategories;
    private LinearLayout layoutDaySelector, layoutScheduleCards, bannerOnline;

    private SessionManager sessionManager;
    private SpecialtyRepository specialtyRepository;
    private DoctorRepository doctorRepository;
    private ScheduleRepository scheduleRepository;
    private AppointmentRepository appointmentRepository;

    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"PATIENT".equals(sessionManager.getRole())) {
            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_patient_home);
        PatientNavHelper.setupBottomNav(this, "HOME");

        specialtyRepository = new SpecialtyRepository(this);
        doctorRepository = new DoctorRepository(this);
        scheduleRepository = new ScheduleRepository(this);
        appointmentRepository = new AppointmentRepository(this);

        tvPatientInitial = findViewById(R.id.tvPatientInitial);
        tvSearchTrigger = findViewById(R.id.tvHomeSearchTrigger);
        tvSeeAllDoctors = findViewById(R.id.tvSeeAllDoctors);
        tvMonthYear = findViewById(R.id.tvCurrentMonthYear);
        tvEmptySchedule = findViewById(R.id.tvEmptyScheduleDay);
        ivNotificationBell = findViewById(R.id.ivHomeNotificationBell);
        gridCategories = findViewById(R.id.gridHomeCategories);
        layoutDaySelector = findViewById(R.id.layoutHomeDaySelector);
        layoutScheduleCards = findViewById(R.id.layoutHomeScheduleCards);
        bannerOnline = findViewById(R.id.bannerOnlineConsultation);

        String fullName = sessionManager.getFullName();
        if (fullName != null && !fullName.isEmpty()) {
            tvPatientInitial.setText(String.valueOf(fullName.charAt(0)).toUpperCase());
        }

        selectedDate = DateTimeUtils.getTodayDate();
        tvMonthYear.setText(new SimpleDateFormat("MMMM yyyy", Locale.US).format(Calendar.getInstance().getTime()));

        tvSearchTrigger.setOnClickListener(v -> openDoctorList(null));
        tvSeeAllDoctors.setOnClickListener(v -> openDoctorList(null));
        bannerOnline.setOnClickListener(v -> openDoctorList(null));

        ivNotificationBell.setOnClickListener(v -> {
            List<String> unread = appointmentRepository.getUnreadNotifications(sessionManager.getUserId());
            if (unread.isEmpty()) {
                Toast.makeText(this, "No new booking notifications.", Toast.LENGTH_SHORT).show();
            } else {
                showNotificationDialog(unread);
            }
        });

        renderCategoryGrid();
        renderDaySelector();
        renderDailySchedules(selectedDate);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager.isLoggedIn() && "PATIENT".equals(sessionManager.getRole())) {
            PatientNavHelper.setupBottomNav(this, "HOME");
            List<String> unread = appointmentRepository.getUnreadNotifications(sessionManager.getUserId());
            if (!unread.isEmpty()) {
                showNotificationDialog(unread);
            }
            renderDailySchedules(selectedDate);
        }
    }

    private void showNotificationDialog(List<String> messages) {
        new AlertDialog.Builder(this)
                .setTitle("Booking Status Update")
                .setMessage(TextUtils.join("\n\n", messages))
                .setPositiveButton("OK", null)
                .show();
    }

    private void renderCategoryGrid() {
        gridCategories.removeAllViews();
        List<Specialty> specialties = specialtyRepository.getAllSpecialties(true);
        int limit = Math.min(specialties.size(), 6);

        for (int i = 0; i < limit; i++) {
            Specialty spec = specialties.get(i);

            LinearLayout item = new LinearLayout(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 18);
            item.setLayoutParams(params);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);

            FrameLayout circle = new FrameLayout(this);
            LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(150, 150);
            circle.setLayoutParams(circleParams);
            circle.setBackgroundResource(R.drawable.bg_circle_navy);

            ImageView icon = new ImageView(this);
            FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(68, 68, Gravity.CENTER);
            icon.setLayoutParams(iconParams);
            icon.setImageResource(getCategoryIcon(spec.getSpecialtyName()));
            icon.setColorFilter(ContextCompat.getColor(this, R.color.white));
            circle.addView(icon);

            TextView label = new TextView(this);
            label.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            label.setPadding(0, 12, 0, 0);
            label.setText(formatCategoryTitle(spec.getSpecialtyName()));
            label.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            label.setTextSize(12f);
            label.setTypeface(null, Typeface.BOLD);

            item.addView(circle);
            item.addView(label);
            item.setOnClickListener(v -> openDoctorList(spec.getSpecialtyId()));

            gridCategories.addView(item);
        }
    }

    private int getCategoryIcon(String code) {
        if (code == null) return android.R.drawable.ic_menu_help;
        switch (code.toUpperCase()) {
            case "GIGI":
                return android.R.drawable.ic_menu_edit;
            case "JANTUNG":
                return android.R.drawable.btn_star_big_on;
            case "MATA":
                return android.R.drawable.ic_menu_view;
            case "ANAK":
                return android.R.drawable.ic_menu_myplaces;
            case "SARAF":
                return android.R.drawable.ic_menu_manage;
            default:
                return android.R.drawable.ic_input_add;
        }
    }

    private String formatCategoryTitle(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        return raw.substring(0, 1).toUpperCase() + raw.substring(1).toLowerCase();
    }

    private void renderDaySelector() {
        layoutDaySelector.removeAllViews();
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat dayNameFormat = new SimpleDateFormat("EEE", Locale.US);
        SimpleDateFormat dayNumFormat = new SimpleDateFormat("dd", Locale.US);

        for (int offset = 0; offset < 7; offset++) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, offset);
            String dateStr = dbFormat.format(cal.getTime());
            String dayName = dayNameFormat.format(cal.getTime());
            String dayNum = dayNumFormat.format(cal.getTime());

            LinearLayout dayBox = new LinearLayout(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(145, 175);
            params.setMarginEnd(22);
            dayBox.setLayoutParams(params);
            dayBox.setOrientation(LinearLayout.VERTICAL);
            dayBox.setGravity(Gravity.CENTER);

            TextView tvDayName = new TextView(this);
            tvDayName.setText(dayName);
            tvDayName.setTextSize(12f);

            TextView tvDayNum = new TextView(this);
            tvDayNum.setText(dayNum);
            tvDayNum.setTextSize(17f);
            tvDayNum.setTypeface(null, Typeface.BOLD);

            boolean isSelected = dateStr.equals(selectedDate);
            if (isSelected) {
                dayBox.setBackgroundResource(R.drawable.bg_banner_navy);
                tvDayName.setTextColor(ContextCompat.getColor(this, R.color.primary_blue_light));
                tvDayNum.setTextColor(ContextCompat.getColor(this, R.color.white));
            } else {
                dayBox.setBackgroundResource(R.drawable.bg_card_white);
                tvDayName.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                tvDayNum.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            }

            dayBox.addView(tvDayName);
            dayBox.addView(tvDayNum);
            dayBox.setOnClickListener(v -> {
                selectedDate = dateStr;
                renderDaySelector();
                renderDailySchedules(selectedDate);
            });

            layoutDaySelector.addView(dayBox);
        }
    }

    private void renderDailySchedules(String dateStr) {
        layoutScheduleCards.removeAllViews();
        List<DoctorSchedule> dailySchedules = scheduleRepository.getSchedulesByDate(dateStr);

        Map<Integer, List<DoctorSchedule>> groupedByDoctor = new LinkedHashMap<>();
        for (DoctorSchedule sch : dailySchedules) {
            groupedByDoctor.computeIfAbsent(sch.getDoctorId(), k -> new ArrayList<>()).add(sch);
        }

        int renderedCount = 0;
        for (Map.Entry<Integer, List<DoctorSchedule>> entry : groupedByDoctor.entrySet()) {
            Doctor doc = doctorRepository.getDoctorById(entry.getKey());
            if (doc == null || doc.getIsActive() != 1) continue;

            View card = getLayoutInflater().inflate(R.layout.item_home_schedule_card, layoutScheduleCards, false);
            TextView tvName = card.findViewById(R.id.tvHomeCardDocName);
            TextView tvRating = card.findViewById(R.id.tvHomeCardDocRating);
            TextView tvSpec = card.findViewById(R.id.tvHomeCardDocSpec);
            TextView tvClinic = card.findViewById(R.id.tvHomeCardDocClinic);
            TextView tvFee = card.findViewById(R.id.tvHomeCardDocFee);
            LinearLayout layoutPills = card.findViewById(R.id.layoutHomeSessionPills);
            Button btnBook = card.findViewById(R.id.btnHomeCardBook);

            tvName.setText(doc.getDoctorName());
            tvRating.setText("★ " + doc.getRating());
            tvSpec.setText(doc.getSpecialtyName() + " Specialist");
            tvClinic.setText(doc.getClinicName());
            tvFee.setText(DateTimeUtils.formatCurrency(doc.getConsultationFee()));

            List<DoctorSchedule> sessions = entry.getValue();
            for (int i = 0; i < sessions.size(); i++) {
                DoctorSchedule s = sessions.get(i);
                TextView pill = new TextView(this);
                LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                );
                if (i < sessions.size() - 1) pillParams.setMarginEnd(14);
                pill.setLayoutParams(pillParams);
                pill.setGravity(Gravity.CENTER);
                pill.setPadding(16, 20, 16, 20);
                pill.setText(s.getStartTime() + " - " + s.getEndTime());
                pill.setTextSize(12f);
                pill.setTypeface(null, Typeface.BOLD);

                if (i == 0) {
                    pill.setBackgroundResource(R.drawable.bg_pill_navy);
                    pill.setTextColor(ContextCompat.getColor(this, R.color.white));
                } else {
                    pill.setBackgroundResource(R.drawable.bg_pill_blue_light);
                    pill.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
                }
                layoutPills.addView(pill);
            }

            btnBook.setOnClickListener(v -> {
                Intent intent = new Intent(this, BookingActivity.class);
                intent.putExtra("doctor_id", doc.getDoctorId());
                startActivity(intent);
            });

            layoutScheduleCards.addView(card);
            renderedCount++;
            if (renderedCount >= 4) break;
        }

        tvEmptySchedule.setVisibility(renderedCount == 0 ? View.VISIBLE : View.GONE);
    }

    private void openDoctorList(Integer specialtyId) {
        Intent intent = new Intent(this, DoctorListActivity.class);
        if (specialtyId != null) {
            intent.putExtra("specialty_id", specialtyId);
        }
        startActivity(intent);
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}