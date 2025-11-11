package com.example.medicinereminder;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class HomeFragment extends Fragment {
    private TextView tvUserName;
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private ReminderAdapter reminderAdapter;
    private FloatingActionButton fab;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvUserName = view.findViewById(R.id.tv_user_name);
        recyclerView = view.findViewById(R.id.recycler_view);
        fab = view.findViewById(R.id.fab);
        dbHelper = DatabaseHelper.getInstance(requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reminderAdapter = new ReminderAdapter();
        recyclerView.setAdapter(reminderAdapter);

        loadUserData();
        loadReminders();

        fab.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddReminderActivity.class);
            startActivityForResult(intent, 1);
        });

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            loadReminders();
        }
    }

    private void loadUserData() {
        try {
            SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
            String userEmail = prefs.getString("user_email", null);

            if (userEmail != null) {
                User user = dbHelper.getUser(userEmail);
                if (user != null && user.getName() != null && !user.getName().isEmpty()) {
                    tvUserName.setText(user.getName());
                } else {
                    tvUserName.setText("User");
                    Log.e("HomeFragment", "User data incomplete for email: " + userEmail);
                }
            } else {
                tvUserName.setText("Guest");
                Log.e("HomeFragment", "No user email in SharedPreferences");
            }
        } catch (Exception e) {
            Log.e("HomeFragment", "Error loading user data", e);
            tvUserName.setText("User");
        }
    }

    private void loadReminders() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        String userEmail = prefs.getString("user_email", null);

        if (userEmail != null) {
            List<Reminder> reminders = dbHelper.getAllReminders(userEmail);
            reminderAdapter.setReminders(reminders);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserData();
        loadReminders();
    }

    private class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {
        private List<Reminder> reminders;

        public void setReminders(List<Reminder> reminders) {
            this.reminders = reminders;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_reminder, parent, false);
            return new ReminderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
            Reminder reminder = reminders.get(position);
            holder.bind(reminder);
        }

        @Override
        public int getItemCount() {
            return reminders != null ? reminders.size() : 0;
        }

        class ReminderViewHolder extends RecyclerView.ViewHolder {
            private final TextView tvTitle, tvTime, tvDosage, tvDays;
            private final ImageButton btnDelete;

            public ReminderViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_title);
                tvTime = itemView.findViewById(R.id.tv_time);
                tvDosage = itemView.findViewById(R.id.tv_dosage);
                tvDays = itemView.findViewById(R.id.tv_days);
                btnDelete = itemView.findViewById(R.id.btn_delete);

                btnDelete.setOnClickListener(v -> {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Reminder reminder = reminders.get(position);
                        dbHelper.deleteReminder((int) reminder.getId());
                        reminders.remove(position);
                        notifyItemRemoved(position);

                        Snackbar.make(recyclerView, "Reminder deleted", Snackbar.LENGTH_LONG)
                                .setAction("UNDO", view -> {
                                    dbHelper.addReminder(reminder, reminder.getUserEmail());
                                    reminders.add(position, reminder);
                                    notifyItemInserted(position);
                                    recyclerView.scrollToPosition(position);
                                })
                                .show();
                    }
                });
            }

            public void bind(Reminder reminder) {
                if (reminder != null) {
                    tvTitle.setText(reminder.getTitle() != null ? reminder.getTitle() : "");
                    tvDosage.setText("Dosage: " + (reminder.getDosage() != null ? reminder.getDosage() : ""));
                    tvTime.setText("Time: " + (reminder.getTime() != null ? reminder.getTime() : ""));
                    tvDays.setText("Days: " + formatDays(reminder.getDays()));
                }

                itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(getActivity(), AddReminderActivity.class);
                    intent.putExtra("reminderId", reminder.getId());
                    startActivityForResult(intent, 1);
                });
            }

            private String formatDays(String days) {
                if (days == null || days.isEmpty()) return "Once";
                if (days.equals("Mon,Tue,Wed,Thu,Fri,Sat,Sun")) return "Daily";
                return days;
            }
        }
    }
}