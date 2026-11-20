package com.bookingdokter.app.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.adapters.DoctorAdapter;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.utils.SessionManager;

public class ManageDoctorActivity extends AppCompatActivity {

    private RecyclerView rvDoctors;
    private EditText etSearch;
    private Button btnAddDoctor;
    private TextView btnBack;

    private DoctorRepository doctorRepository;
    private DoctorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_doctor);

        doctorRepository = new DoctorRepository(this);
        rvDoctors = findViewById(R.id.rvManageDoctors);
        etSearch = findViewById(R.id.etSearchAdminDoctor);
        btnAddDoctor = findViewById(R.id.btnAddNewDoctor);
        btnBack = findViewById(R.id.btnBackManageDoctor);

        rvDoctors.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DoctorAdapter(
                doctorRepository.getDoctors(false, null, ""),
                true,
                new DoctorAdapter.OnDoctorActionListener() {
                    @Override
                    public void onBookClick(Doctor doctor) {
                    }

                    @Override
                    public void onEditClick(Doctor doctor) {
                        Intent intent = new Intent(ManageDoctorActivity.this, DoctorFormActivity.class);
                        intent.putExtra("doctor_id", doctor.getDoctorId());
                        startActivity(intent);
                    }

                    @Override
                    public void onScheduleClick(Doctor doctor) {
                        Intent intent = new Intent(ManageDoctorActivity.this, ScheduleFormActivity.class);
                        intent.putExtra("doctor_id", doctor.getDoctorId());
                        startActivity(intent);
                    }
                }
        );
        rvDoctors.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnAddDoctor.setOnClickListener(v -> startActivity(new Intent(this, DoctorFormActivity.class)));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.updateData(doctorRepository.getDoctors(false, null, s.toString()));
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (doctorRepository != null && adapter != null) {
            adapter.updateData(doctorRepository.getDoctors(false, null, etSearch.getText().toString()));
        }
    }
}