package com.example.orgdon;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.app.Activity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends Activity {
    private static final String PREFS_NAME = "OrgDonPrefs";
    private SharedPreferences prefs; // Khai báo làm field

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE); // Khởi tạo trong onCreate
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        String role = prefs.getString("role", "");

        if (!isLoggedIn) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        TextView tvWelcome = findViewById(R.id.tv_welcome);
        tvWelcome.setText("Chào " + getRoleName(role) + "!");

        setupButtonsByRole(role);
    }

    private String getRoleName(String role) {
        switch (role) {
            case "coordinator": return "Quản lý";
            case "hospital": return "Bệnh viện";
            case "donor": return "Người hiến";
            default: return "Khách";
        }
    }

    private void setupButtonsByRole(String role) {
        Button btnOrganDonors = findViewById(R.id.recyclerviewbtn);
        Button btnBloodGroup = findViewById(R.id.groupList);
        Button btnOrgans = findViewById(R.id.frequency);
        Button btnHospitals = findViewById(R.id.place);
        Button btnLogout = findViewById(R.id.btn_logout);

        if ("donor".equals(role)) {
            btnBloodGroup.setVisibility(View.VISIBLE);
            btnOrganDonors.setVisibility(View.GONE);
            btnOrgans.setVisibility(View.GONE);
            btnHospitals.setVisibility(View.GONE);
        } else if ("hospital".equals(role)) {
            btnOrganDonors.setVisibility(View.VISIBLE);
            btnBloodGroup.setVisibility(View.GONE);
            btnOrgans.setVisibility(View.VISIBLE);
            btnHospitals.setVisibility(View.GONE);
        } else { // coordinator
            btnOrganDonors.setVisibility(View.VISIBLE);
            btnBloodGroup.setVisibility(View.VISIBLE);
            btnOrgans.setVisibility(View.VISIBLE);
            btnHospitals.setVisibility(View.VISIBLE);
        }

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            prefs.edit().clear().apply(); // Sử dụng field prefs
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}