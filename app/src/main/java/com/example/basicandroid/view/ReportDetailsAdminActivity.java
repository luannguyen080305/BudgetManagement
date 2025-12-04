package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Expense;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import com.example.basicandroid.utils.IconUtils;

public class ReportDetailsAdminActivity extends AppCompatActivity {

    // Views
    private TextView tvHeaderGreeting, btnDashboard, tvCategoryName, tvMonthPeriod, tvTotalTransactions, tvTotalAmount;
    private LinearLayout btnExit, containerTransactions, layoutEmpty;
    private Spinner spinnerSort;
    private EditText etSearch;

    // Database & Data
    private DBHelper dbHelper;
    private List<Expense> allExpenses; // Danh sách gốc từ DB
    private List<Expense> displayedExpenses; // Danh sách đã lọc/sắp xếp
    private int categoryId;
    private String categoryName, budgetMonth;
    private ImageView imgCategoryIcon;
    // Utils
    private NumberFormat currencyFormatter;
    private LayoutInflater inflater;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_details_admin); // (Sử dụng layout chi tiết của bạn)

        // 1. Khởi tạo
        dbHelper = new DBHelper(this);
        currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        inflater = LayoutInflater.from(this); // Khởi tạo inflater

        // 2. Lấy dữ liệu từ Intent (gửi từ ReportActivity)
        if (!getIntentData()) {
            finish(); // Đóng nếu không có dữ liệu
            return;
        }

        // 3. Ánh xạ Views
        initViews();

        // 4. Tải dữ liệu từ DB
        loadDataFromDB();

        // 5. Cài đặt các listeners
        setupListeners();

        // 6. Hiển thị dữ liệu
        populateSummaryCard();
        setupSpinner();

        // Hiển thị danh sách ban đầu
        filterAndSortList();
    }

    private boolean getIntentData() {
        Intent intent = getIntent();
        categoryId = intent.getIntExtra("categoryId", -1);
        categoryName = intent.getStringExtra("categoryName");
        budgetMonth = intent.getStringExtra("budgetMonth");

        // Kiểm tra dữ liệu
        return categoryId != -1 && categoryName != null && budgetMonth != null;
    }

    private void initViews() {
        // Header & Breadcrumb
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);
        btnDashboard = findViewById(R.id.btnDashboard);
        btnExit = findViewById(R.id.btnExit);

        // Summary Card
        tvCategoryName = findViewById(R.id.tvCategoryName);
        tvMonthPeriod = findViewById(R.id.tvMonthPeriod);
        tvTotalTransactions = findViewById(R.id.tvTotalTransactions);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        spinnerSort = findViewById(R.id.spinnerSort);
        etSearch = findViewById(R.id.etSearch);
        imgCategoryIcon = findViewById(R.id.imgCategoryIcon);
        // List
        containerTransactions = findViewById(R.id.containerTransactions);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        // (Bạn có thể gán tên Admin cho tvHeaderGreeting nếu được gửi qua Intent)
    }

    private void loadDataFromDB() {
        // Tải danh sách gốc
        allExpenses = dbHelper.getStudentExpensesForCategoryByMonth(categoryId, budgetMonth);
        displayedExpenses = new ArrayList<>(allExpenses); // Sao chép để hiển thị
    }

    /**
     * Điền thông tin vào Card tóm tắt (Tổng tiền, số lượng...)
     */
    private void populateSummaryCard() {
        tvCategoryName.setText(categoryName);
        tvMonthPeriod.setText("Month: " + budgetMonth);
        tvTotalTransactions.setText(allExpenses.size() + " transactions");
        if (imgCategoryIcon != null) {
            imgCategoryIcon.setImageResource(IconUtils.getIconResourceId(categoryName));
        }
        // Tính tổng tiền
        double total = 0;
        for (Expense e : allExpenses) {
            total += e.getAmount();
        }
        tvTotalAmount.setText(currencyFormatter.format(total));
    }

    /**
     * Cài đặt Spinner sắp xếp
     */
    private void setupSpinner() {
        String[] sortOptions = {"Date (Newest)", "Date (Oldest)", "Amount (High)", "Amount (Low)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, sortOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(adapter);
    }

    private void setupListeners() {
        // Nút Dashboard/Exit
        btnDashboard.setOnClickListener(v -> finish());
        btnExit.setOnClickListener(v -> finish());

        // Lắng nghe Spinner
        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterAndSortList(); // Lọc và sắp xếp lại
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Lắng nghe ô tìm kiếm
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAndSortList(); // Lọc và sắp xếp lại
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Trái tim của Activity: Lọc, sắp xếp và gọi hàm hiển thị
     */
    private void filterAndSortList() {
        // 1. Lấy giá trị lọc (Tìm kiếm)
        String query = etSearch.getText().toString().toLowerCase().trim();

        // 2. Lọc (Filter)
        List<Expense> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(allExpenses); // Nếu không tìm gì, lấy tất cả
        } else {
            for (Expense expense : allExpenses) {
                if (expense.getDescription().toLowerCase().contains(query)) {
                    filteredList.add(expense);
                }
            }
        }

        // 3. Lấy giá trị sắp xếp (Sort)
        int sortPosition = spinnerSort.getSelectedItemPosition();

        // 4. Sắp xếp
        switch (sortPosition) {
            case 0: // Date (Newest)
                Collections.sort(filteredList, (e1, e2) -> e2.getDate().compareTo(e1.getDate()));
                break;
            case 1: // Date (Oldest)
                Collections.sort(filteredList, (e1, e2) -> e1.getDate().compareTo(e2.getDate()));
                break;
            case 2: // Amount (High)
                Collections.sort(filteredList, (e1, e2) -> Double.compare(e2.getAmount(), e1.getAmount()));
                break;
            case 3: // Amount (Low)
                Collections.sort(filteredList, (e1, e2) -> Double.compare(e1.getAmount(), e2.getAmount()));
                break;
        }

        // 5. Cập nhật danh sách sẽ hiển thị
        this.displayedExpenses = filteredList;

        // 6. Vẽ lại danh sách
        displayTransactionList();
    }

    /**
     * Hiển thị danh sách lên `containerTransactions`
     * (Đây là logic bạn cần để dùng với `LinearLayout`)
     */
    private void displayTransactionList() {
        // 1. Xóa tất cả view cũ
        containerTransactions.removeAllViews();

        // 2. Kiểm tra danh sách rỗng
        if (displayedExpenses.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            layoutEmpty.setVisibility(View.GONE);

            // 3. Vòng lặp và Inflate
            for (Expense expense : displayedExpenses) {
                // Inflate file item_report_details_row.xml
                View row = inflater.inflate(R.layout.transaction_item, containerTransactions, false);

                // Ánh xạ các views trong row
                TextView tvDesc = row.findViewById(R.id.tvDescription);
                TextView tvDate = row.findViewById(R.id.tvDate);
                TextView tvAmount = row.findViewById(R.id.tvAmount);
                // TextView tvBadge = row.findViewById(R.id.tvRecurringBadge); // <-- ĐÃ XÓA

                // Gán dữ liệu
                tvDesc.setText(expense.getDescription());
                tvDate.setText(formatDate(expense.getDate())); // Định dạng ngày
                tvAmount.setText(currencyFormatter.format(expense.getAmount()));
                // tvBadge.setVisibility(expense.isRecurring() ? View.VISIBLE : View.GONE); // <-- ĐÃ XÓA

                // Thêm row vào LinearLayout
                containerTransactions.addView(row);
            }
        }
    }

    /**
     * Helper: Đổi ngày "2025-11-09 10:58:17" -> "09/11/2025"
     */
    private String formatDate(String fullDate) {
        if (fullDate == null || fullDate.length() < 10) {
            return fullDate; // Trả về như cũ nếu không đúng định dạng
        }
        try {
            String datePart = fullDate.substring(0, 10); // Lấy "2025-11-09"
            String[] parts = datePart.split("-");
            if (parts.length == 3) {
                return parts[2] + "/" + parts[1] + "/" + parts[0]; // "09/11/2025"
            }
        } catch (Exception e) {
            // Lỗi
        }
        return fullDate; // Trả về gốc nếu lỗi
    }
}