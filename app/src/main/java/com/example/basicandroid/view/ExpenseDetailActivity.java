package com.example.basicandroid.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.Expense;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ExpenseDetailActivity extends AppCompatActivity {

    // Views
    private ImageView ivBack, ivShare, ivEdit, ivDelete;
    private ImageView ivCategoryIcon;
    private TextView tvCategoryName, tvAmount, tvDateTime, tvDescription;

    // Database
    private DBHelper dbHelper;
    private int currentUserId = -1;
    private int expenseId = -1;
    private Expense currentExpense; // Chi tiêu đang xem

    // Formatters
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat uiDateFormat = new SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault());
    private final Locale localeVN = new Locale("vi", "VN");

    // --- 1. THÊM 2 FORMATTER MỚI CHO NGÀY ĐỊNH KỲ ---
    private final SimpleDateFormat dbDateOnlyFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat uiDateOnlyFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_detail);

        dbHelper = new DBHelper(this);

        currentUserId = getIntent().getIntExtra("USER_ID", -1);
        expenseId = getIntent().getIntExtra("EXPENSE_ID", -1);

        if (currentUserId == -1 || expenseId == -1) {
            Toast.makeText(this, "Error: No spending found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        initListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenseData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        ivShare = findViewById(R.id.ivShare);
        ivEdit = findViewById(R.id.ivEdit);
        ivDelete = findViewById(R.id.ivDelete);

        ivCategoryIcon = findViewById(R.id.ivCategoryIcon);
        tvCategoryName = findViewById(R.id.tvCategoryName);
        tvAmount = findViewById(R.id.tvAmount);
        tvDateTime = findViewById(R.id.tvDateTime);
        tvDescription = findViewById(R.id.tvDescription);
    }

    private void initListeners() {
        ivBack.setOnClickListener(v -> finish());
        ivShare.setOnClickListener(v -> shareExpense());
        ivEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ExpenseDetailActivity.this, EditExpenseActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("EXPENSE_ID", expenseId);
            startActivity(intent);
        });
        ivDelete.setOnClickListener(v -> showDeleteConfirmationDialog());
    }


    // --- 2. SỬA TOÀN BỘ HÀM NÀY ---
    private void loadExpenseData() {

        // 2a. SỬA LỖI CRASH: Dùng hàm CSDL mới
        List<Expense> allExpenses = dbHelper.getExpensesForPeriod(currentUserId, "%"); // Lấy tất cả chi tiêu

        // 2b. Lặp để tìm đúng chi tiêu
        for (Expense e : allExpenses) {
            if (e.getExpenseId() == expenseId) {
                currentExpense = e;
                break;
            }
        }

        if (currentExpense == null) {
            Toast.makeText(this, "Error: The expense may have been deleted.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- (Phần gán Số tiền và Ghi chú giữ nguyên) ---

        // 1. Số tiền
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(localeVN);
        tvAmount.setText(currencyFormatter.format(-Math.abs(currentExpense.getAmount())));

        // 2. Ghi chú
        if (currentExpense.getDescription() != null && !currentExpense.getDescription().isEmpty()) {
            tvDescription.setText(currentExpense.getDescription());
            tvDescription.setTextColor(Color.BLACK);
        } else {
            tvDescription.setText("(No notes)");
            tvDescription.setTextColor(Color.GRAY);
        }

        // --- 2c. SỬA LOGIC NGÀY THÁNG (ĐỂ HỖ TRỢ ĐỊNH KỲ) ---
        try {
            if (currentExpense.isRecurring()) {
                // --- Đây là chi tiêu ĐỊNH KỲ ---
                String dbStartDateStr = currentExpense.getStartDate();
                String dbEndDateStr = currentExpense.getEndDate();

                // Chuyển "yyyy-MM-dd" -> "dd/MM/yyyy"
                String uiStartDate = uiDateOnlyFormat.format(dbDateOnlyFormat.parse(dbStartDateStr));
                String uiEndDate = uiDateOnlyFormat.format(dbDateOnlyFormat.parse(dbEndDateStr));

                // Set text kết hợp
                tvDateTime.setText(uiStartDate + "  -  " + uiEndDate);

                // Đổi icon (Cần file ic_recurring.xml)

            } else {
                // --- Đây là chi tiêu 1 LẦN (Logic cũ) ---
                String dbDateStr = currentExpense.getDate();
                tvDateTime.setText(uiDateFormat.format(dbDateFormat.parse(dbDateStr)));
                // Đảm bảo icon là lịch
            }
        } catch (ParseException | NullPointerException e) {
            Log.e("DetailActivity", "Date parse error", e);
            tvDateTime.setText("(Unknown date)");
        }

        // 4. Danh mục và Icon (Giữ nguyên logic của bạn)
        Category category = dbHelper.getCategoryById(currentExpense.getCategoryId());
        if (category != null) {
            tvCategoryName.setText(category.getName());
            String categoryName = category.getName();

            if (categoryName.equals("Food")) {
                ivCategoryIcon.setImageResource(R.drawable.food);
            } else if (categoryName.equals("Transportation")) {
                ivCategoryIcon.setImageResource(R.drawable.transportation);
            } else if (categoryName.equals("Education")) {
                ivCategoryIcon.setImageResource(R.drawable.education1);
            } else if (categoryName.equals("Water")) {
                ivCategoryIcon.setImageResource(R.drawable.drop);
            } else if (categoryName.equals("Entertainment")) {
                ivCategoryIcon.setImageResource(R.drawable.cinema);
            } else if (categoryName.equals("Electricity")) {
                ivCategoryIcon.setImageResource(R.drawable.elec_home);
            } else if (categoryName.equals("Rent")) {
                ivCategoryIcon.setImageResource(R.drawable.rent);
            }else if (categoryName.equals("Shopping")) {
                ivCategoryIcon.setImageResource(R.drawable.shopping);
            } else if (categoryName.equals("Internet")) {
                ivCategoryIcon.setImageResource(R.drawable.internet);
            } else if (categoryName.equals("Saving")) {
                ivCategoryIcon.setImageResource(R.drawable.savings);
            }else {
                ivCategoryIcon.setImageResource(R.drawable.ic_category_default);
            }
        } else {
            tvCategoryName.setText("Uncategorized");
            ivCategoryIcon.setImageResource(R.drawable.ic_category_default);
        }
    }

    /**
     * Hiển thị hộp thoại xác nhận trước khi xóa
     */
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm deletion")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteExpense();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setIcon(R.drawable.ic_delete)
                .show();
    }

    /**
     * Gọi DBHelper để xóa chi tiêu
     */
    private void deleteExpense() {
        if (currentExpense == null) return;

        boolean success = dbHelper.deleteExpense(currentExpense.getExpenseId(), currentUserId);

        if (success) {
            Toast.makeText(this, "Expenses deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error: Unable to delete expense", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Tạo Intent chia sẻ đơn giản
     */
    private void shareExpense() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareBody = String.format("Expense: %s\nAmount: %s\nDay: %s",
                tvCategoryName.getText(), tvAmount.getText(), tvDateTime.getText());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(shareIntent, "Expense"));
    }
}