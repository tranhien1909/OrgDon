package com.example.orgdon;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import android.text.InputType;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends Activity {
    private EditText etOrgan, etBloodType, etAge, etAddress, etPhone;
    private Button btnRegister, btnDelete, btnEdit, btnBackToHome;
    private ListView lvDonors;
    private FirebaseFirestore db;
    private boolean isAdmin;
    private ArrayList<String> donorStrings;
    private ArrayList<String> donorIds; // Sử dụng String cho document ID của Firestore
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        lvDonors = findViewById(R.id.lv_donors);
        etOrgan = findViewById(R.id.et_organ_preference);
        etBloodType = findViewById(R.id.et_blood_type);
        etAge = findViewById(R.id.et_age);
        etAddress = findViewById(R.id.et_address);
        etPhone = findViewById(R.id.et_phone);
        btnRegister = findViewById(R.id.btn_register);
        btnDelete = findViewById(R.id.btn_delete);
        btnEdit = findViewById(R.id.btn_edit);
        btnBackToHome = findViewById(R.id.btn_back_to_home);
        db = FirebaseFirestore.getInstance();

        if (!isAdmin && !"hospital".equals(getSharedPreferences("OrgDonPrefs", MODE_PRIVATE).getString("role", ""))) {
            btnRegister.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
            btnEdit.setVisibility(View.GONE);
        } else {
            btnDelete.setVisibility(View.VISIBLE);
            btnEdit.setVisibility(View.VISIBLE);
        }

        donorStrings = new ArrayList<>();
        donorIds = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, donorStrings);
        lvDonors.setAdapter(adapter);
        refreshDonorList();

        lvDonors.setOnItemClickListener((parent, view, position, id) -> selectedPosition = position);

        btnRegister.setOnClickListener(v -> registerDonor());
        btnDelete.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn người hiến để xóa", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Xác nhận")
                    .setMessage("Xóa người hiến này?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        if (selectedPosition != -1 && !donorIds.isEmpty()) {
                            db.collection("donors").document(donorIds.get(selectedPosition))
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        refreshDonorList();
                                        Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
        btnEdit.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn người hiến để sửa", Toast.LENGTH_SHORT).show();
                return;
            }
            showEditDialog();
        });
        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerDonor() {
        String organ = etOrgan.getText().toString().trim();
        String bloodType = etBloodType.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (organ.isEmpty() || bloodType.isEmpty() || ageStr.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int age = Integer.parseInt(ageStr);
            Map<String, Object> donor = new HashMap<>();
            donor.put("organ_preference", organ);
            donor.put("blood_type", bloodType);
            donor.put("age", age);
            donor.put("address", address);
            donor.put("phone", phone);

            db.collection("donors")
                    .add(donor)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
                        clearFields();
                        refreshDonorList();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Tuổi phải là số", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshDonorList() {
        donorStrings.clear();
        donorIds.clear();
        db.collection("donors").get()
                .addOnSuccessListener(querySnapshot -> {
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        String organ = document.getString("organ_preference");
                        String blood = document.getString("blood_type");
                        int age = document.getLong("age").intValue();
                        String addr = document.getString("address");
                        String phone = document.getString("phone");
                        donorStrings.add(organ + " | " + blood + " | " + age + " | " + addr + " | " + phone);
                        donorIds.add(document.getId());
                    }
                    adapter.notifyDataSetChanged();
                    selectedPosition = -1;
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải danh sách: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showEditDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);

        EditText etOrganEdit = new EditText(this); etOrganEdit.setHint("Cơ quan");
        EditText etBloodEdit = new EditText(this); etBloodEdit.setHint("Nhóm máu");
        EditText etAgeEdit = new EditText(this); etAgeEdit.setHint("Tuổi"); etAgeEdit.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText etAddrEdit = new EditText(this); etAddrEdit.setHint("Địa chỉ");
        EditText etPhoneEdit = new EditText(this); etPhoneEdit.setHint("SĐT"); etPhoneEdit.setInputType(InputType.TYPE_CLASS_PHONE);

        String[] parts = donorStrings.get(selectedPosition).split(" \\| ");
        etOrganEdit.setText(parts[0]);
        etBloodEdit.setText(parts[1]);
        etAgeEdit.setText(parts[2]);
        etAddrEdit.setText(parts[3]);
        etPhoneEdit.setText(parts[4]);

        layout.addView(etOrganEdit);
        layout.addView(etBloodEdit);
        layout.addView(etAgeEdit);
        layout.addView(etAddrEdit);
        layout.addView(etPhoneEdit);

        new AlertDialog.Builder(this)
                .setTitle("Sửa thông tin")
                .setView(layout)
                .setPositiveButton("Cập nhật", (dialog, which) -> {
                    try {
                        String id = donorIds.get(selectedPosition);
                        Map<String, Object> updatedDonor = new HashMap<>();
                        updatedDonor.put("organ_preference", etOrganEdit.getText().toString().trim());
                        updatedDonor.put("blood_type", etBloodEdit.getText().toString().trim());
                        updatedDonor.put("age", Integer.parseInt(etAgeEdit.getText().toString().trim()));
                        updatedDonor.put("address", etAddrEdit.getText().toString().trim());
                        updatedDonor.put("phone", etPhoneEdit.getText().toString().trim());

                        db.collection("donors").document(id)
                                .update(updatedDonor)
                                .addOnSuccessListener(aVoid -> {
                                    refreshDonorList();
                                    Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    } catch (Exception e) {
                        Toast.makeText(this, "Lỗi cập nhật", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void clearFields() {
        etOrgan.setText(""); etBloodType.setText(""); etAge.setText("");
        etAddress.setText(""); etPhone.setText("");
    }
}