package com.example.basicandroid.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.Expense;
import com.example.basicandroid.utils.IconUtils;
import com.example.basicandroid.view.ExpenseDetailActivity;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private List<Expense> expenseList;
    private DBHelper dbHelper;
    private int userId;

    // Định nghĩa 2 loại View Type
    private static final int TYPE_NORMAL = 0;
    private static final int TYPE_RECURRING = 1;

    public ExpenseAdapter(List<Expense> expenseList, DBHelper dbHelper, int userId) {
        this.expenseList = expenseList;
        this.dbHelper = dbHelper;
        this.userId = userId;
    }

    // --- BƯỚC 1: XÁC ĐỊNH LOẠI ITEM (ĐỊNH KỲ HAY THƯỜNG) ---
    @Override
    public int getItemViewType(int position) {
        Expense expense = expenseList.get(position);
        if (expense.isRecurring()) {
            return TYPE_RECURRING; // Dùng layout có Status
        } else {
            return TYPE_NORMAL;    // Dùng layout thường (cân đối)
        }
    }

    // --- BƯỚC 2: CHỌN LAYOUT XML TƯƠNG ỨNG ---
    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View view;

        if (viewType == TYPE_RECURRING) {
            // Nạp layout có Status (list_item_expense_active.xml)
            // (Giả sử bạn đã đặt tên file XML mới là list_item_expense_active)
            view = inflater.inflate(R.layout.list_item_expense_actitve, parent, false);
        } else {
            // Nạp layout thường (list_item_expense.xml)
            view = inflater.inflate(R.layout.list_item_expense, parent, false);
        }

        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);

        // --- 1. Gán dữ liệu CHUNG (Tên, Tiền, Icon) ---
        String categoryName = "N/A";
        if (expense.getCategoryId() > 0) {
            Category category = dbHelper.getCategoryById(expense.getCategoryId());
            if (category != null) {
                categoryName = category.getName();
            }
        }

        holder.tvCategoryName.setText(categoryName);
        holder.tvAmount.setText(formatCurrency(expense.getAmount()));
        holder.tvAmount.setTextColor(Color.parseColor("#E53935"));
        holder.ivCategoryIcon.setImageResource(IconUtils.getIconResourceId(categoryName));

        // --- 2. XỬ LÝ RIÊNG CHO ĐỊNH KỲ (STATUS) ---
        // Chỉ xử lý nếu ViewHolder này CÓ chứa tvStatus (tức là layout active)
        if (holder.tvStatus != null) {
            // Logic Active/Expired
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String today = sdf.format(new Date());
            String endDate = expense.getEndDate();

            if (endDate != null && endDate.compareTo(today) < 0) {
                holder.tvStatus.setText("EXPIRED");
                holder.tvStatus.setTextColor(Color.RED);
                holder.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"));
                holder.itemView.setAlpha(0.6f);
            } else {
                holder.tvStatus.setText("ACTIVE");
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
                holder.tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"));
                holder.itemView.setAlpha(1.0f);
            }
            holder.tvStatus.setVisibility(View.VISIBLE); // Luôn hiện vì đây là layout active
        } else {
            // Nếu là layout thường, đảm bảo độ mờ là 100%
            holder.itemView.setAlpha(1.0f);
        }

        // --- 3. Sự kiện Click ---
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, ExpenseDetailActivity.class);
            intent.putExtra("EXPENSE_ID", expense.getExpenseId());
            intent.putExtra("USER_ID", this.userId);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    private String formatCurrency(double amount) {
        Locale localeVN = new Locale("vi", "VN");
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(localeVN);
        return currencyFormatter.format(-Math.abs(amount));
    }

    // --- VIEWHOLDER ---
    public static class ExpenseViewHolder extends RecyclerView.ViewHolder {

        TextView tvCategoryName, tvAmount;
        TextView tvStatus; // Có thể null nếu là layout thường
        ImageView ivCategoryIcon, ivArrow;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);

            // Các view này layout nào cũng có
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            ivArrow = itemView.findViewById(R.id.ivArrow);

            // View này chỉ layout Active mới có, layout thường sẽ trả về null
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}