package com.example.orgdon;

import android.app.Activity;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import android.text.InputType;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class BloodGroupActivity extends Activity {
    private DatabaseHelper dbHelper;
    private ListView lvBloodGroup;
    private Button btnAdd, btnDelete, btnEdit, btnBackToHome;
    private boolean isAdmin;
    private ArrayList<String> bloodGroupsList;
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_group);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        lvBloodGroup = findViewById(R.id.lv_blood_group);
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

        bloodGroupsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bloodGroupsList);
        lvBloodGroup.setAdapter(adapter);
        refreshBloodGroupsList();

        lvBloodGroup.setOnItemClickListener((parent, view, position, id) -> selectedPosition = position);

        btnAdd.setOnClickListener(v -> showAddDialog());
        btnDelete.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn nhóm máu", Toast.LENGTH_SHORT).show();
                return;
            }
            showDeleteConfirmDialog();
        });
        btnEdit.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn nhóm máu", Toast.LENGTH_SHORT).show();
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

    private void refreshBloodGroupsList() {
        bloodGroupsList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT DISTINCT blood_type FROM donors WHERE blood_type IS NOT NULL AND blood_type != '' ORDER BY blood_type", null);
        int bloodTypeIndex = cursor.getColumnIndex("blood_type");
        if (bloodTypeIndex != -1) {
            while (cursor.moveToNext()) {
                bloodGroupsList.add(cursor.getString(bloodTypeIndex));
            }
        }
        cursor.close();
        db.close();
        adapter.notifyDataSetChanged();
        selectedPosition = -1;
    }

    private void showAddDialog() {
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        new AlertDialog.Builder(this)
                .setTitle("Thêm nhóm máu")
                .setView(input)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String newType = input.getText().toString().trim();
                    if (!newType.isEmpty()) {
                        dbHelper.addDonor("", newType, 0, "", ""); // Giả lập thêm donor với blood_type
                        refreshBloodGroupsList();
                        Toast.makeText(this, "Đã thêm", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDeleteConfirmDialog() {
        String type = bloodGroupsList.get(selectedPosition);
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Xóa nhóm " + type + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete("donors", "blood_type=?", new String[]{type});
                    db.close();
                    refreshBloodGroupsList();
                    Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditDialog() {
        String oldType = bloodGroupsList.get(selectedPosition);
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setText(oldType);
        new AlertDialog.Builder(this)
                .setTitle("Sửa nhóm máu")
                .setView(input)
                .setPositiveButton("Sửa", (dialog, which) -> {
                    String newType = input.getText().toString().trim();
                    if (!newType.isEmpty()) {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        android.content.ContentValues values = new android.content.ContentValues();
                        values.put("blood_type", newType);
                        db.update("donors", values, "blood_type=?", new String[]{oldType});
                        db.close();
                        refreshBloodGroupsList();
                        Toast.makeText(this, "Đã sửa", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}