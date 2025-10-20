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

public class OrgansActivity extends Activity {
    private DatabaseHelper dbHelper;
    private ListView lvOrgans;
    private Button btnAdd, btnDelete, btnEdit, btnBackToHome;
    private boolean isAdmin;
    private ArrayList<String> organNames;
    private ArrayList<Integer> organIds;
    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organs);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        lvOrgans = findViewById(R.id.lv_organs);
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

        organNames = new ArrayList<>();
        organIds = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, organNames);
        lvOrgans.setAdapter(adapter);
        refreshOrgansList();

        lvOrgans.setOnItemClickListener((parent, view, position, id) -> selectedPosition = position);

        btnAdd.setOnClickListener(v -> showAddDialog());
        btnDelete.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn cơ quan", Toast.LENGTH_SHORT).show();
                return;
            }
            showDeleteConfirmDialog();
        });
        btnEdit.setOnClickListener(v -> {
            if (selectedPosition == -1) {
                Toast.makeText(this, "Chọn cơ quan", Toast.LENGTH_SHORT).show();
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

    private void refreshOrgansList() {
        organNames.clear();
        organIds.clear();
        Cursor cursor = dbHelper.getAllOrgans();
        int organIdIndex = cursor.getColumnIndex("organ_id");
        int organNameIndex = cursor.getColumnIndex("organ_name");
        if (organIdIndex != -1 && organNameIndex != -1) {
            while (cursor.moveToNext()) {
                organIds.add(cursor.getInt(organIdIndex));
                organNames.add(cursor.getString(organNameIndex));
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
                .setTitle("Thêm cơ quan")
                .setView(input)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty() && dbHelper.addOrgan(name)) {
                        refreshOrgansList();
                        Toast.makeText(this, "Đã thêm", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDeleteConfirmDialog() {
        String name = organNames.get(selectedPosition);
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận")
                .setMessage("Xóa " + name + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (selectedPosition != -1 && !organIds.isEmpty()) {
                        dbHelper.deleteOrgan(organIds.get(selectedPosition));
                        refreshOrgansList();
                        Toast.makeText(this, "Đã xóa", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditDialog() {
        String oldName = organNames.get(selectedPosition);
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setText(oldName);
        new AlertDialog.Builder(this)
                .setTitle("Sửa cơ quan")
                .setView(input)
                .setPositiveButton("Sửa", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty() && selectedPosition != -1 && !organIds.isEmpty()) {
                        dbHelper.updateOrgan(organIds.get(selectedPosition), newName);
                        refreshOrgansList();
                        Toast.makeText(this, "Đã sửa", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}