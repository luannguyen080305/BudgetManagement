package com.example.basicandroid.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Expense;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ViewBudgetActivity extends AppCompatActivity {

    private DBHelper dbHelper;

    // Views
    private TextView tvHeaderGreeting, tvBreadcrumbCategory, tvBudgetTitle, tvBudgetMonth;
    private TextView tvMonthlyBudget, tvRemainingBudget, tvUsedBudget;
    private TextView btnMyBudgets;
    private LinearLayout btnExit, expenseListContainer;

    // Dữ liệu
    private int userId;
    private int categoryId;
    private String categoryName;
    private String budgetMonth;
    private String loggedInUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_budget);

        dbHelper = new DBHelper(this);

        // 1. Lấy dữ liệu
        if (!getIntentData()) {
            Toast.makeText(this, "Error: Missing data.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2. Ánh xạ Views
        initializeViews();

        // 3. Cài đặt Nút bấm
        setupStaticListeners();

        // 4. Tải và hiển thị
        loadAndDisplayData();
    }

    private boolean getIntentData() {
        Intent intent = getIntent();
        userId = intent.getIntExtra("userId", -1);
        categoryId = intent.getIntExtra("categoryId", -1);
        categoryName = intent.getStringExtra("categoryName");
        budgetMonth = intent.getStringExtra("budgetMonth");
        loggedInUsername = intent.getStringExtra("username"); // Lấy từ StudentActivity

        return userId != -1 && categoryId != -1 && categoryName != null && budgetMonth != null;
    }

    private void initializeViews() {
        // Header & Breadcrumb
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);
        btnMyBudgets = findViewById(R.id.btnMyBudgets);
        tvBreadcrumbCategory = findViewById(R.id.tvBreadcrumbCategory);
        btnExit = findViewById(R.id.btnExit);

        // Card Details
        tvBudgetTitle = findViewById(R.id.tvBudgetTitle);
        tvBudgetMonth = findViewById(R.id.tvBudgetMonth);
        tvMonthlyBudget = findViewById(R.id.tvMonthlyBudget);
        tvRemainingBudget = findViewById(R.id.tvRemainingBudget);
        tvUsedBudget = findViewById(R.id.tvUsedBudget);

        // Expense List Container
        expenseListContainer = findViewById(R.id.expenseListContainer);
    }

    private void setupStaticListeners() {
        btnMyBudgets.setOnClickListener(v -> finish()); // Quay lại màn hình list
        btnExit.setOnClickListener(v -> finish());
    }

    private void loadAndDisplayData() {
        // --- 1. Đặt các tiêu đề ---
        if (loggedInUsername != null) {
            tvHeaderGreeting.setText("Hello, " + loggedInUsername);
        }
        tvBreadcrumbCategory.setText(categoryName);
        tvBudgetTitle.setText("Budget Details: " + categoryName);
        tvBudgetMonth.setText(formatMonth(budgetMonth));

        // --- 2. Lấy dữ liệu từ DB ---
        // Lấy danh sách chi tiêu (hàm bạn đã cung cấp)
        List<Expense> expenseList = dbHelper.getExpensesForBudget(userId, categoryId, budgetMonth);

        // Lấy ngân sách gốc (hàm mới ở Bước 3)
        double monthlyBudget = dbHelper.getMonthlyBudget(userId, categoryId, budgetMonth);

        // --- 3. Tính toán ---
        double totalSpent = 0;
        for (Expense expense : expenseList) {
            totalSpent += expense.getAmount();
        }
        double remainingBudget = monthlyBudget - totalSpent;

        // --- 4. Hiển thị thông tin ngân sách ---
        tvMonthlyBudget.setText(formatCurrency(monthlyBudget));
        tvUsedBudget.setText(formatCurrency(totalSpent));
        tvRemainingBudget.setText(formatCurrency(remainingBudget));

        if (remainingBudget < 0) {
            tvRemainingBudget.setTextColor(Color.RED);
        } else {
            tvRemainingBudget.setTextColor(ContextCompat.getColor(this, R.color.colorGreen));
        }

        // --- 5. Hiển thị danh sách chi tiêu ---
        populateExpenseList(expenseList);
    }

    /**
     * Tự động tạo và thêm các item chi tiêu vào container
     */
    private void populateExpenseList(List<Expense> expenseList) {
        expenseListContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (expenseList.isEmpty()) {
            TextView tvNoExpenses = new TextView(this);
            tvNoExpenses.setText("No expenses recorded for this budget yet.");
            tvNoExpenses.setGravity(android.view.Gravity.CENTER);
            expenseListContainer.addView(tvNoExpenses);
            return;
        }

        for (Expense expense : expenseList) {
            // "Thổi" (inflate) layout item
            View itemView = inflater.inflate(R.layout.expense_item_layout, expenseListContainer, false);

            // Ánh xạ các view bên trong item
            TextView tvDate = itemView.findViewById(R.id.tvExpenseDate);
            TextView tvDesc = itemView.findViewById(R.id.tvExpenseDescription);
            TextView tvAmount = itemView.findViewById(R.id.tvExpenseAmount);

            // Đặt dữ liệu
            tvDate.setText(expense.getDate());
            tvDesc.setText(expense.getDescription());
            tvAmount.setText(formatCurrency(expense.getAmount()));

            // Thêm item view vào container
            expenseListContainer.addView(itemView);
        }
    }

    // --- Hàm Helpers ---

    private String formatCurrency(double amount) {
        Locale locale = new Locale("vi", "VN");
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);
        return currencyFormatter.format(amount);
    }

    private String formatMonth(String yyyyMm) {
        try {
            SimpleDateFormat inFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
            Date date = inFormat.parse(yyyyMm);
            SimpleDateFormat outFormat = new SimpleDateFormat("MMMM yyyy", Locale.US);
            return outFormat.format(date);
        } catch (ParseException e) {
            return yyyyMm;
        }
    }
}