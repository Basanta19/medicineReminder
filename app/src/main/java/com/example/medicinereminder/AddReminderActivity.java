package com.example.medicinereminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddReminderActivity extends AppCompatActivity {
    private EditText etMedicineName, etDosage;
    private TimePicker timePicker;
    private CheckBox cbMonday, cbTuesday, cbWednesday, cbThursday, cbFriday, cbSaturday, cbSunday;
    private Button btnSave;
    private DatabaseHelper db;
    private Reminder existingReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reminder);

        db = DatabaseHelper.getInstance(this);

        etMedicineName = findViewById(R.id.et_medicine_name);
        etDosage = findViewById(R.id.et_dosage);
        timePicker = findViewById(R.id.time_picker);
        cbMonday = findViewById(R.id.cb_monday);
        cbTuesday = findViewById(R.id.cb_tuesday);
        cbWednesday = findViewById(R.id.cb_wednesday);
        cbThursday = findViewById(R.id.cb_thursday);
        cbFriday = findViewById(R.id.cb_friday);
        cbSaturday = findViewById(R.id.cb_saturday);
        cbSunday = findViewById(R.id.cb_sunday);
        btnSave = findViewById(R.id.btn_save);

        timePicker.setIs24HourView(true);

        long reminderId = getIntent().getLongExtra("reminderId", -1);
        if (reminderId != -1) {
            existingReminder = db.getReminder(reminderId);
            if (existingReminder != null) {
                populateFields(existingReminder);
            }
        }

        btnSave.setOnClickListener(v -> saveReminder());
    }

    private void populateFields(Reminder reminder) {
        etMedicineName.setText(reminder.getTitle());
        etDosage.setText(reminder.getDosage());

        String[] timeParts = reminder.getTime().split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);
        timePicker.setHour(hour);
        timePicker.setMinute(minute);

        // Set the day checkboxes
        if (reminder.getDays() != null) {
            String days = reminder.getDays();
            cbMonday.setChecked(days.contains("Mon"));
            cbTuesday.setChecked(days.contains("Tue"));
            cbWednesday.setChecked(days.contains("Wed"));
            cbThursday.setChecked(days.contains("Thu"));
            cbFriday.setChecked(days.contains("Fri"));
            cbSaturday.setChecked(days.contains("Sat"));
            cbSunday.setChecked(days.contains("Sun"));
        }
    }

    private void saveReminder() {
        String medicineName = etMedicineName.getText().toString().trim();
        String dosage = etDosage.getText().toString().trim();

        if (medicineName.isEmpty()) {
            etMedicineName.setError("Medicine name required");
            etMedicineName.requestFocus();
            return;
        }

        if (dosage.isEmpty()) {
            etDosage.setError("Dosage required");
            etDosage.requestFocus();
            return;
        }

        StringBuilder daysBuilder = new StringBuilder();
        if (cbMonday.isChecked()) daysBuilder.append("Mon,");
        if (cbTuesday.isChecked()) daysBuilder.append("Tue,");
        if (cbWednesday.isChecked()) daysBuilder.append("Wed,");
        if (cbThursday.isChecked()) daysBuilder.append("Thu,");
        if (cbFriday.isChecked()) daysBuilder.append("Fri,");
        if (cbSaturday.isChecked()) daysBuilder.append("Sat,");
        if (cbSunday.isChecked()) daysBuilder.append("Sun,");

        String days = daysBuilder.toString();
        if (days.endsWith(",")) {
            days = days.substring(0, days.length() - 1);
        }
        if (days.isEmpty()) {
            days = "Once";
        }

        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        String time = String.format("%02d:%02d", hour, minute);

        Calendar calendar = Calendar.getInstance();
        String date = String.format("%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));

        boolean repeat = cbMonday.isChecked() || cbTuesday.isChecked() ||
                cbWednesday.isChecked() || cbThursday.isChecked() ||
                cbFriday.isChecked() || cbSaturday.isChecked() ||
                cbSunday.isChecked();


        SharedPreferences prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("user_email", null);
        if (userEmail == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Reminder reminder = new Reminder();
        reminder.setTitle(medicineName);
        reminder.setTime(time);
        reminder.setDate(date);
        reminder.setRepeat(repeat);
        reminder.setUserEmail(userEmail);
        reminder.setDosage(dosage);
        reminder.setDays(days);

        if (existingReminder != null) {
            reminder.setId(existingReminder.getId());
            int rowsAffected = db.updateReminder(reminder);
            if (rowsAffected > 0) {
                cancelAlarm(existingReminder);
                setAlarm(reminder);
                Toast.makeText(this, "Reminder updated", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error updating reminder", Toast.LENGTH_SHORT).show();
            }
        } else {
            long id = db.addReminder(reminder, userEmail);
            if (id != -1) {
                reminder.setId(id);
                setAlarm(reminder);
                Toast.makeText(this, "Reminder saved", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error saving reminder", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cancelAlarm(Reminder reminder) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }

    private void setAlarm(Reminder reminder) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("title", reminder.getTitle());
        intent.putExtra("time", reminder.getTime());
        intent.putExtra("reminderId", (int) reminder.getId());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (int) reminder.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String[] timeParts = reminder.getTime().split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        if (reminder.isRepeat()) {

            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent);
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent);
            } else {
                alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent);
            }
        }
    }
}