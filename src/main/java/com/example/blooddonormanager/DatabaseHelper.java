package com.example.blooddonormanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "BloodDB", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE donors (ID INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, blood TEXT, phone TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS donors");
        onCreate(db);
    }

    // Task 5: Local Save
    public boolean insertDonor(String n, String b, String p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", n);
        cv.put("blood", b);
        cv.put("phone", p);
        return db.insert("donors", null, cv) != -1;
    }

    // Task 7: Search Function
    public Cursor getAllDonors() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM donors", null);
    }
}