package com.example.orgdon;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.app.Activity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser; // Đã có
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends Activity {
    private static final String TAG = "LoginActivity";
    private EditText etEmail, etPassword;
    private Button btnLogin, btnSignup;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnSignup = findViewById(R.id.btn_signup);

        mAuth = FirebaseAuth.getInstance();
        // XÓA DÒNG NÀY: mAuth.setRecaptchaBehaviorEnabled(false); // Tắt reCAPTCHA cho debug
        db = FirebaseFirestore.getInstance();
        prefs = getSharedPreferences("OrgDonPrefs", MODE_PRIVATE);

        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        btnLogin.setOnClickListener(v -> loginUser());
        btnSignup.setOnClickListener(v -> startActivity(new Intent(this, SignupActivity.class)));
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setText("ĐANG ĐĂNG NHẬP...");
        btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    btnLogin.setText("ĐĂNG NHẬP");
                    btnLogin.setEnabled(true);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Login thành công với email: " + email);
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "UID: " + user.getUid());
                            checkUserRole(user.getUid());
                        }
                    } else {
                        Log.e(TAG, "Login thất bại: " + task.getException().getMessage());
                        Toast.makeText(this, "Email/Mật khẩu sai: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkUserRole(String uid) {
        Log.d(TAG, "Kiểm tra role cho UID: " + uid);
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    Log.d(TAG, "Firestore response: exists = " + doc.exists());
                    if (doc.exists()) {
                        String role = doc.getString("role");
                        Log.d(TAG, "Role từ Firestore: " + role);
                        if (role != null) {
                            saveSession(uid, role);
                            String roleName = role.equals("coordinator") ? "Admin" :
                                    role.equals("hospital") ? "Bệnh viện" : "Người hiến";
                            Toast.makeText(this, "Chào " + roleName + "!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, MainActivity.class));
                            finish();
                        } else {
                            Log.w(TAG, "Field 'role' không tồn tại cho UID: " + uid);
                            Toast.makeText(this, "Vai trò không được xác định!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.w(TAG, "Document không tồn tại cho UID: " + uid);
                        Toast.makeText(this, "Vai trò không được tìm thấy! Kiểm tra Firestore.", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Lỗi Firestore: " + e.getMessage());
                    Toast.makeText(this, "Lỗi kết nối Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void saveSession(String uid, String role) {
        prefs.edit()
                .putBoolean("isLoggedIn", true)
                .putString("uid", uid)
                .putString("role", role)
                .putBoolean("isAdmin", role.equals("coordinator"))
                .apply();
        Log.d(TAG, "Session lưu thành công: role = " + role + ", isAdmin = " + role.equals("coordinator"));
    }
}