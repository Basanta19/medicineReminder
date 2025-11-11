package com.example.medicinereminder;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "PillReminder.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_ADDRESS = "address";
    private static final String COLUMN_GENDER = "gender";

    private static final String TABLE_REMINDERS = "reminders";
    private static final String COLUMN_REMINDER_ID = "reminder_id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_TIME = "time";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_REPEAT = "repeat";
    private static final String COLUMN_USER_EMAIL = "user_email";
    private static final String COLUMN_DOSAGE = "dosage";
    private static final String COLUMN_DAYS = "days";

    private static final String ENABLE_FOREIGN_KEYS = "PRAGMA foreign_keys = ON;";

    private static DatabaseHelper sInstance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new DatabaseHelper(context.getApplicationContext());
        }
        return sInstance;
    }

    DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
        db.execSQL(ENABLE_FOREIGN_KEYS);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.beginTransaction();

            String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_EMAIL + " TEXT UNIQUE NOT NULL,"
                    + COLUMN_PASSWORD + " TEXT NOT NULL,"
                    + COLUMN_NAME + " TEXT,"
                    + COLUMN_ADDRESS + " TEXT,"
                    + COLUMN_GENDER + " TEXT"
                    + ")";
            db.execSQL(CREATE_USERS_TABLE);

            String CREATE_REMINDERS_TABLE = "CREATE TABLE " + TABLE_REMINDERS + "("
                    + COLUMN_REMINDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_TITLE + " TEXT NOT NULL,"
                    + COLUMN_TIME + " TEXT NOT NULL,"
                    + COLUMN_DATE + " TEXT,"
                    + COLUMN_REPEAT + " INTEGER DEFAULT 0,"
                    + COLUMN_USER_EMAIL + " TEXT NOT NULL,"
                    + COLUMN_DOSAGE + " TEXT,"
                    + COLUMN_DAYS + " TEXT,"
                    + "FOREIGN KEY(" + COLUMN_USER_EMAIL + ") REFERENCES "
                    + TABLE_USERS + "(" + COLUMN_EMAIL + ") ON DELETE CASCADE"
                    + ")";
            db.execSQL(CREATE_REMINDERS_TABLE);

            db.setTransactionSuccessful();
        } catch (SQLException e) {
            Log.e(TAG, "Error creating tables", e);
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.beginTransaction();
            if (oldVersion < 3) {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_REMINDERS);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
                onCreate(db);
            }
            db.setTransactionSuccessful();
        } catch (SQLException e) {
            Log.e(TAG, "Error upgrading database", e);
        } finally {
            db.endTransaction();
        }
    }

    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_EMAIL, user.getEmail());
            values.put(COLUMN_PASSWORD, user.getPassword());
            values.put(COLUMN_NAME, user.getName());
            values.put(COLUMN_ADDRESS, user.getAddress());
            values.put(COLUMN_GENDER, user.getGender());

            long id = db.insertOrThrow(TABLE_USERS, null, values);
            db.setTransactionSuccessful();
            return id;
        } catch (SQLException e) {
            Log.e(TAG, "Error adding user", e);
            return -1;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public boolean checkEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS,
                    new String[]{COLUMN_ID},
                    COLUMN_EMAIL + " = ?",
                    new String[]{email},
                    null, null, null);

            return cursor != null && cursor.getCount() > 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS,
                    new String[]{COLUMN_ID},
                    COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?",
                    new String[]{email, password},
                    null, null, null);

            return cursor != null && cursor.getCount() > 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    @SuppressLint("Range")
    public User getUser(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_USERS,
                    new String[]{COLUMN_NAME, COLUMN_ADDRESS, COLUMN_GENDER, COLUMN_PASSWORD},
                    COLUMN_EMAIL + " = ?",
                    new String[]{email},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                return new User(
                        cursor.getString(cursor.getColumnIndex(COLUMN_NAME)),
                        email,
                        cursor.getString(cursor.getColumnIndex(COLUMN_PASSWORD)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_ADDRESS)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_GENDER)));
            }
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    public int updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, user.getName());
            values.put(COLUMN_PASSWORD, user.getPassword());
            values.put(COLUMN_ADDRESS, user.getAddress());
            values.put(COLUMN_GENDER, user.getGender());

            int rowsAffected = db.update(TABLE_USERS, values,
                    COLUMN_EMAIL + " = ?",
                    new String[]{user.getEmail()});

            db.setTransactionSuccessful();
            return rowsAffected;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public long addReminder(Reminder reminder, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_TITLE, reminder.getTitle());
            values.put(COLUMN_TIME, reminder.getTime());
            values.put(COLUMN_DATE, reminder.getDate());
            values.put(COLUMN_REPEAT, reminder.isRepeat() ? 1 : 0);
            values.put(COLUMN_USER_EMAIL, userEmail);
            values.put(COLUMN_DOSAGE, reminder.getDosage());
            values.put(COLUMN_DAYS, reminder.getDays());

            long id = db.insertOrThrow(TABLE_REMINDERS, null, values);
            db.setTransactionSuccessful();
            return id;
        } catch (SQLException e) {
            Log.e(TAG, "Error adding reminder", e);
            return -1;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    @SuppressLint("Range")
    public Reminder getReminder(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_REMINDERS,
                    new String[]{COLUMN_REMINDER_ID, COLUMN_TITLE, COLUMN_TIME,
                            COLUMN_DATE, COLUMN_REPEAT, COLUMN_DOSAGE, COLUMN_DAYS, COLUMN_USER_EMAIL},
                    COLUMN_REMINDER_ID + " = ?",
                    new String[]{String.valueOf(id)},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                Reminder reminder = new Reminder(
                        cursor.getLong(cursor.getColumnIndex(COLUMN_REMINDER_ID)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_TIME)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_DATE)),
                        cursor.getInt(cursor.getColumnIndex(COLUMN_REPEAT)) == 1
                );
                reminder.setDosage(cursor.getString(cursor.getColumnIndex(COLUMN_DOSAGE)));
                reminder.setDays(cursor.getString(cursor.getColumnIndex(COLUMN_DAYS)));
                reminder.setUserEmail(cursor.getString(cursor.getColumnIndex(COLUMN_USER_EMAIL)));
                return reminder;
            }
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    @SuppressLint("Range")
    public List<Reminder> getAllReminders(String userEmail) {
        List<Reminder> reminders = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_REMINDERS,
                    new String[]{COLUMN_REMINDER_ID, COLUMN_TITLE, COLUMN_TIME,
                            COLUMN_DATE, COLUMN_REPEAT, COLUMN_DOSAGE, COLUMN_DAYS},
                    COLUMN_USER_EMAIL + " = ?",
                    new String[]{userEmail},
                    null, null, COLUMN_TIME + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    @SuppressLint("Range") Reminder reminder = new Reminder(
                            cursor.getLong(cursor.getColumnIndex(COLUMN_REMINDER_ID)),
                            cursor.getString(cursor.getColumnIndex(COLUMN_TITLE)),
                            cursor.getString(cursor.getColumnIndex(COLUMN_TIME)),
                            cursor.getString(cursor.getColumnIndex(COLUMN_DATE)),
                            cursor.getInt(cursor.getColumnIndex(COLUMN_REPEAT)) == 1
                    );
                    reminder.setDosage(cursor.getString(cursor.getColumnIndex(COLUMN_DOSAGE)));
                    reminder.setDays(cursor.getString(cursor.getColumnIndex(COLUMN_DAYS)));
                    reminder.setUserEmail(userEmail);
                    reminders.add(reminder);
                } while (cursor.moveToNext());
            }
            return reminders;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }
    }

    public int updateReminder(Reminder reminder) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_TITLE, reminder.getTitle());
            values.put(COLUMN_TIME, reminder.getTime());
            values.put(COLUMN_DATE, reminder.getDate());
            values.put(COLUMN_REPEAT, reminder.isRepeat() ? 1 : 0);
            values.put(COLUMN_DOSAGE, reminder.getDosage());
            values.put(COLUMN_DAYS, reminder.getDays());

            int rowsAffected = db.update(TABLE_REMINDERS, values,
                    COLUMN_REMINDER_ID + " = ?",
                    new String[]{String.valueOf(reminder.getId())});

            db.setTransactionSuccessful();
            return rowsAffected;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public void deleteReminder(int reminderId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_REMINDERS,
                    COLUMN_REMINDER_ID + " = ?",
                    new String[]{String.valueOf(reminderId)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }
}