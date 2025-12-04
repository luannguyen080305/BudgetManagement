package com.example.basicandroid.view;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.basicandroid.model.CategoryWithBudget;
import com.example.basicandroid.model.Category;
import com.google.android.material.tabs.TabLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;
import com.example.basicandroid.adapter.ExpenseAdapter;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Expense;
import com.example.basicandroid.model.User;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    // Views
    private TabLayout tabLayout;
    private TextView tvSoDuDauValue, tvSoDuCuoiValue, tvNetChange;
    private RecyclerView recyclerViewExpenses;
    private TextView tvAdminUsername;
    private LinearLayout btnAdminProfile;
    private MaterialButton btnExportPdf;
    private MaterialButton btnExit;

    // --- CÁC BIẾN CHO BỘ CHỌN NĂM ---
    private ImageView ivYearBack, ivYearForward;
    private TextView tvCurrentYear;
    private Calendar selectedYearCalendar;
    // Thêm biến toàn cục
    private MaterialButton btnRecurringFilter; // Nút lọc
    private boolean isRecurringMode = false;   // Trạng thái lọc (Tắt/Bật)

    // Database & Adapter
    private DBHelper dbHelper;
    private ExpenseAdapter expenseAdapter;
    private List<Expense> allExpensesList = new ArrayList<>();
    private List<Expense> filteredExpensesList = new ArrayList<>();

    // Data
    private int currentUserId; // Biến lưu ID người dùng hiện tại
    private String currentUsername; // Biến lưu tên người dùng (nếu cần)

    private final Locale localeEN = Locale.US;
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    private static final int PERMISSION_REQUEST_CODE = 101;

    private final SimpleDateFormat tabTagFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
    private final SimpleDateFormat tabTitleFormat = new SimpleDateFormat("MMMM", Locale.ENGLISH);
    private final SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.ENGLISH);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense);

        dbHelper = new DBHelper(this);

        // --- SỬA ĐỔI QUAN TRỌNG: NHẬN USER ID TỪ LOGIN ---
        Intent intent = getIntent();

        // 1. Thử lấy bằng key "userId" (giống AdminActivity)
        currentUserId = intent.getIntExtra("userId", -1);

        // 2. Nếu vẫn là -1, thử lấy bằng key "USER_ID" (đề phòng code cũ)
        if (currentUserId == -1) {
            currentUserId = intent.getIntExtra("USER_ID", -1);
        }

        // 3. Kiểm tra nếu không tìm thấy User hợp lệ
        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng. Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show();
            // Quay về màn hình Login (tuỳ chọn)
            finish();
            return;
        }
        // --------------------------------------------------

        selectedYearCalendar = Calendar.getInstance();

        initViews();
        loadUserData(); // Hàm này sẽ hiển thị tên user dựa trên currentUserId vừa lấy
        setupRecyclerView();

        loadAllExpensesFromDB();

        setupYearNavigation();
        updateUIForNewYear();
        setupRecurringButton();
        setupExportButton();
        setupExitButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId != -1) {
            loadAllExpensesFromDB();
            updateUIForNewYear();
        }
    }

    private void setupRecurringButton() {
        btnRecurringFilter.setOnClickListener(v -> {
            // 1. Đổi trạng thái
            isRecurringMode = !isRecurringMode;

            // 2. Đổi giao diện nút để người dùng biết
            if (isRecurringMode) {
                // Đang BẬT chế độ xem định kỳ
                btnRecurringFilter.setText("Show All Expenses (Normal)");
                btnRecurringFilter.setBackgroundColor(ContextCompat.getColor(this, R.color.teal_700)); // Hoặc màu khác để báo hiệu
            } else {
                // Đang TẮT (Về chế độ thường)
                btnRecurringFilter.setText("Recurring Expenses (Active/Expired)");
                btnRecurringFilter.setBackgroundColor(ContextCompat.getColor(this, R.color.orange_warning)); // Màu gốc
            }

            // 3. Gọi hàm lọc lại dữ liệu ngay lập tức
            filterExpensesForSelectedTab();
        });
    }

    private void initViews() {
        tvAdminUsername = findViewById(R.id.tvAdminUsername);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        tabLayout = findViewById(R.id.tabLayout);
        tvSoDuDauValue = findViewById(R.id.tvSoDuDauValue);
        tvSoDuCuoiValue = findViewById(R.id.tvSoDuCuoiValue);
        tvNetChange = findViewById(R.id.tvNetChange);
        recyclerViewExpenses = findViewById(R.id.recyclerViewExpenses);
        btnExportPdf = findViewById(R.id.btnExportPdf);
        btnExit = findViewById(R.id.btnExit);

        ivYearBack = findViewById(R.id.ivYearBack);
        ivYearForward = findViewById(R.id.ivYearForward);
        tvCurrentYear = findViewById(R.id.tvCurrentYear);
        btnRecurringFilter = findViewById(R.id.btnRecurringFilter);    }

    private void loadUserData() {
        // Lấy thông tin User từ Database dựa vào currentUserId đã nhận ở onCreate
        User user = dbHelper.getUserById(currentUserId);

        if (user != null) {
            tvAdminUsername.setText("Hello, " + user.getUsername());
            currentUsername = user.getUsername();
        } else {
            tvAdminUsername.setText("Hello, User");
        }

        // Khi bấm vào Profile, truyền tiếp userId sang StudentActivity
        btnAdminProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentActivity.class);
            // Truyền cả 2 key để chắc chắn Activity kia nhận được
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    private void loadAllExpensesFromDB() {
        allExpensesList.clear();
        // Lấy expense của CHÍNH USER ĐANG ĐĂNG NHẬP
        allExpensesList.addAll(dbHelper.getExpensesForPeriod(currentUserId, "%"));
    }

    private void setupRecyclerView() {
        expenseAdapter = new ExpenseAdapter(filteredExpensesList, dbHelper, currentUserId);
        recyclerViewExpenses.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewExpenses.setAdapter(expenseAdapter);
        recyclerViewExpenses.setNestedScrollingEnabled(false);
    }

    private void setupYearNavigation() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        ivYearBack.setOnClickListener(v -> {
            if (selectedYearCalendar.get(Calendar.YEAR) > currentYear) {
                selectedYearCalendar.add(Calendar.YEAR, -1);
                updateUIForNewYear();
            } else {
                Toast.makeText(this, "Cannot select past years.", Toast.LENGTH_SHORT).show();
            }
        });

        ivYearForward.setOnClickListener(v -> {
            if (selectedYearCalendar.get(Calendar.YEAR) < (currentYear + 4)) {
                selectedYearCalendar.add(Calendar.YEAR, 1);
                updateUIForNewYear();
            } else {
                Toast.makeText(this, "Only showing 5 years.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUIForNewYear() {
        tvCurrentYear.setText(yearFormat.format(selectedYearCalendar.getTime()));
        setupTabLayout();
    }

    private void setupTabLayout() {
        int selectedTabPosition = tabLayout.getSelectedTabPosition();
        if (selectedTabPosition == -1) {
            if (selectedYearCalendar.get(Calendar.YEAR) == Calendar.getInstance().get(Calendar.YEAR)) {
                selectedTabPosition = Calendar.getInstance().get(Calendar.MONTH);
            } else {
                selectedTabPosition = 0;
            }
        }

        tabLayout.clearOnTabSelectedListeners();
        tabLayout.removeAllTabs();

        Calendar cal = (Calendar) selectedYearCalendar.clone();

        for (int i = 0; i < 12; i++) {
            cal.set(Calendar.MONTH, i);
            String tabTitle = tabTitleFormat.format(cal.getTime());
            String tabTag = tabTagFormat.format(cal.getTime());
            tabLayout.addTab(tabLayout.newTab().setText(tabTitle).setTag(tabTag));
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterExpensesForSelectedTab();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });

        if (selectedTabPosition < tabLayout.getTabCount()) {
            tabLayout.getTabAt(selectedTabPosition).select();
        } else {
            tabLayout.getTabAt(0).select();
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (tabLayout.getTabAt(tabLayout.getSelectedTabPosition()) != null) {
                tabLayout.getTabAt(tabLayout.getSelectedTabPosition()).select();
            }
        }, 100);
    }

    private void filterExpensesForSelectedTab() {
        TabLayout.Tab selectedTab = tabLayout.getTabAt(tabLayout.getSelectedTabPosition());
        if (selectedTab == null || selectedTab.getTag() == null) {
            return;
        }

        String budgetMonthPattern = (String) selectedTab.getTag(); // Ví dụ: "2025-11"
        filteredExpensesList.clear();
        double totalExpenseThisMonth = 0.0;

        // --- LOGIC MỚI ---

        if (!isRecurringMode) {
            // === CHẾ ĐỘ 1: BÌNH THƯỜNG (Hiện tất cả chi tiêu trong tháng) ===
            for (Expense expense : allExpensesList) {
                if (expense.getDate() != null && expense.getDate().startsWith(budgetMonthPattern)) {
                    filteredExpensesList.add(expense);
                    totalExpenseThisMonth += expense.getAmount();
                }
            }
        } else {
            // === CHẾ ĐỘ 2: CHỈ HIỆN ĐỊNH KỲ (ACTIVE + EXPIRED) ===

            // A. Lấy danh sách ACTIVE (Định kỳ & Đang có trong tháng này)
            // (Lọc từ allExpensesList đã load sẵn)
            for (Expense expense : allExpensesList) {
                if (expense.getDate() != null && expense.getDate().startsWith(budgetMonthPattern)) {
                    if (expense.isRecurring()) {
                        filteredExpensesList.add(expense);
                        // (Tùy chọn: Có cộng vào tổng không? Thường xem mode này không cần cộng tổng)
                        // totalExpenseThisMonth += expense.getAmount();
                    }
                }
            }

            // B. Lấy danh sách EXPIRED (Đã hết hạn trước tháng này)
            // (Gọi hàm mới trong DB)
            List<Expense> expiredList = dbHelper.getExpiredRecurringExpenses(currentUserId, budgetMonthPattern);
            filteredExpensesList.addAll(expiredList);

            if (filteredExpensesList.isEmpty()) {
                Toast.makeText(this, "No recurring expenses found related to this month.", Toast.LENGTH_SHORT).show();
            }
        }

        // Cập nhật giao diện
        expenseAdapter.notifyDataSetChanged();

        // Cập nhật số dư (Logic tính toán số dư vẫn dựa trên tổng thực tế của tháng đó)
        // Lưu ý: Nếu ở chế độ Recurring, biến totalExpenseThisMonth có thể chưa đủ (chỉ tính recurring).
        // Nên ta tính lại tổng thực tế để hiển thị số dư cho đúng.
        calculateTotalForSummary(budgetMonthPattern);
    }

    // Hàm phụ để tính lại tổng tiền cho phần Summary (Header) cho đúng
    private void calculateTotalForSummary(String budgetMonthPattern) {
        double realTotal = 0.0;
        for (Expense expense : allExpensesList) {
            if (expense.getDate() != null && expense.getDate().startsWith(budgetMonthPattern)) {
                realTotal += expense.getAmount();
            }
        }
        updateFinancialSummary(realTotal, budgetMonthPattern);
    }

    private void updateFinancialSummary(double totalExpenseThisMonth, String budgetMonth) {
        List<CategoryWithBudget> budgets = dbHelper.getCategoriesAndBudgets(currentUserId, budgetMonth);

        double totalMonthlyBudget = 0;
        for (CategoryWithBudget b : budgets) {
            totalMonthlyBudget += b.getMonthlyBudget();
        }

        double beginningBalance = totalMonthlyBudget;
        double closingBalance = totalMonthlyBudget - totalExpenseThisMonth;
        double netChange = -totalExpenseThisMonth;

        tvSoDuDauValue.setText(formatCurrency(beginningBalance));
        tvSoDuCuoiValue.setText(formatCurrency(closingBalance));
        tvNetChange.setText(formatCurrency(netChange));

        if (netChange < 0) {
            tvNetChange.setTextColor(ContextCompat.getColor(this, R.color.red_error));
        } else {
            tvNetChange.setTextColor(ContextCompat.getColor(this, R.color.green_success));
        }
    }

    private String formatCurrency(double amount) {
        return currencyFormatter.format(amount);
    }

    private void setupExitButton() {
        // Nút Exit giờ sẽ hoạt động như Logout
        btnExit.setOnClickListener(v -> {
            // Nếu bạn muốn quay về màn hình Login thì dùng code này:
            /*
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            */
            finish();
        });
    }

    private void setupExportButton() {
        btnExportPdf.setOnClickListener(v -> {
            checkPermissionsAndExport();
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission Granted. Creating PDF...", Toast.LENGTH_SHORT).show();
                createPdf();
            } else {
                Toast.makeText(this, "Permission Denied. Cannot export PDF.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void checkPermissionsAndExport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                createPdf();
            }
        } else {
            createPdf();
        }
    }

    private void createPdf() {
        TabLayout.Tab selectedTab = tabLayout.getTabAt(tabLayout.getSelectedTabPosition());
        if (selectedTab == null || selectedTab.getTag() == null) {
            Toast.makeText(this, "No tab selected to export.", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = (String) selectedTab.getTag();
        String monthTitle = selectedTab.getText().toString();
        String yearTitle = tvCurrentYear.getText().toString();
        String fullTitle = monthTitle + " " + yearTitle;

        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        Paint titlePaint = new Paint();

        int x = 30, y = 50;
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(20);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("Expense Report: " + fullTitle, x, y, titlePaint);
        y += 40;

        paint.setTextSize(14);
        paint.setColor(Color.BLACK);
        canvas.drawText("Beginning Balance: " + tvSoDuDauValue.getText().toString(), x, y, paint);
        y += 20;
        canvas.drawText("Closing Balance: " + tvSoDuCuoiValue.getText().toString(), x, y, paint);
        y += 20;
        paint.setColor(Color.RED);
        canvas.drawText("Total Expenses: " + tvNetChange.getText().toString(), x, y, paint);
        y += 30;
        paint.setColor(Color.DKGRAY);
        paint.setTextSize(12);
        canvas.drawText("Details:", x, y, paint);
        y += 20;
        for (Expense expense : filteredExpensesList) {
            String date = expense.getDate().substring(0, 10);
            String amount = formatCurrency(-expense.getAmount());
            Category cat = dbHelper.getCategoryById(expense.getCategoryId());
            String categoryName = (cat != null) ? cat.getName() : "N/A";
            String line = date + " - " + categoryName + " (" + expense.getDescription() + "): " + amount;
            canvas.drawText(line, x, y, paint);
            y += 18;
        }
        pdfDocument.finishPage(page);

        String fileName = "Expense_Report_" + month + ".pdf";
        OutputStream outputStream = null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IOException("Failed to create MediaStore entry.");
                outputStream = getContentResolver().openOutputStream(uri);
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists()) downloadsDir.mkdirs();
                File file = new File(downloadsDir, fileName);
                outputStream = new FileOutputStream(file);
            }
            if (outputStream == null) throw new IOException("Failed to get output stream.");
            pdfDocument.writeTo(outputStream);
            Toast.makeText(this, "PDF saved successfully to Downloads", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("PDF_ERROR", "Error writing PDF file", e);
        } finally {
            pdfDocument.close();
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}