package com.example.basicandroid.view; // (Hoặc thư mục adapter của bạn)

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.basicandroid.R;
import com.example.basicandroid.model.MonthlyCategoryReport;
import com.example.basicandroid.utils.IconUtils;

import java.text.NumberFormat; // <-- Thêm import
import java.util.List;
import java.util.Locale; // <-- Thêm import

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private Context context;
    private List<MonthlyCategoryReport> reportList;
    private NumberFormat currencyFormatter; // <-- THÊM: Biến định dạng tiền

    public ReportAdapter(Context context, List<MonthlyCategoryReport> reportList) {
        this.context = context;
        this.reportList = reportList;
        // THÊM: Khởi tạo bộ định dạng tiền tệ VNĐ
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_row, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        MonthlyCategoryReport item = reportList.get(position);
        int rank = position + 1;

        // 1. Gán Hạng (1., 2., 3.)
        holder.tvRankNumber.setText(rank + ".");

        // 2. Gán Tên Danh mục
        holder.tvCategoryName.setText(item.getCategoryName());

        // 3. Gán Icon Hạng
        switch (rank) {
            case 1:
                holder.tvRankIcon.setText("🥇");
                break;
            case 2:
                holder.tvRankIcon.setText("🥈");
                break;
            case 3:
                holder.tvRankIcon.setText("🥉");
                break;
            default:
                holder.tvRankIcon.setText("🏅"); // Hạng 4, 5
                break;
        }

        // 4. Gán SỐ TIỀN (Giữ nguyên)
        double amount = item.getTotalAmount();
        String formattedAmount = currencyFormatter.format(amount);
        holder.tvCategoryAmount.setText(formattedAmount);

        // 5. CÀI ĐẶT CLICK (ĐÃ SỬA LẠI)
        holder.itemView.setOnClickListener(v -> {
            // Tạo Intent để mở màn hình Chi tiết
            Intent intent = new Intent(context, ReportDetailsAdminActivity.class);

            // Gửi 3 thông tin quan trọng qua Intent
            intent.putExtra("categoryId", item.getCategoryId());
            intent.putExtra("categoryName", item.getCategoryName());
            intent.putExtra("budgetMonth", item.getBudgetMonth());

            // Mở Activity mới
            context.startActivity(intent);
        });

        // ===== 6. GÁN ICON DANH MỤC (CODE MỚI) =====
        holder.imgCategoryIcon.setImageResource(
                IconUtils.getIconResourceId(item.getCategoryName())
        );
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    // Lớp ViewHolder (Giữ nguyên)
    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvRankIcon, tvRankNumber, tvCategoryName, tvCategoryAmount;
        ImageView imgCategoryIcon; // <-- THÊM DÒNG NÀY

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRankIcon = itemView.findViewById(R.id.tvRankIcon);
            tvRankNumber = itemView.findViewById(R.id.tvRankNumber);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvCategoryAmount = itemView.findViewById(R.id.tvCategoryAmount);
            imgCategoryIcon = itemView.findViewById(R.id.imgCategoryIcon); // <-- THÊM DÒNG NÀY
        }
    }
}