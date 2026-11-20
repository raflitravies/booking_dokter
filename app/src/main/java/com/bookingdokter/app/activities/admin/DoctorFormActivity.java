package com.bookingdokter.app.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bookingdokter.app.R;
import com.bookingdokter.app.models.Doctor;
import com.bookingdokter.app.models.Specialty;
import com.bookingdokter.app.repositories.DoctorRepository;
import com.bookingdokter.app.repositories.SpecialtyRepository;
import com.bookingdokter.app.utils.SessionManager;
import com.bookingdokter.app.utils.ValidationUtils;
import java.util.List;

public class DoctorFormActivity extends AppCompatActivity {

    private TextView tvTitle, btnBack;
    private EditText etName, etClinic, etExperience, etFee;
    private Spinner spinnerSpecialty;
    private CheckBox cbActive;
    private Button btnSave, btnOpenSchedules;

    private DoctorRepository doctorRepository;
    private SpecialtyRepository specialtyRepository;
    private List<Specialty> specialties;
    private int editDoctorId = -1;
    private Doctor existingDoctor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_doctor_form);

        doctorRepository = new DoctorRepository(this);
        specialtyRepository = new SpecialtyRepository(this);

        tvTitle = findViewById(R.id.tvDoctorFormTitle);
        btnBack = findViewById(R.id.btnBackDoctorForm);
        etName = findViewById(R.id.etFormDoctorName);
        etClinic = findViewById(R.id.etFormClinicName);
        etExperience = findViewById(R.id.etFormExperience);
        etFee = findViewById(R.id.etFormFee);
        spinnerSpecialty = findViewById(R.id.spinnerDoctorSpecialty);
        cbActive = findViewById(R.id.cbDoctorActive);
        btnSave = findViewById(R.id.btnSaveDoctor);
        btnOpenSchedules = findViewById(R.id.btnOpenDoctorSchedules);

        specialties = specialtyRepository.getAllSpecialties(false);
        ArrayAdapter<Specialty> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, specialties);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialty.setAdapter(spinnerAdapter);

        editDoctorId = getIntent().getIntExtra("doctor_id", -1);
        if (editDoctorId > 0) {
            tvTitle.setText("Edit Doctor");
            existingDoctor = doctorRepository.getDoctorById(editDoctorId);
            if (existingDoctor != null) {
                populateForm(existingDoctor);
            }
            btnOpenSchedules.setVisibility(View.VISIBLE);
            btnOpenSchedules.setOnClickListener(v -> {
                Intent intent = new Intent(this, ScheduleFormActivity.class);
                intent.putExtra("doctor_id", editDoctorId);
                startActivity(intent);
            });
        }

        btnBack.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> handleSaveDoctor());
    }

    private void populateForm(Doctor doc) {
        etName.setText(doc.getDoctorName());
        etClinic.setText(doc.getClinicName());
        etExperience.setText(String.valueOf(doc.getExperienceYears()));
        etFee.setText(String.valueOf((int) doc.getConsultationFee()));
        cbActive.setChecked(doc.getIsActive() == 1);

        for (int i = 0; i < specialties.size(); i++) {
            if (specialties.get(i).getSpecialtyId() == doc.getSpecialtyId()) {
                spinnerSpecialty.setSelection(i);
                break;
            }
        }
    }

    private void handleSaveDoctor() {
        String name = etName.getText().toString().trim();
        String clinic = etClinic.getText().toString().trim();
        String expStr = etExperience.getText().toString().trim();
        String feeStr = etFee.getText().toString().trim();

        if (!ValidationUtils.isNotEmpty(name)) {
            etName.setError("Doctor name is required");
            return;
        }
        if (!ValidationUtils.isNotEmpty(clinic)) {
            etClinic.setError("Clinic or hospital name is required");
            return;
        }
        if (!ValidationUtils.isNotEmpty(expStr) || !ValidationUtils.isNotEmpty(feeStr)) {
            Toast.makeText(this, "Experience and consultation fee are required.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (specialties.isEmpty()) {
            Toast.makeText(this, "Please create at least one specialty first.", Toast.LENGTH_SHORT).show();
            return;
        }

        Specialty selectedSpec = (Specialty) spinnerSpecialty.getSelectedItem();
        int exp = Integer.parseInt(expStr);
        double fee = Double.parseDouble(feeStr);

        Doctor doc = editDoctorId > 0 ? existingDoctor : new Doctor();
        doc.setDoctorName(name);
        doc.setSpecialtyId(selectedSpec.getSpecialtyId());
        doc.setClinicName(clinic);
        doc.setExperienceYears(exp);
        doc.setConsultationFee(fee);
        doc.setIsActive(cbActive.isChecked() ? 1 : 0);

        if (editDoctorId > 0) {
            doctorRepository.updateDoctor(doc);
            Toast.makeText(this, "Doctor profile updated.", Toast.LENGTH_SHORT).show();
        } else {
            doctorRepository.insertDoctor(doc);
            Toast.makeText(this, "New doctor added.", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}