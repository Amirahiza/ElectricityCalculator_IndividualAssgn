package com.example.electricitycalculator_cdcs2405b_nuramirahiza;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.Cursor;

public class DatabaseHelper extends SQLiteOpenHelper {
    //Database information
    private static final String DATABASE_NAME = "electricbill.db";
    private static final int DATABASE_VERSION = 1;

    //Table information
    private static final String TABLE_BILLS = "bills";

    //Constructor
    public DatabaseHelper (Context context){
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    //Create database table
    @Override
    public void onCreate(SQLiteDatabase db){
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "total_charges REAL, " +
                "rebate INTEGER, " +
                "final_cost REAL)";
        db.execSQL(createTable);
    }

    //Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion){
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    //Insert bill information
    public boolean insertBill(String month, int units, double totalCharges, int rebate, double finalCost){
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate", rebate);
        values.put("final_cost", finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        return result != -1;
    }
    //retrieve all saved bills
    public Cursor getAllBills(){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT id, month, final_cost FROM " + TABLE_BILLS +
                " ORDER BY id DESC", null);
    }

    public Cursor getBillById(int id){
        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery("SELECT * FROM " + TABLE_BILLS + " WHERE id = ?", new String[]{String.valueOf(id)});
    }

    public boolean updateBill(int id, String month, int units, double totalCharges, int rebate, double finalCost){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate", rebate);
        values.put("final_cost", finalCost);

        int result = db.update(TABLE_BILLS, values, "id = ?", new String[]{String.valueOf(id)});

        return result > 0;
    }

    public boolean deleteBill (int id){
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_BILLS, "id = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }
}
