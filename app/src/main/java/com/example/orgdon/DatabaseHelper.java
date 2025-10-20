package com.example.orgdon;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "DonorDatabase.db";
    private static final int DATABASE_VERSION = 1;

    // Bảng donors
    private static final String TABLE_DONORS = "donors";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_ORGAN = "organ_preference";
    private static final String COLUMN_BLOOD_TYPE = "blood_type";
    private static final String COLUMN_AGE = "age";
    private static final String COLUMN_ADDRESS = "address";
    private static final String COLUMN_PHONE = "phone";

    // Bảng users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_ROLE = "role";

    // Bảng organs
    private static final String TABLE_ORGANS = "organs";
    private static final String COLUMN_ORGAN_ID = "organ_id";
    private static final String COLUMN_ORGAN_NAME = "organ_name";

    // Bảng hospitals
    private static final String TABLE_HOSPITALS = "hospitals";
    private static final String COLUMN_HOSPITAL_ID = "hospital_id";
    private static final String COLUMN_HOSPITAL_NAME = "hospital_name";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createDonorsTable = "CREATE TABLE " + TABLE_DONORS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ORGAN + " TEXT, " +
                COLUMN_BLOOD_TYPE + " TEXT, " +
                COLUMN_AGE + " INTEGER, " +
                COLUMN_ADDRESS + " TEXT, " +
                COLUMN_PHONE + " TEXT)";
        db.execSQL(createDonorsTable);

        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT UNIQUE, " +
                COLUMN_PASSWORD + " TEXT, " +
                COLUMN_ROLE + " INTEGER)";
        db.execSQL(createUsersTable);

        String createOrgansTable = "CREATE TABLE " + TABLE_ORGANS + " (" +
                COLUMN_ORGAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ORGAN_NAME + " TEXT)";
        db.execSQL(createOrgansTable);

        String createHospitalsTable = "CREATE TABLE " + TABLE_HOSPITALS + " (" +
                COLUMN_HOSPITAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_HOSPITAL_NAME + " TEXT)";
        db.execSQL(createHospitalsTable);

        // Admin mặc định
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE " + COLUMN_USERNAME + "='admin'", null);
        cursor.moveToFirst();
        if (cursor.getInt(0) == 0) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USERNAME, "admin");
            values.put(COLUMN_PASSWORD, "admin");
            values.put(COLUMN_ROLE, 1);
            db.insert(TABLE_USERS, null, values);
        }
        cursor.close();

        // Dữ liệu mẫu
        String[] sampleOrgans = {"Gan", "Thận", "Tim", "Phổi", "Mắt"};
        for (String organ : sampleOrgans) {
            ContentValues ov = new ContentValues();
            ov.put(COLUMN_ORGAN_NAME, organ);
            db.insert(TABLE_ORGANS, null, ov);
        }

        String[] sampleHospitals = {"Bệnh viện Chợ Rẫy", "Bệnh viện Bạch Mai", "Bệnh viện Chấn Thương Chỉnh Hình", "Bệnh viện Hữu Nghị"};
        for (String hospital : sampleHospitals) {
            ContentValues hv = new ContentValues();
            hv.put(COLUMN_HOSPITAL_NAME, hospital);
            db.insert(TABLE_HOSPITALS, null, hv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DONORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORGANS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOSPITALS);
        onCreate(db);
    }

    // DONORS
    public boolean addDonor(String organ, String bloodType, int age, String address, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORGAN, organ);
        values.put(COLUMN_BLOOD_TYPE, bloodType);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_ADDRESS, address);
        values.put(COLUMN_PHONE, phone);
        long result = db.insert(TABLE_DONORS, null, values);
        db.close();
        return result != -1;
    }

    public boolean deleteDonor(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_DONORS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean updateDonor(int id, String organ, String bloodType, int age, String address, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORGAN, organ);
        values.put(COLUMN_BLOOD_TYPE, bloodType);
        values.put(COLUMN_AGE, age);
        values.put(COLUMN_ADDRESS, address);
        values.put(COLUMN_PHONE, phone);
        int result = db.update(TABLE_DONORS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public Cursor getAllDonors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_DONORS, null, null, null, null, null, null);
    }

    // USERS
    public boolean addUser(String username, String password, int role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_ROLE, role);
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public int checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_ROLE},
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        if (cursor.moveToFirst()) {
            int role = cursor.getInt(0);
            cursor.close();
            db.close();
            return role;
        }
        cursor.close();
        db.close();
        return -1;
    }

    // ORGANS
    public boolean addOrgan(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORGAN_NAME, name);
        long result = db.insert(TABLE_ORGANS, null, values);
        db.close();
        return result != -1;
    }

    public boolean deleteOrgan(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_ORGANS, COLUMN_ORGAN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean updateOrgan(int id, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORGAN_NAME, name);
        int result = db.update(TABLE_ORGANS, values, COLUMN_ORGAN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public Cursor getAllOrgans() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ORGANS, null, null, null, null, null, null);
    }

    // HOSPITALS
    public boolean addHospital(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HOSPITAL_NAME, name);
        long result = db.insert(TABLE_HOSPITALS, null, values);
        db.close();
        return result != -1;
    }

    public boolean deleteHospital(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_HOSPITALS, COLUMN_HOSPITAL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean updateHospital(int id, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HOSPITAL_NAME, name);
        int result = db.update(TABLE_HOSPITALS, values, COLUMN_HOSPITAL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public Cursor getAllHospitals() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_HOSPITALS, null, null, null, null, null, null);
    }
}