package com.example.lostfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "lost_found_db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_ADVERTS = "adverts";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_ADVERTS + " (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "status TEXT, " + "name TEXT, " + "phone TEXT, " + "description TEXT, " + "category TEXT, " + "date TEXT, " + "location TEXT, " + "imageUri TEXT, " + "timestamp TEXT, " + "latitude REAL DEFAULT 0, " + "longitude REAL DEFAULT 0)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            addColumnIfMissing(db, "latitude", "REAL DEFAULT 0");
            addColumnIfMissing(db, "longitude", "REAL DEFAULT 0");
        }
    }

    private void addColumnIfMissing(SQLiteDatabase db, String columnName, String columnType) {
        Cursor cursor = null;

        try {
            cursor = db.rawQuery("PRAGMA table_info(" + TABLE_ADVERTS + ")", null);
            boolean exists = false;

            if (cursor.moveToFirst()) {
                do {
                    String existingColumn = cursor.getString(cursor.getColumnIndexOrThrow("name"));

                    if (columnName.equals(existingColumn)) {
                        exists = true;
                        break;
                    }

                } while (cursor.moveToNext());
            }

            if (!exists) {
                db.execSQL("ALTER TABLE " + TABLE_ADVERTS + " ADD COLUMN " + columnName + " " + columnType);
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    public boolean insertAdvert(String status, String name, String phone, String description, String category, String date, String location, String imageUri, String timestamp, double latitude, double longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("status", status);
        values.put("name", name);
        values.put("phone", phone);
        values.put("description", description);
        values.put("category", category);
        values.put("date", date);
        values.put("location", location);
        values.put("imageUri", imageUri);
        values.put("timestamp", timestamp);
        values.put("latitude", latitude);
        values.put("longitude", longitude);

        long result = db.insert(TABLE_ADVERTS, null, values);
        return result != -1;
    }

    public ArrayList<Advert> getAllAdverts() {
        ArrayList<Advert> adverts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVERTS + " ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                adverts.add(createAdvertFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return adverts;
    }

    public ArrayList<Advert> getAdvertsByCategory(String category) {
        ArrayList<Advert> adverts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVERTS + " WHERE category = ? ORDER BY id DESC", new String[]{category});

        if (cursor.moveToFirst()) {
            do {
                adverts.add(createAdvertFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return adverts;
    }

    public ArrayList<Advert> searchAdverts(String category, String keyword) {
        ArrayList<Advert> adverts = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String searchText = "%" + keyword.trim() + "%";
        Cursor cursor;

        if (category.equals("All")) {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVERTS + " WHERE description LIKE ? OR location LIKE ? OR category LIKE ? " + "ORDER BY id DESC", new String[]{searchText, searchText, searchText});
        } else {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVERTS + " WHERE category = ? AND (description LIKE ? OR location LIKE ? OR category LIKE ?) " + "ORDER BY id DESC", new String[]{category, searchText, searchText, searchText});
        }

        if (cursor.moveToFirst()) {
            do {
                adverts.add(createAdvertFromCursor(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return adverts;
    }

    public Advert getAdvertById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ADVERTS + " WHERE id = ?", new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            Advert advert = createAdvertFromCursor(cursor);
            cursor.close();
            return advert;
        }

        cursor.close();
        return null;
    }

    public boolean deleteAdvert(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(TABLE_ADVERTS, "id = ?", new String[]{String.valueOf(id)});

        return result > 0;
    }

    private Advert createAdvertFromCursor(Cursor cursor) {
        return new Advert(cursor.getInt(cursor.getColumnIndexOrThrow("id")), cursor.getString(cursor.getColumnIndexOrThrow("status")), cursor.getString(cursor.getColumnIndexOrThrow("name")), cursor.getString(cursor.getColumnIndexOrThrow("phone")), cursor.getString(cursor.getColumnIndexOrThrow("description")), cursor.getString(cursor.getColumnIndexOrThrow("category")), cursor.getString(cursor.getColumnIndexOrThrow("date")), cursor.getString(cursor.getColumnIndexOrThrow("location")), cursor.getString(cursor.getColumnIndexOrThrow("imageUri")), cursor.getString(cursor.getColumnIndexOrThrow("timestamp")), cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")), cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")));
    }
}