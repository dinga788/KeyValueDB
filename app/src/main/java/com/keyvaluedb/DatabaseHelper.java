package com.keyvaluedb;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "myapp.db";
    private static final int VERSION = 1;
    private final Context context;

    private static final String TABLE_NAME = "dictionary";
    private static final String COLUMN_KEY = "`key`";
    private static final String COLUMN_VALUE = "value";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {}

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    public void copyDatabase() throws IOException {
        InputStream is = context.getAssets().open(DATABASE_NAME);
        String out = context.getDatabasePath(DATABASE_NAME).getPath();
        OutputStream os = new FileOutputStream(out);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) > 0) {
            os.write(buffer, 0, length);
        }
        os.close();
        is.close();
    }

    public boolean insert(String key, String value) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            db.execSQL("INSERT INTO " + TABLE_NAME + " (" + COLUMN_KEY + ", " + COLUMN_VALUE + ") VALUES (?, ?)",
                    new Object[]{key, value});
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    public String getValue(String key) {
        SQLiteDatabase db = getReadableDatabase();
        try {
            Cursor c = db.rawQuery("SELECT " + COLUMN_VALUE + " FROM " + TABLE_NAME + " WHERE " + COLUMN_KEY + " = ?",
                    new String[]{key});
            String result = c.moveToFirst() ? c.getString(0) : null;
            c.close();
            return result;
        } finally {
            db.close();
        }
    }

    public boolean exists(String key) {
        SQLiteDatabase db = getReadableDatabase();
        try {
            Cursor c = db.rawQuery("SELECT 1 FROM " + TABLE_NAME + " WHERE " + COLUMN_KEY + " = ?",
                    new String[]{key});
            boolean exists = c.getCount() > 0;
            c.close();
            return exists;
        } finally {
            db.close();
        }
    }

    public boolean update(String key, String newValue) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            db.execSQL("UPDATE " + TABLE_NAME + " SET " + COLUMN_VALUE + " = ? WHERE " + COLUMN_KEY + " = ?",
                    new Object[]{newValue, key});
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    public boolean delete(String key) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            db.execSQL("DELETE FROM " + TABLE_NAME + " WHERE " + COLUMN_KEY + " = ?",
                    new Object[]{key});
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }
}