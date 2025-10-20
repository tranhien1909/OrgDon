package com.example.orgdon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import android.app.Activity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.material.radiobutton.MaterialRadioButton;

public class SignupActivity extends Activity {
    private EditText etEmail, etPassword, etPhone, etAddress;
    private RadioGroup rgRole;
    private Button btnSignup, btnBack;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etEmail = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etPhone = findViewById(R.id.et_phone);
        etAddress = findViewById(R.id.et_address);
        rgRole = findViewById(R.id.rg_role);
        btnSignup = findViewById(R.id.btn_signup);
        btnBack = findViewById(R.id.btn_back_to_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSignup.setOnClickListener(v -> signupUser());
        btnBack.setOnClickListener(v -> finish());
    }

    private void signupUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        int roleId = rgRole.getCheckedRadioButtonId();
        MaterialRadioButton rb = findViewById(roleId);
        String role = rb.getText().toString().toLowerCase();

        if (email.isEmpty() || password.isEmpty() || phone.isEmpty() ||
                address.isEmpty() || roleId == -1) {
            Toast.makeText(this, "Điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSignup.setText("ĐANG TẠO...");
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        saveUserToFirestore(uid, email, role, phone, address);
                    } else {
                        btnSignup.setText("ĐĂNG KÝ");
                        Toast.makeText(this, "Lỗi: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserToFirestore(String uid, String email, String role, String phone, String address) {
        db.collection("users").document(uid)
                .set(new User(email, role, phone, address))
                .addOnSuccessListener(aVoid -> {
                    btnSignup.setText("ĐĂNG KÝ");
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                });
    }

    private static class User {
        String email, role, phone, address;
        User(String email, String role, String phone, String address) {
            this.email = email; this.role = role; this.phone = phone; this.address = address;
        }
    }
}