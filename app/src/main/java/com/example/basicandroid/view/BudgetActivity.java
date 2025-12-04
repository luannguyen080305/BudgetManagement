package com.example.basicandroid.view;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import com.example.basicandroid.utils.IconUtils;
import android.widget.ImageView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView; // <-- THAY ĐỔI: Không cần Spinner
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.CategoryWithBudget;

import java.text.NumberFormat;
import java.text.SimpleDateFormat; // <-- THAY ĐỔI: Cần để format ngày tháng
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private LinearLayout budgetsContainer;
    // private Spinner spinnerBudgetMonth; // <-- THAY ĐỔI: Xóa Spinner
    private TextView tvMonthPickerTrigger; // <-- THAY ĐỔI: Thêm TextView
    private TextView tvHeaderGreeting, tvBreadcrumbUsername;
    private LinearLayout btnExit;
    private EditText etSearchCategory;
    private TextView btnDashboard;
    private int currentUserId;
    private String loggedInUsername;
    private static final int EDIT_BUDGET_REQUEST = 101;

    // <-- THAY ĐỔI: Thêm biến để lưu tháng/năm đã chọn
    private int selectedYear;
    private int selectedMonth; // Lưu ý: 0 = Tháng 1, 11 = Tháng 12 (theo Calendar)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_management_budget);

        dbHelper = new DBHelper(this);

        // --- 1. Lấy dữ liệu Intent ---
        Intent intent = getIntent();
        currentUserId = intent.getIntExtra("userId", -1);
        loggedInUsername = intent.getStringExtra("username");

        if (currentUserId == -1) {
            Toast.makeText(this, "User ID not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- 2. Ánh xạ Views ---
        initializeViews();

        // --- 3. Cài đặt Header và Breadcrumb ---
        if (loggedInUsername != null) {
            tvHeaderGreeting.setText("Hello, " + loggedInUsername);
        }

        // --- 4. Cài đặt Nút bấm tĩnh ---
        setupStaticListeners();

        // --- 5. Cài đặt Bộ lọc Tháng (Picker) ---
        setupMonthPicker(); // <-- THAY ĐỔI: Tên hàm
    }

    private void initializeViews() {
        budgetsContainer = findViewById(R.id.budgetsContainer);
        // spinnerBudgetMonth = findViewById(R.id.spinnerBudgetMonth); // <-- THAY ĐỔI: Xóa
        tvMonthPickerTrigger = findViewById(R.id.tvMonthPickerTrigger); // <-- THAY ĐỔI: Thêm
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);
        tvBreadcrumbUsername = findViewById(R.id.btnDashboard);
        btnDashboard = findViewById(R.id.btnDashboard);
        btnExit = findViewById(R.id.btnExit);
        etSearchCategory = findViewById(R.id.etSearchCategory);
    }

    private void setupStaticListeners() {
        // Nút Dashboard (breadcrumb) và Exit
        btnDashboard.setOnClickListener(v -> finish()); // Quay lại dashboard
        btnExit.setOnClickListener(v -> finish()); // Thoát

        etSearchCategory.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshBudgetList();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    // <-- THAY ĐỔI: Toàn bộ hàm setupMonthSpinner được thay bằng setupMonthPicker
    private void setupMonthPicker() {
        // 1. Đặt giá trị mặc định là tháng hiện tại
        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH); // 0-11

        // 2. Cập nhật văn bản trên TextView
        updateMonthTextView();

        // 3. Tải danh sách budget cho tháng mặc định
        refreshBudgetList();

        // 4. Đặt listener để mở DatePickerDialog
        tvMonthPickerTrigger.setOnClickListener(v -> {
            showMonthYearPickerDialog();
        });
    }

    // <-- THAY ĐỔI: Hàm mới để hiển thị Dialog
    private void showMonthYearPickerDialog() {
        // 1. Tạo listener
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            // Lưu lại tháng/năm đã chọn
            selectedYear = year;
            selectedMonth = month; // month trả về là 0-11

            // Cập nhật lại TextView
            updateMonthTextView();

            // Tải lại danh sách
            refreshBudgetList();
        };

        // 2. Tạo DatePickerDialog
        // Hiển thị dialog với ngày tháng năm đã chọn trước đó
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                dateSetListener,
                selectedYear,
                selectedMonth,
                1 // Ngày không quan trọng, cứ để là 1
        );

        // 3. (TÙY CHỌN) Ẩn Lịch, chỉ hiện Spinner chọn Tháng/Năm
        // Trải nghiệm này tốt hơn cho việc chọn tháng
        try {
            datePickerDialog.getDatePicker().setCalendarViewShown(false);
            datePickerDialog.getDatePicker().setSpinnersShown(true);
        } catch (Exception e) {
            // Bỏ qua nếu có lỗi, dialog vẫn hoạt động
        }

        // 4. Hiển thị dialog
        datePickerDialog.show();
    }

    // <-- THAY ĐỔI: Hàm helper mới để cập nhật TextView
    private void updateMonthTextView() {
        // Tạo đối tượng Calendar từ tháng/năm đã chọn
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, selectedYear);
        cal.set(Calendar.MONTH, selectedMonth);

        // Định dạng thành "Tháng M, yyyy" (ví dụ: "Tháng 11, 2025")
        // Bạn có thể đổi "MMMM" thành "MM" để có "Tháng 11, 2025"
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM, yyyy", Locale.US);
        tvMonthPickerTrigger.setText(sdf.format(cal.getTime()));
    }

    /**
     * Tải và hiển thị danh sách budget cho tháng được chọn.
     */
// THAY THẾ HÀM NÀY
    private void displayBudgets(List<CategoryWithBudget> budgetList, String budgetMonth) {
        // 1. Xóa tất cả view cũ trong container
        budgetsContainer.removeAllViews();

        // 2. Lấy LayoutInflater
        LayoutInflater inflater = LayoutInflater.from(this);

        if (budgetList.isEmpty()) {
            // (Phần này giữ nguyên)
            TextView tvNoData = new TextView(this);
            if (etSearchCategory.getText().toString().trim().isEmpty()) {
                tvNoData.setText("No budgets set for this month.");
            } else {
                tvNoData.setText("No categories found matching your search.");
            }
            tvNoData.setGravity(android.view.Gravity.CENTER);
            tvNoData.setPadding(0, 50, 0, 0);
            budgetsContainer.addView(tvNoData);
            return;
        }

        // 4. Lặp qua danh sách và tạo CardView
        for (CategoryWithBudget budget : budgetList) {
            View itemView = inflater.inflate(R.layout.budget_item_layout, budgetsContainer, false);

            // Ánh xạ các view
            TextView tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            TextView tvMonthlyBudget = itemView.findViewById(R.id.tvMonthlyBudget);
            TextView tvRemainingBudget = itemView.findViewById(R.id.tvRemainingBudget);
            TextView tvUsedBudget = itemView.findViewById(R.id.tvUsedBudget);
            LinearLayout btnViewBudget = itemView.findViewById(R.id.btnViewBudget);
            LinearLayout btnEditBudget = itemView.findViewById(R.id.btnEditBudget);

            // <-- BẮT ĐẦU CẬP NHẬT -->
            ImageView imgCategoryIcon = itemView.findViewById(R.id.imgCategoryIcon);
            String categoryName = budget.getName();

            // Gọi IconUtils để đặt icon
            imgCategoryIcon.setImageResource(IconUtils.getIconResourceId(categoryName));
            // <-- KẾT THÚC CẬP NHẬT -->

            // Tính toán
            double monthly = budget.getMonthlyBudget();
            double remaining = budget.getRemainingBudget();
            double used = monthly - remaining;

            // Đổ dữ liệu
            tvCategoryName.setText(categoryName); // Dùng lại biến categoryName
            tvMonthlyBudget.setText(formatCurrency(monthly));
            tvRemainingBudget.setText(formatCurrency(remaining));
            tvUsedBudget.setText(formatCurrency(used));

            // Đổi màu (giữ nguyên)
            if (remaining < 0) {
                tvRemainingBudget.setTextColor(Color.RED);
            } else {
                tvRemainingBudget.setTextColor(ContextCompat.getColor(this, R.color.colorGreen));
            }

            // Listeners (giữ nguyên)
            btnViewBudget.setOnClickListener(v -> {
                Intent viewIntent = new Intent(BudgetActivity.this, ViewBudgetActivity.class);
                viewIntent.putExtra("userId", currentUserId);
                viewIntent.putExtra("categoryId", budget.getCategoryId());
                viewIntent.putExtra("categoryName", budget.getName());
                viewIntent.putExtra("budgetMonth", budgetMonth);
                startActivity(viewIntent);
            });

            btnEditBudget.setOnClickListener(v -> {
                Intent editIntent = new Intent(BudgetActivity.this, EditBudgetActivity.class);
                editIntent.putExtra("userId", currentUserId);
                editIntent.putExtra("categoryId", budget.getCategoryId());
                editIntent.putExtra("categoryName", budget.getName());
                editIntent.putExtra("budgetMonth", budgetMonth);
                editIntent.putExtra("currentBudget", budget.getMonthlyBudget());
                startActivityForResult(editIntent, EDIT_BUDGET_REQUEST);
            });

            // 11. Thêm item view vào container
            budgetsContainer.addView(itemView);
        }
    }


    private void refreshBudgetList() {
        // <-- THAY ĐỔI: Lấy tháng/năm từ biến, không phải từ Spinner
        // 1. Lấy tháng hiện tại từ Spinner (CŨ)
        // String selectedMonth = spinnerBudgetMonth.getSelectedItem().toString(); // XÓA DÒNG NÀY

        // 1. Lấy tháng/năm từ biến và format (MỚI)
        // Format về "YYYY-MM" để truy vấn DB
        String selectedMonthString = String.format(Locale.US, "%d-%02d",
                selectedYear,
                selectedMonth + 1); // +1 vì Calendar là 0-11, DB là 1-12

        // 2. Lấy từ khóa tìm kiếm từ EditText
        String query = etSearchCategory.getText().toString().trim();

        List<CategoryWithBudget> budgetList;

        // 3. Quyết định gọi hàm DB nào (Dùng selectedMonthString)
        if (query.isEmpty()) {
            budgetList = dbHelper.getCategoriesAndBudgets(currentUserId, selectedMonthString);
        } else {
            budgetList = dbHelper.searchCategoriesAndBudgets(currentUserId, selectedMonthString, query);
        }

        // 4. Gửi dữ liệu cho hàm hiển thị (Dùng selectedMonthString)
        displayBudgets(budgetList, selectedMonthString);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == EDIT_BUDGET_REQUEST && resultCode == RESULT_OK) {
            Toast.makeText(this, "Budget updated successfully!", Toast.LENGTH_SHORT).show();

            // Tải lại (refresh) danh sách budget
            // Hàm refreshBudgetList() đã được sửa, nên dòng này hoạt động chính xác
            refreshBudgetList();
        }
    }

    /**
     * Hàm helper để định dạng tiền tệ
     */
    private String formatCurrency(double amount) {
        Locale locale = new Locale("vi", "VN");
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);
        return currencyFormatter.format(amount);
    }
}