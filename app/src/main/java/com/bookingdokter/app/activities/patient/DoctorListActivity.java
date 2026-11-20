package com.bookingdokter.app.activities.patient;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.adapters.DoctorAdapter;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.models.Specialty;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.SpecialtyRepository;
import com.bookingdokter.app.utils.PatientNavHelper;
import com.bookingdokter.app.utils.SessionManager;
import java.util.List;

public class DoctorListActivity extends AppCompatActivity {

    private TextView tvEmpty, tvDoctorCountBadge;
    private EditText etSearch;
    private LinearLayout layoutFilterTabs;
    private RecyclerView rvDoctors;

    private DoctorRepository doctorRepository;
    private SpecialtyRepository specialtyRepository;
    private DoctorAdapter adapter;

    private Integer selectedSpecialtyId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"PATIENT".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_doctor_list);
        PatientNavHelper.setupBottomNav(this, "DOCTORS");

        int incomingSpecId = getIntent().getIntExtra("specialty_id", -1);
        if (incomingSpecId > 0) {
            selectedSpecialtyId = incomingSpecId;
        }

        doctorRepository = new DoctorRepository(this);
        specialtyRepository = new SpecialtyRepository(this);

        tvEmpty = findViewById(R.id.tvEmptyDoctorList);
        tvDoctorCountBadge = findViewById(R.id.tvDoctorCountBadge);
        etSearch = findViewById(R.id.etSearchDoctorPatient);
        layoutFilterTabs = findViewById(R.id.layoutSpecialtyFilterTabs);
        rvDoctors = findViewById(R.id.rvDoctorListPatient);

        rvDoctors.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DoctorAdapter(
                doctorRepository.getDoctors(true, selectedSpecialtyId, ""),
                false,
                new DoctorAdapter.OnDoctorActionListener() {
                    @Override
                    public void onBookClick(Doctor doctor) {
                        Intent intent = new Intent(DoctorListActivity.this, BookingActivity.class);
                        intent.putExtra("doctor_id", doctor.getDoctorId());
                        startActivity(intent);
                    }

                    @Override
                    public void onEditClick(Doctor doctor) {
                    }

                    @Override
                    public void onScheduleClick(Doctor doctor) {
                    }
                }
        );
        rvDoctors.setAdapter(adapter);

        renderFilterTabs();
        refreshDoctorList();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshDoctorList();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int incomingSpecId = intent.getIntExtra("specialty_id", -1);
        selectedSpecialtyId = incomingSpecId > 0 ? incomingSpecId : null;
        renderFilterTabs();
        refreshDoctorList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        PatientNavHelper.setupBottomNav(this, "DOCTORS");
    }

    private void renderFilterTabs() {
        layoutFilterTabs.removeAllViews();
        addFilterTab(null, "All");

        List<Specialty> specialties = specialtyRepository.getAllSpecialties(true);
        for (Specialty spec : specialties) {
            addFilterTab(spec.getSpecialtyId(), spec.getSpecialtyName());
        }
    }

    private void addFilterTab(Integer specialtyId, String label) {
        TextView tab = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                88
        );
        params.setMarginEnd(16);
        tab.setLayoutParams(params);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(38, 0, 38, 0);
        tab.setText(label);
        tab.setTextSize(12f);

        boolean isSelected = (specialtyId == null && selectedSpecialtyId == null) ||
                (specialtyId != null && specialtyId.equals(selectedSpecialtyId));

        if (isSelected) {
            tab.setBackgroundResource(R.drawable.bg_pill_navy);
            tab.setTextColor(ContextCompat.getColor(this, R.color.white));
            tab.setTypeface(null, Typeface.BOLD);
        } else {
            tab.setBackgroundResource(R.drawable.bg_pill_blue_light);
            tab.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
        }

        tab.setOnClickListener(v -> {
            selectedSpecialtyId = specialtyId;
            renderFilterTabs();
            refreshDoctorList();
        });
        layoutFilterTabs.addView(tab);
    }

    private void refreshDoctorList() {
        List<Doctor> list = doctorRepository.getDoctors(true, selectedSpecialtyId, etSearch.getText().toString());
        adapter.updateData(list);
        tvDoctorCountBadge.setText(String.valueOf(list.size()));
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}