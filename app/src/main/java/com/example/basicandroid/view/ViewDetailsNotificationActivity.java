package com.example.basicandroid.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.User;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ViewDetailsNotificationActivity extends AppCompatActivity {

    // Views
    private TextView tvHelloUser;
    private LinearLayout btnAdminProfile;
    private TextView btnDashboard, btnNotifications;
    private TextView tvMonthlyBudget, tvTotalSpent, tvOverBudget;
    private TextView tvNotificationDate, tvAffectedUser, tvCategory;

    // (Layout không có các TextView này, nhưng tôi giữ lại phòng trường hợp bạn cần)
    // private TextView tvNotificationIdText, tvAlertMessage, tvCategoryBadge;

    // Database
    private DBHelper dbHelper;

    // Data from Intent
    private int currentUserId;
    private int categoryId;
    private String budgetMonth;
    // (Adapter không gửi ngày, chúng ta sẽ tải nó nếu cần)

    // Formatters
    private final Locale localeVN = new Locale("vi", "VN");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(localeVN);
    private final SimpleDateFormat dbMonthFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
    private final SimpleDateFormat uiMonthFormat = new SimpleDateFormat("'Tháng' MM/yyyy", new Locale("vi", "VN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Đặt layout khớp với file XML bạn cung cấp
        // (Giả sử file XML đó tên là "activity_details_notification.xml")
        setContentView(R.layout.activity_details_notification);

        dbHelper = new DBHelper(this);

        // --- 1. Lấy dữ liệu từ Intent ---
        Intent intent = getIntent();
        currentUserId = intent.getIntExtra("USER_ID", -1);
        categoryId = intent.getIntExtra("CATEGORY_ID", -1);
        budgetMonth = intent.getStringExtra("BUDGET_MONTH");

        if (currentUserId == -1 || categoryId == -1 || budgetMonth == null) {
            Toast.makeText(this, "Error: Invalid notification data.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- 2. Sửa lỗi vòng đời: Ánh xạ -> Gán sự kiện -> Tải dữ liệu ---
        initViews();
        loadData();
    }


    private void initViews() {
        // Header
        tvHelloUser = findViewById(R.id.tvHelloUser);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);

        // Breadcrumb
        btnDashboard = findViewById(R.id.btnDashboard);
        btnNotifications = findViewById(R.id.btnNotifications);
        // (Các TextView tĩnh "#001", "View" không cần ánh xạ)

        // Card Details
        tvMonthlyBudget = findViewById(R.id.tvMonthlyBudget);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvOverBudget = findViewById(R.id.tvOverBudget);
        tvNotificationDate = findViewById(R.id.tvNotificationDate);
        tvAffectedUser = findViewById(R.id.tvAffectedUser);
        tvCategory = findViewById(R.id.tvCategory);
    }

    /**
     * Gán sự kiện click cho các nút điều hướng (Breadcrumb và Header)
     */
    private void initListeners() {
        // Nút quay về Dashboard (StudentActivity)
        btnDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentActivity.class);
            // Cờ này xóa mọi thứ ở trên và quay về StudentActivity (A)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish(); // Đóng Activity này
        });

        // Nút quay về danh sách Notifications (NotificationActivity)
        btnNotifications.setOnClickListener(v -> {
            finish(); // Chỉ đóng màn hình này, quay lại NotificationActivity
        });

        // Nút xem Profile (Trỏ về StudentActivity)
        btnAdminProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }

    /**
     * Tải tất cả dữ liệu từ CSDL và điền vào các TextView
     */
    private void loadData() {
        // 1. Tải thông tin User
        User currentUser = dbHelper.getUserById(currentUserId);
        String username = (currentUser != null) ? currentUser.getUsername() : "Student";
        tvHelloUser.setText("Hello, " + username);
        tvAffectedUser.setText(username);

        // 2. Tải thông tin Category
        Category category = dbHelper.getCategoryById(categoryId);
        String categoryName = (category != null) ? category.getName() : "Unknown";
        tvCategory.setText(categoryName);

        // 3. Tải thông tin Ngân sách
        double monthlyBudget = dbHelper.getMonthlyBudget(currentUserId, categoryId, budgetMonth);
        double totalSpent = dbHelper.getTotalSpentForBudget(currentUserId, categoryId, budgetMonth);
        double overBudgetAmount = totalSpent - monthlyBudget;

        // 4. Định dạng và Hiển thị
        tvMonthlyBudget.setText(formatCurrency(monthlyBudget));
        tvTotalSpent.setText(formatCurrency(totalSpent));

        // 5. Tính toán % và hiển thị vượt mức
        if (overBudgetAmount > 0) {
            double percentOver = (monthlyBudget > 0) ? (overBudgetAmount / monthlyBudget) * 100 : 0;
            String overBudgetText = String.format("%s (%.0f%%)",
                    formatCurrency(overBudgetAmount), percentOver);
            tvOverBudget.setText(overBudgetText);
            tvOverBudget.setTextColor(ContextCompat.getColor(this, R.color.red_error)); // Dùng màu red_error
        } else {
            tvOverBudget.setText(formatCurrency(0)); // Không vượt
            tvOverBudget.setTextColor(Color.BLACK);
        }

        // 6. Định dạng và Hiển thị Ngày thông báo (Hiển thị tháng/năm của budget)
        try {
            Date date = dbMonthFormat.parse(budgetMonth); // "2025-11"
            tvNotificationDate.setText(uiMonthFormat.format(date)); // "Tháng 11/2025"
        } catch (ParseException e) {
            tvNotificationDate.setText(budgetMonth); // Hiển thị "2025-11" nếu lỗi
        }
    }

    // Hàm tiện ích định dạng tiền tệ
    private String formatCurrency(double amount) {
        return currencyFormatter.format(amount);
    }
}