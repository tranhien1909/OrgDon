package com.example.orgdon;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import android.text.InputType;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class HospitalsActivity extends Activity {
    private DatabaseHelper dbHelper;
    private ListView lvHospitals;
    private Button btnAdd, btnDelete, btnEdit, btnBackToHome;
    private boolean isAdmin;
    private ArrayList<String> hospitalNames;
    private ArrayList<Integer> hospitalIds;
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospitals);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        lvHospitals = findViewById(R.id.lv_hospitals);
        btnAdd = findViewById(R.id.btn_add);
        btnDelete = findViewById(R.id.btn_delete);
        btnEdit = findViewById(R.id.btn_edit);
        btnBackToHome = findViewById(R.id.btn_back_to_home);
        dbHelper = new DatabaseHelper(this);

        if (!isAdmin) {
            btnAdd.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
            btnEdit.setVisibility(View.GONE);
        }

        hospitalNames = new ArrayList<>();
        hospitalIds = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, hospitalNames);
        lvHospitals.setAdapter(adapter);
        refreshHospitalsList();

        lvHospitals.setOnItemClickListener((parent, view, position, id) -> selectedPosition = position);

        btnAdd.setOnClickListener(v -> showAddDialog());
        btnDelete.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn bệnh viện", Toast.LENGTH_SHORT).show();
                return;
            }
            showDeleteConfirmDialog();
        });
        btnEdit.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn bệnh viện", Toast.LENGTH_SHORT).show();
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

    private void refreshHospitalsList() {
        hospitalNames.clear();
        hospitalIds.clear();
        Cursor cursor = dbHelper.getAllHospitals();
        int hospitalIdIndex = cursor.getColumnIndex("hospital_id");
        int hospitalNameIndex = cursor.getColumnIndex("hospital_name");
        if (hospitalIdIndex != -1 && hospitalNameIndex != -1) {
            while (cursor.moveToNext()) {
                hospitalIds.add(cursor.getInt(hospitalIdIndex));
                hospitalNames.add(cursor.getString(hospitalNameIndex));
            }
        }
        cursor.close();
        adapter.notifyDataSetChanged();
        selectedPosition = -1;
    }

    private void showAddDialog() {
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(this)
                .setTitle("Thêm bệnh viện")
                .setView(input)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty() && dbHelper.addHospital(name)) {
                        refreshHospitalsList();
                        Toast.makeText(this, "Đã thêm", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDeleteConfirmDialog() {
        String name = hospitalNames.get(selectedPosition);
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Xóa " + name + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (selectedPosition != -1 && !hospitalIds.isEmpty()) {
                        dbHelper.deleteHospital(hospitalIds.get(selectedPosition));
                        refreshHospitalsList();
                        Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditDialog() {
        String oldName = hospitalNames.get(selectedPosition);
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setText(oldName);
        new AlertDialog.Builder(this)
                .setTitle("Sửa bệnh viện")
                .setView(input)
                .setPositiveButton("Sửa", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty() && selectedPosition != -1 && !hospitalIds.isEmpty()) {
                        dbHelper.updateHospital(hospitalIds.get(selectedPosition), newName);
                        refreshHospitalsList();
                        Toast.makeText(this, "Đã sửa", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}