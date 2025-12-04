package com.example.basicandroid.view;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Calendar;
import java.util.Collections;

public class EditBudgetActivity extends AppCompatActivity {

    // Views từ XML
    private TextView tvHeaderGreeting, tvBreadcrumbCategory, tvEditBudgetTitle, tvBudgetMonth;
    private TextView tvTotalSpent, tvTransactionCount, tvProjectedRemaining;
    private TextView btnMyBudgets, btnEdit; // <-- Moved to TextView
    private EditText etNewBudget;
    private LinearLayout btnExit, btnCancel, btnUpdateBudget; // <-- Removed from here
    private CheckBox cbApplyToMultiple;
    private TextView tvSelectMonths;
    private String[] allMonthsList; // Danh sách các tháng để hiển thị trong Dialog
    private boolean[] checkedItems; // Mảng lưu các tháng đã được check
    private List<String> selectedMonths = new ArrayList<>(); // Danh sách tháng đã chọn (String)
    private DBHelper dbHelper;

    // Dữ liệu từ Intent
    private int userId;
    private int categoryId;
    private String categoryName;
    private String budgetMonth;
    private double currentBudget;
    private String loggedInUsername;

    // Dữ liệu được tải
    private double totalSpent; // Lưu tổng chi tiêu để tính toán

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_budget);

        dbHelper = new DBHelper(this);

        // 1. Lấy dữ liệu
        if (!getIntentData()) {
            Toast.makeText(this, "Error: Missing data.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2. Ánh xạ Views
        initializeViews();

        // 3. Tải và hiển thị dữ liệu
        populateData();

        // 4. Cài đặt listeners
        setupListeners();
    }

    private boolean getIntentData() {
        Intent intent = getIntent();
        userId = intent.getIntExtra("userId", -1);
        categoryId = intent.getIntExtra("categoryId", -1);
        categoryName = intent.getStringExtra("categoryName");
        budgetMonth = intent.getStringExtra("budgetMonth");
        currentBudget = intent.getDoubleExtra("currentBudget", 0.0);
        loggedInUsername = intent.getStringExtra("username"); // Lấy username

        return userId != -1 && categoryId != -1 && categoryName != null && budgetMonth != null;
    }

    private void initializeViews() {
        // Header & Breadcrumb
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);
        btnMyBudgets = findViewById(R.id.btnMyBudgets);
        btnEdit = findViewById(R.id.btnEdit);
        // 📍 LƯU Ý: Thêm ID "tvBreadcrumbCategory" vào TextView "Food" trong XML của bạn
        // <TextView android:id="@+id/tvBreadcrumbCategory" ... />
        tvBreadcrumbCategory = findViewById(R.id.tvBreadcrumbCategory); // ID NÀY CẦN THÊM
        btnExit = findViewById(R.id.btnExit);

        // Card Content
        tvEditBudgetTitle = findViewById(R.id.tvEditBudgetTitle);
        tvBudgetMonth = findViewById(R.id.tvBudgetMonth);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvTransactionCount = findViewById(R.id.tvTransactionCount);
        etNewBudget = findViewById(R.id.etNewBudget);
        tvProjectedRemaining = findViewById(R.id.tvProjectedRemaining);

        // Nút bấm
        btnCancel = findViewById(R.id.btnCancel);
        btnUpdateBudget = findViewById(R.id.btnUpdateBudget);

        cbApplyToMultiple = findViewById(R.id.cbApplyToMultiple);
        tvSelectMonths = findViewById(R.id.tvSelectMonths);
    }

    private void populateData() {
        // --- Hiển thị dữ liệu tĩnh ---
        if (loggedInUsername != null) {
            tvHeaderGreeting.setText("Hello, " + loggedInUsername);
        }
        if (tvBreadcrumbCategory != null) {
            tvBreadcrumbCategory.setText(categoryName); // Cập nhật "Food"
        }
        tvEditBudgetTitle.setText("Edit Budget: " + categoryName);
        tvBudgetMonth.setText(formatMonth(budgetMonth)); // "2025-11" -> "November 2025"
        etNewBudget.setText(String.format(Locale.US, "%.0f", currentBudget));

        // --- Tải dữ liệu động từ DB ---
        // 📍 GỌI HÀM DB MỚI (bạn sẽ thêm ở Bước 2)
        this.totalSpent = dbHelper.getTotalSpentForBudget(userId, categoryId, budgetMonth);
        int transactionCount = dbHelper.getTransactionCountForBudget(userId, categoryId, budgetMonth);

        // Hiển thị dữ liệu đã tải
        tvTotalSpent.setText(formatCurrency(this.totalSpent));
        tvTransactionCount.setText(String.valueOf(transactionCount));

        // Tính toán và hiển thị "Projected Remaining" lần đầu
        updateProjectedRemaining();
    }

    private void setupListeners() {
        // Nút điều hướng
        btnMyBudgets.setOnClickListener(v -> finish()); // Quay lại
        btnEdit.setOnClickListener(v -> {}); // Đã ở trang Edit, không cần làm gì
        btnExit.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        // Nút Update chính
        btnUpdateBudget.setOnClickListener(v -> handleUpdateBudget());

        // 📍 LOGIC QUAN TRỌNG: Tự động cập nhật số tiền còn lại khi gõ
        // (BẠN BỊ THIẾU PHẦN NÀY)
        etNewBudget.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                // Tự động tính toán lại
                updateProjectedRemaining();
            }
        });

        // --- LOGIC MỚI CHO TÍNH NĂNG NHIỀU THÁNG ---
        cbApplyToMultiple.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvSelectMonths.setVisibility(View.VISIBLE);
                // Mặc định, chọn sẵn tháng hiện tại
                selectedMonths.clear();
                selectedMonths.add(budgetMonth);
                updateSelectedMonthsText();

                // Tải danh sách các tháng để chuẩn bị cho Dialog
                loadAllMonthsList();
            } else {
                tvSelectMonths.setVisibility(View.GONE);
                selectedMonths.clear(); // Xóa danh sách đã chọn
            }
        });

        // 2. Khi nhấn nút "Select Months"
        tvSelectMonths.setOnClickListener(v -> {
            if(allMonthsList != null) {
                showMonthSelectionDialog();
            } else {
                // Tải lại nếu vì lý do gì đó nó bị null
                loadAllMonthsList();
                showMonthSelectionDialog();
            }
        });
    }


    /**
     * Tải danh sách các tháng từ DB (hoặc tạo giả)
     * 📍 Bạn cần tạo hàm "getAllBudgetMonths" trong DBHelper
     * hoặc tạo một danh sách tháng thủ công.
     */
    private void loadAllMonthsList() {
        // ---- CÁCH 1: Tạo thủ công (Đơn giản) ----
        // Tạo danh sách 12 tháng tới và 6 tháng trước
        allMonthsList = new String[18];
        checkedItems = new boolean[18];
        Calendar cal = Calendar.getInstance(); // Lấy ngày hôm nay
        cal.add(Calendar.MONTH, -6); // Lùi 6 tháng

        for(int i = 0; i < 18; i++) {
            String monthStr = String.format(Locale.US, "%d-%02d",
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);
            allMonthsList[i] = monthStr;

            // Tự động check tháng hiện tại
            if (monthStr.equals(this.budgetMonth)) {
                checkedItems[i] = true;
            } else {
                checkedItems[i] = false;
            }
            cal.add(Calendar.MONTH, 1);
        }

        // Cập nhật lại list string đã chọn (phòng trường hợp list tháng thay đổi)
        updateSelectedMonthsListFromArray();
    }

    /**
     * Hiển thị Dialog cho phép chọn nhiều tháng
     */
    private void showMonthSelectionDialog() {
        // Cập nhật lại mảng checkedItems từ selectedMonths (để nhớ lựa chọn)
        for(int i = 0; i < allMonthsList.length; i++) {
            if(selectedMonths.contains(allMonthsList[i])) {
                checkedItems[i] = true;
            } else {
                checkedItems[i] = false;
            }
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Months to Apply");
        builder.setMultiChoiceItems(allMonthsList, checkedItems, (dialog, which, isChecked) -> {
            // Cập nhật mảng checkedItems khi người dùng nhấn
            checkedItems[which] = isChecked;
        });

        builder.setPositiveButton("OK", (dialog, which) -> {
            // Đồng bộ mảng boolean[] -> List<String>
            updateSelectedMonthsListFromArray();
            // Cập nhật giao diện
            updateSelectedMonthsText();
        });
        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    /**
     * Helper: Cập nhật List<String> từ mảng boolean[]
     */
    private void updateSelectedMonthsListFromArray() {
        selectedMonths.clear();
        for (int i = 0; i < allMonthsList.length; i++) {
            if (checkedItems[i]) {
                selectedMonths.add(allMonthsList[i]);
            }
        }
    }

    /**
     * Helper: Cập nhật TextView "Click to select"
     */
    private void updateSelectedMonthsText() {
        if (selectedMonths.isEmpty()) {
            tvSelectMonths.setText("Click to select months");
        } else {
            tvSelectMonths.setText(selectedMonths.size() + " months selected");
        }
    }

    /**
     * Lấy số từ EditText, tính toán số tiền còn lại và cập nhật UI
     */
    private void updateProjectedRemaining() {
        double newMonthlyBudget = 0;
        try {
            newMonthlyBudget = Double.parseDouble(etNewBudget.getText().toString());
        } catch (NumberFormatException e) {
            // Nếu trống, coi như là 0
        }

        // Logic "trừ ra số tiền đã chi tiêu" của bạn
        double projectedRemaining = newMonthlyBudget - this.totalSpent;

        tvProjectedRemaining.setText(formatCurrency(projectedRemaining));

        // Đổi màu
        if (projectedRemaining < 0) {
            tvProjectedRemaining.setTextColor(Color.RED);
        } else {
            tvProjectedRemaining.setTextColor(ContextCompat.getColor(this, R.color.colorGreen));
        }
    }

    /**
     * Xử lý khi nhấn nút Update
     */
    /**
     * Xử lý khi nhấn nút Update
     */
    private void handleUpdateBudget() {
        String amountString = etNewBudget.getText().toString();
        if (amountString.isEmpty()) {
            etNewBudget.setError("Please enter an amount");
            return;
        }

        try {
            double newMonthlyBudget = Double.parseDouble(amountString);
            boolean success;

            // --- LOGIC CHÍNH ĐÃ SỬA LỖI ---
            if (cbApplyToMultiple.isChecked()) {
                // Trường hợp 1: Áp dụng cho nhiều tháng
                if (selectedMonths.isEmpty()) {
                    Toast.makeText(this, "Please select at least one month to apply to.", Toast.LENGTH_SHORT).show();
                    return; // Không làm gì cả
                }
                // Gọi hàm mới của bạn (Đã đúng)
                success = dbHelper.setBudgetForMultipleMonths(userId, categoryId, newMonthlyBudget, selectedMonths);

            } else {
                // Trường hợp 2: Chỉ áp dụng cho tháng này (LOGIC ĐÃ SỬA)
                // Chúng ta gói tháng hiện tại (budgetMonth) vào một List
                // và gọi chung hàm setBudgetForMultipleMonths
                success = dbHelper.setBudgetForMultipleMonths(userId, categoryId, newMonthlyBudget, Collections.singletonList(budgetMonth));
            }
            // --- KẾT THÚC THAY ĐỔI ---


            if (success) {
                Toast.makeText(this, "Budget updated successfully!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); // Gửi kết quả về cho BudgetActivity
                finish(); // Đóng màn hình này
            } else {
                Toast.makeText(this, "Failed to save budget.", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            etNewBudget.setError("Invalid number");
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
            return yyyyMm; // Trả về gốc nếu lỗi
        }
    }
}