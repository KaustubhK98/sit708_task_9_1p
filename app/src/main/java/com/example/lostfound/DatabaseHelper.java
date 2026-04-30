package com.example.lostfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "lost_found_db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_ADVERTS = "adverts";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_ADVERTS + " (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "status TEXT, " + "name TEXT, " + "phone TEXT, " + "description TEXT, " + "category TEXT, " + "date TEXT, " + "location TEXT, " + "imageUri TEXT, " + "timestamp TEXT)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADVERTS);
        onCreate(db);
    }

    public boolean insertAdvert(String status, String name, String phone, String description, String category, String date, String location, String imageUri, String timestamp) {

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
        return new Advert(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getString(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), cursor.getString(9));
    }
}