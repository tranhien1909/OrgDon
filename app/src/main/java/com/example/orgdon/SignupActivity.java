package com.example.orgdon;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import android.app.Activity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends Activity {
    private static final String TAG = "SignupActivity";
    private EditText etEmail, etPassword;
    private RadioGroup rgRole;
    private Button btnSignup, btnBackToLogin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etEmail = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        rgRole = findViewById(R.id.rg_role);
        btnSignup = findViewById(R.id.btn_signup);
        btnBackToLogin = findViewById(R.id.btn_back_to_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSignup.setOnClickListener(v -> signupUser());
        btnBackToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void signupUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Xác định role trước khi dùng lambda
        String role;
        int selectedId = rgRole.getCheckedRadioButtonId();
        if (selectedId == R.id.rb_coordinator) role = "coordinator";
        else if (selectedId == R.id.rb_donor) role = "donor";
        else if (selectedId == R.id.rb_hospital) role = "hospital";
        else {
            Toast.makeText(this, "Vui lòng chọn vai trò", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSignup.setText("ĐANG ĐĂNG KÝ...");
        btnSignup.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    btnSignup.setText("ĐĂNG KÝ");
                    btnSignup.setEnabled(true);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Đăng ký thành công với email: " + email);
                        String uid = mAuth.getCurrentUser().getUid();
                        saveUserRole(uid, role);
                    } else {
                        Log.e(TAG, "Đăng ký thất bại: " + task.getException().getMessage());
                        Toast.makeText(this, "Lỗi: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserRole(String uid, String role) {
        db.collection("users").document(uid)
                .set(Map.of("role", role))
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Vai trò lưu thành công cho UID: " + uid);
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi lưu vai trò: " + e.getMessage());
                    Toast.makeText(this, "Lỗi lưu vai trò: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}