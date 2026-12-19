
package com.example.projectfinal;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "LibraryReservation.db";
    private static final int DB_VERSION = 2;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "student_id TEXT UNIQUE, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "program TEXT)");

        db.execSQL("CREATE TABLE rooms (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, location TEXT, capacity INTEGER)");

        db.execSQL("CREATE TABLE bookings (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, room_id INTEGER, " +
                "booking_date TEXT, time_slot TEXT, participants INTEGER, " +
                "FOREIGN KEY(user_id) REFERENCES users(id), " +
                "FOREIGN KEY(room_id) REFERENCES rooms(id), " +
                "UNIQUE(room_id, booking_date, time_slot))");

        db.execSQL("INSERT INTO rooms (name, location, capacity) VALUES " +
                "('Discussion Room A', 'Library - 1st Floor', 6)");

        db.execSQL("INSERT INTO rooms (name, location, capacity) VALUES " +
                "('Discussion Room B', 'Library - 1st Floor', 8)");

        db.execSQL("INSERT INTO rooms (name, location, capacity) VALUES " +
                "('Study Room C', 'Library - 2nd Floor', 4)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE users ADD COLUMN student_id TEXT");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_student_id " +
                    "ON users(student_id)");
        }
    }

    public boolean registerUser(String name, String studentId,
                                String password, String program) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("student_id", studentId);
        values.put("password", password);
        values.put("program", program);

        try {
            return db.insertOrThrow("users", null, values) != -1;
        } catch (Exception e) {
            return false;
        }
    }

    public int loginUser(String name, String studentId) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM users WHERE name=? COLLATE NOCASE AND student_id=?",
                new String[]{name, studentId});

        int userId = -1;

        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();
        return userId;
    }

    public Cursor getRooms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM rooms", null);
    }

    public boolean isRoomAvailable(int roomId, String date, String slot) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM bookings WHERE room_id=? AND booking_date=? AND time_slot=?",
                new String[]{String.valueOf(roomId), date, slot});

        boolean available = !cursor.moveToFirst();
        cursor.close();

        return available;
    }

    public boolean addBooking(int userId, int roomId, String date,
                              String slot, int participants) {

        if (!isRoomAvailable(roomId, date, slot)) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("room_id", roomId);
        values.put("booking_date", date);
        values.put("time_slot", slot);
        values.put("participants", participants);

        try {
            return db.insertOrThrow("bookings", null, values) != -1;
        } catch (Exception e) {
            return false;
        }
    }

    public Cursor getUserBookings(int userId) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT bookings.id, rooms.name, rooms.location, " +
                        "bookings.booking_date, bookings.time_slot, bookings.participants " +
                        "FROM bookings INNER JOIN rooms ON bookings.room_id=rooms.id " +
                        "WHERE bookings.user_id=? ORDER BY bookings.booking_date",
                new String[]{String.valueOf(userId)});
    }

    public boolean cancelBooking(int bookingId, int userId) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete("bookings", "id=? AND user_id=?",
                new String[]{String.valueOf(bookingId),
                        String.valueOf(userId)}) > 0;
    }
}
