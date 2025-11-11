package com.example.medicinereminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ReminderDetailActivity extends AppCompatActivity {
    private Reminder reminder;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_detail);

        db = DatabaseHelper.getInstance(this);

        long reminderId = getIntent().getLongExtra("reminderId", -1);
        if (reminderId == -1) {
            finish();
            return;
        }

        reminder = db.getReminder(reminderId);
        if (reminder == null) {
            finish();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(reminder.getTitle());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvMedicineName = findViewById(R.id.tv_medicine_name);
        TextView tvDosage = findViewById(R.id.tv_dosage);
        TextView tvTime = findViewById(R.id.tv_time);
        TextView tvDays = findViewById(R.id.tv_days);

        tvMedicineName.setText(reminder.getTitle());
        tvTime.setText(reminder.getTime());
        tvDays.setText(reminder.isRepeat() ? "Repeating" : "One-time");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.btn_nav_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.nav_home) {
            deleteReminder();
            return true;
        } else if (item.getItemId() == R.id.nav_profile) {
            editReminder();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void deleteReminder() {
        cancelAlarm(reminder);

        db.deleteReminder((int) reminder.getId());
        Toast.makeText(this, "Reminder deleted", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void editReminder() {
        Intent intent = new Intent(this, AddReminderActivity.class);
        intent.putExtra("reminderId", reminder.getId());
        startActivity(intent);
        finish();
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
}