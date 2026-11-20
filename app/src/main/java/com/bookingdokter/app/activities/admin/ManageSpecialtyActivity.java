package com.bookingdokter.app.activities.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bookingdokter.app.R;
import com.bookingdokter.app.adapters.SpecialtyAdapter;
import com.bookingdokter.app.models.Specialty;
import com.bookingdokter.app.repositories.SpecialtyRepository;
import com.bookingdokter.app.utils.SessionManager;
import com.bookingdokter.app.utils.ValidationUtils;

public class ManageSpecialtyActivity extends AppCompatActivity {

    private RecyclerView rvSpecialties;
    private Button btnAddSpecialty;
    private TextView btnBack;
    private SpecialtyRepository specialtyRepository;
    private SpecialtyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn() || !"ADMIN".equals(sessionManager.getRole())) {
            finish();
            return;
        }

        setContentView(R.layout.activity_manage_specialty);

        specialtyRepository = new SpecialtyRepository(this);
        rvSpecialties = findViewById(R.id.rvSpecialties);
        btnAddSpecialty = findViewById(R.id.btnAddSpecialty);
        btnBack = findViewById(R.id.btnBackSpecialty);

        rvSpecialties.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SpecialtyAdapter(specialtyRepository.getAllSpecialties(false), this::showSpecialtyDialog);
        rvSpecialties.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnAddSpecialty.setOnClickListener(v -> showSpecialtyDialog(null));
    }

    private void showSpecialtyDialog(Specialty existing) {
        boolean isEdit = existing != null;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Edit Specialty" : "Add New Specialty");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(56, 32, 56, 16);

        EditText etCode = new EditText(this);
        etCode.setHint("Specialty Code (e.g., DERMATOLOGY)");
        etCode.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        if (isEdit) etCode.setText(existing.getSpecialtyName());
        layout.addView(etCode);

        EditText etDesc = new EditText(this);
        etDesc.setHint("Display Name (e.g., Dermatologist)");
        etDesc.setInputType(InputType.TYPE_CLASS_TEXT);
        if (isEdit) etDesc.setText(existing.getDescription());
        layout.addView(etDesc);

        CheckBox cbActive = new CheckBox(this);
        cbActive.setText("Active Status");
        cbActive.setChecked(!isEdit || existing.getIsActive() == 1);
        if (isEdit) {
            layout.addView(cbActive);
        }

        builder.setView(layout);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String code = etCode.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (!ValidationUtils.isNotEmpty(code) || !ValidationUtils.isNotEmpty(desc)) {
                Toast.makeText(this, "Code and display name are required.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEdit) {
                int activeStatus = cbActive.isChecked() ? 1 : 0;
                specialtyRepository.updateSpecialty(existing.getSpecialtyId(), code, desc, activeStatus);
                Toast.makeText(this, "Specialty updated.", Toast.LENGTH_SHORT).show();
            } else {
                long res = specialtyRepository.insertSpecialty(code, desc);
                if (res > 0) {
                    Toast.makeText(this, "Specialty added.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Specialty code already exists.", Toast.LENGTH_SHORT).show();
                }
            }
            adapter.updateData(specialtyRepository.getAllSpecialties(false));
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}