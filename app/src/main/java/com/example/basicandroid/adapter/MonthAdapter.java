package com.example.basicandroid.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.basicandroid.R;
import java.util.List;

public class MonthAdapter extends RecyclerView.Adapter<MonthAdapter.MonthViewHolder> {

    private Context context;
    private List<String> months;
    private int selectedPosition = 0; // Mặc định chọn vị trí 0
    private OnMonthClickListener listener;

    // Interface để gửi sự kiện click ra ngoài
    public interface OnMonthClickListener {
        void onMonthClick(int position);
    }

    public MonthAdapter(Context context, List<String> months, OnMonthClickListener listener) {
        this.context = context;
        this.months = months;
        this.listener = listener;
    }

    // Hàm để set vị trí chọn (dùng khi mới vào màn hình hoặc bấm Next/Prev year)
    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MonthViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_month_selection, parent, false);
        return new MonthViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MonthViewHolder holder, int position) {
        holder.tvMonthName.setText(months.get(position));

        // Logic đổi màu: Nếu được chọn thì Xanh, không thì Xám
        if (selectedPosition == position) {
            holder.tvMonthName.setTextColor(Color.parseColor("#4CAF50")); // Màu xanh lá (Primary)
            holder.viewUnderline.setVisibility(View.VISIBLE);
        } else {
            holder.tvMonthName.setTextColor(Color.parseColor("#999999")); // Màu xám
            holder.viewUnderline.setVisibility(View.INVISIBLE);
        }

        // Bắt sự kiện click
        holder.itemView.setOnClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            notifyDataSetChanged(); // Cập nhật lại giao diện
            if (listener != null) {
                listener.onMonthClick(selectedPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return months.size();
    }

    public static class MonthViewHolder extends RecyclerView.ViewHolder {
        TextView tvMonthName;
        View viewUnderline;

        public MonthViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMonthName = itemView.findViewById(R.id.tvMonthName);
            viewUnderline = itemView.findViewById(R.id.viewUnderline);
        }
    }
}