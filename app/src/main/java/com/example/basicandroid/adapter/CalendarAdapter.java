package com.example.basicandroid.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder> {

    private final ArrayList<LocalDate> days;
    private final OnDayClickListener onDayClickListener;
    private LocalDate selectedDate; // Ngày được chọn (do Activity cập nhật)
    private YearMonth currentMonth; // Tháng đang hiển thị

    public CalendarAdapter(ArrayList<LocalDate> days, OnDayClickListener onDayClickListener) {
        this.days = days;
        this.onDayClickListener = onDayClickListener;
    }

    // Hàm này được Activity gọi trong updateUI() để cập nhật ngày đã chọn
    public void setDays(ArrayList<LocalDate> days, LocalDate selectedDate) {
        this.days.clear();
        this.days.addAll(days);
        this.selectedDate = selectedDate; // Adapter đã biết ngày nào được chọn
        this.currentMonth = YearMonth.from(selectedDate);
    }
    public void updateSelectedDate(LocalDate selectedDate) {
        this.selectedDate = selectedDate;
    }
    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view = inflater.inflate(R.layout.calendar_day_cell, parent, false);
        return new CalendarViewHolder(view, onDayClickListener, days);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        LocalDate date = days.get(position);

        if (date == null) {
            holder.dayOfMonth.setText("");
        } else {
            holder.dayOfMonth.setText(String.valueOf(date.getDayOfMonth()));

            YearMonth cellMonth = YearMonth.from(date);

            // 1. Tô màu ngày của tháng khác (màu xám)
            if (cellMonth.equals(currentMonth)) {
                holder.dayOfMonth.setTextColor(Color.BLACK);
            } else {
                holder.dayOfMonth.setTextColor(Color.LTGRAY);
            }

            // --- 2. LOGIC TÔ MÀU (BÔI ĐEN) NẰM Ở ĐÂY ---
            if (date.equals(selectedDate)) {
                // Nếu ngày này là ngày được chọn -> Bôi nền xanh, chữ trắng
                holder.parentView.setBackgroundResource(R.drawable.calendar_selected_bg);
                holder.dayOfMonth.setTextColor(Color.WHITE);
            } else {
                // Nếu không phải -> Xóa nền
                holder.parentView.setBackgroundResource(0);

                // 3. Tô màu ngày hôm nay (nếu nó không được chọn)
                if (date.equals(LocalDate.now())) {
                    holder.dayOfMonth.setTextColor(Color.parseColor("#4CAF50")); // Màu xanh lá
                } else if (!cellMonth.equals(currentMonth)) {
                    holder.dayOfMonth.setTextColor(Color.LTGRAY); // Giữ màu xám
                } else {
                    holder.dayOfMonth.setTextColor(Color.BLACK); // Giữ màu đen
                }
            }
        }
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    public interface OnDayClickListener {
        void onDayClick(LocalDate date);
    }

    // ViewHolder
    public static class CalendarViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public final TextView dayOfMonth;
        public final View parentView; // View cha để bôi nền
        private final OnDayClickListener onDayClickListener;
        private final ArrayList<LocalDate> days;

        public CalendarViewHolder(@NonNull View itemView, OnDayClickListener onDayClickListener, ArrayList<LocalDate> days) {
            super(itemView);
            parentView = itemView; // Lấy cả ô
            dayOfMonth = itemView.findViewById(R.id.cellDayText);
            this.onDayClickListener = onDayClickListener;
            this.days = days;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            onDayClickListener.onDayClick(days.get(getAdapterPosition()));
        }
    }
}