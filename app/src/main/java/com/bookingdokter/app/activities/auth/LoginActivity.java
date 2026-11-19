package com.bookingdokter.app.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bookingdokter.app.R;
import com.bookingdokter.app.activities.admin.AdminDashboardActivity;
import com.bookingdokter.app.activities.patient.PatientHomeActivity;
import com.bookingdokter.app.models.User;
import com.bookingdokter.app.repositories.UserRepository;
import com.bookingdokter.app.utils.SessionManager;
import com.bookingdokter.app.utils.ValidationUtils;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnGoToRegister;
    private TextView tvRegisterPrompt;
    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            navigateByRole(sessionManager.getRole());
            return;
        }

        setContentView(R.layout.activity_login);

        userRepository = new UserRepository(this);
        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
        tvRegisterPrompt = findViewById(R.id.tvRegisterPrompt);

        btnLogin.setOnClickListener(v -> handleLogin());
        btnGoToRegister.setOnClickListener(v -> openRegisterScreen());
        tvRegisterPrompt.setOnClickListener(v -> openRegisterScreen());
    }

    private void handleLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (!ValidationUtils.isNotEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        User user = userRepository.authenticate(email, password);
        if (user != null) {
            sessionManager.createLoginSession(
                    user.getUserId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole()
            );
            Toast.makeText(this, "Welcome back, " + user.getFullName(), Toast.LENGTH_SHORT).show();
            navigateByRole(user.getRole());
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateByRole(String role) {
        Intent intent;
        if ("ADMIN".equals(role)) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, PatientHomeActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void openRegisterScreen() {
        startActivity(new Intent(this, RegisterActivity.class));
    }
}