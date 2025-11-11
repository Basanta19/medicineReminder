package com.example.medicinereminder;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment {

    private TextView monthYearText;
    private RecyclerView calendarRecyclerView;
    private Calendar currentCalendar = Calendar.getInstance();
    private HashSet<String> holidays = new HashSet<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calender, container, false);

        initializeHolidays();

        monthYearText = view.findViewById(R.id.tv_month_year);
        calendarRecyclerView = view.findViewById(R.id.calendar_grid);
        ImageButton previousButton = view.findViewById(R.id.btn_previous);
        ImageButton nextButton = view.findViewById(R.id.btn_next);

        setupCalendar();

        previousButton.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            setupCalendar();
        });

        nextButton.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            setupCalendar();
        });

        return view;
    }

    private void initializeHolidays() {
        holidays.addAll(Arrays.asList(
                "01-01",
                "01-26",
                "03-25",
                "08-15",
                "10-02",
                "12-25"
        ));
    }

    private void setupCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        monthYearText.setText(sdf.format(currentCalendar.getTime()));

        List<Date> daysInMonth = getDaysInMonth(currentCalendar);
        Log.d("CalendarDebug", "Days count: " + daysInMonth.size());

        CalendarAdapter adapter = new CalendarAdapter(daysInMonth);
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 7));
        calendarRecyclerView.setAdapter(adapter);
        calendarRecyclerView.setHasFixedSize(true);
    }

    private List<Date> getDaysInMonth(Calendar calendar) {
        List<Date> days = new ArrayList<>();
        Calendar cal = (Calendar) calendar.clone();
        cal.set(Calendar.DAY_OF_MONTH, 1);

        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 1; i < firstDayOfWeek; i++) {
            days.add(null);
        }

        for (int i = 1; i <= daysInMonth; i++) {
            cal.set(Calendar.DAY_OF_MONTH, i);
            days.add(cal.getTime());
        }

        while (days.size() < 42) {
            days.add(null);
        }

        return days;
    }

    private boolean isHoliday(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd", Locale.getDefault());
        return holidays.contains(sdf.format(date));
    }

    private class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {

        private final List<Date> days;

        CalendarAdapter(List<Date> days) {
            this.days = days;
        }

        @NonNull
        @Override
        public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_calender_day, parent, false);
            return new CalendarViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
            Date date = days.get(position);

            if (date == null) {
                holder.dayText.setText("");
                holder.dayText.setBackground(null);
                holder.holidayIndicator.setVisibility(View.GONE);
            } else {
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                int day = cal.get(Calendar.DAY_OF_MONTH);
                holder.dayText.setText(String.valueOf(day));

                Calendar today = Calendar.getInstance();
                boolean isToday = cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                        cal.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                        cal.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH);

                boolean isHoliday = isHoliday(date);

                if (isToday) {
                    holder.dayText.setBackgroundResource(R.drawable.circle_background);
                    holder.dayText.setTextColor(Color.WHITE);
                } else {
                    holder.dayText.setBackground(null);
                    if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY ||
                            cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
                        holder.dayText.setTextColor(Color.RED);
                    } else {
                        holder.dayText.setTextColor(Color.BLACK);
                    }
                }

                holder.holidayIndicator.setVisibility(isHoliday ? View.VISIBLE : View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return days.size();
        }

        class CalendarViewHolder extends RecyclerView.ViewHolder {
            TextView dayText;
            View holidayIndicator;

            CalendarViewHolder(@NonNull View itemView) {
                super(itemView);
                dayText = itemView.findViewById(R.id.day_text);
                holidayIndicator = itemView.findViewById(R.id.holiday_indicator);
            }
        }
    }
}