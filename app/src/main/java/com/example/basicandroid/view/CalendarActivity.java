package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast; // <-- THÊM IMPORT

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;
import com.example.basicandroid.adapter.CalendarAdapter;
import com.example.basicandroid.adapter.ExpenseAdapter;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.CategoryWithBudget;
import com.example.basicandroid.model.Expense;
import com.example.basicandroid.model.User;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity implements CalendarAdapter.OnDayClickListener {

    // Views
    private ImageView ivCalendarBack, ivCalendarForward;
    private TextView tvMonthYear;
    private RecyclerView calendarRecyclerView;
    private RecyclerView transactionsRecyclerView;
    private BottomNavigationView bottomNavigationView;
    private FloatingActionButton fab;

    // Thẻ Tóm Tắt
    private TextView tvBudgetLabel, tvBudgetValue;
    private TextView tvExpenseLabel, tvExpenseValue;
    private TextView tvTotalLabel, tvTotalValue;

    // Views (Header)
    private TextView tvAdminUsername;
    private LinearLayout btnAdminProfile;
    private TextView btnDashboard;
    private LinearLayout btnExit;

    // Database
    private DBHelper dbHelper;
    private int currentUserId = -1; // <-- SỬA: Mặc định là -1 để kiểm tra lỗi

    // Data
    private LocalDate selectedDate;
    private List<Expense> allUserExpenses = new ArrayList<>();
    private List<Expense> expensesForSelectedDay = new ArrayList<>();

    // Adapters
    private CalendarAdapter calendarAdapter;
    private ExpenseAdapter transactionAdapter;

    // Formatters
    private final DateTimeFormatter dbDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final Locale localeVN = new Locale("vi", "VN");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(localeVN);
    private final Locale localeEN = Locale.ENGLISH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        dbHelper = new DBHelper(this);

        // --- 1. NHẬN USER ID AN TOÀN (LOGIC MỚI) ---
        Intent intent = getIntent();
        if (intent != null) {
            // Thử lấy key "userId" trước
            currentUserId = intent.getIntExtra("userId", -1);
            // Nếu không có, thử lấy key "USER_ID"
            if (currentUserId == -1) {
                currentUserId = intent.getIntExtra("USER_ID", -1);
            }
        }

        // Kiểm tra an toàn: Nếu không tìm thấy User hợp lệ
        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng.", Toast.LENGTH_LONG).show();
            finish(); // Đóng Activity ngay lập tức
            return;
        }
        // --------------------------------------------

        selectedDate = LocalDate.now();

        initViews();
        loadUserData();
        initListeners();
        setupCalendarRecyclerView();
        setupTransactionRecyclerView();
        setupNavigation();

        loadAllExpensesFromDB();
        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_history);
        }
        // Chỉ tải lại dữ liệu nếu user hợp lệ
        if (currentUserId != -1) {
            loadAllExpensesFromDB();
            updateUI();
        }
    }

    private void initViews() {
        // Views Header
        tvAdminUsername = findViewById(R.id.tvAdminUsername);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        btnDashboard = findViewById(R.id.btnDashboard);
        btnExit = findViewById(R.id.btnExit);

        // Views Lịch
        ivCalendarBack = findViewById(R.id.ivCalendarBack);
        ivCalendarForward = findViewById(R.id.ivCalendarForward);
        tvMonthYear = findViewById(R.id.tvMonthYear);
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView);

        // Views Tóm tắt
        tvBudgetLabel = findViewById(R.id.tvBudgetLabel);
        tvBudgetValue = findViewById(R.id.tvBudgetValue);
        tvExpenseLabel = findViewById(R.id.tvExpenseLabel);
        tvExpenseValue = findViewById(R.id.tvExpenseValue);
        tvTotalLabel = findViewById(R.id.tvTotalLabel);
        tvTotalValue = findViewById(R.id.tvTotalValue);

        transactionsRecyclerView = findViewById(R.id.transactionsRecyclerView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        fab = findViewById(R.id.fab);
    }

    private void loadUserData() {
        User user = dbHelper.getUserById(currentUserId);
        if (user != null) {
            tvAdminUsername.setText("Hello, " + user.getUsername());
        }

        btnAdminProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentActivity.class); // Chuyển đến trang Profile (StudentActivity)
            // Truyền ID đầy đủ
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    private void initListeners() {
        ivCalendarBack.setOnClickListener(v -> previousMonth());
        ivCalendarForward.setOnClickListener(v -> nextMonth());

        // Nút Dashboard -> Về StudentActivity (Profile)
        btnDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, StudentActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("userId", currentUserId);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            // finish(); // Tuỳ bạn có muốn đóng Calendar hay không
        });

        // Nút Exit -> Hỏi trước khi thoát
        btnExit.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm Exit")
                    .setMessage("Do you want to close this screen?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        finish(); // Đóng Activity hiện tại
                    })
                    .setNegativeButton("Cancel", null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        });
    }

    private void setupCalendarRecyclerView() {
        calendarAdapter = new CalendarAdapter(new ArrayList<>(), this);
        calendarRecyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        calendarRecyclerView.setAdapter(calendarAdapter);
    }

    private void setupTransactionRecyclerView() {
        transactionAdapter = new ExpenseAdapter(expensesForSelectedDay, dbHelper, currentUserId);
        transactionsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionsRecyclerView.setAdapter(transactionAdapter);
    }

    private void setupNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_history);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_history) {
                return true;
            } else if (itemId == R.id.nav_analysis) {
                Intent intent = new Intent(this, AnalysisActivity.class);
                // Truyền ID sang AnalysisActivity
                intent.putExtra("USER_ID", currentUserId);
                intent.putExtra("userId", currentUserId);
                startActivity(intent);
                return true;
            }
            return false;
        });

        fab.setOnClickListener(v -> {
            final CharSequence[] options = { "Add Expense", "Cancel" };
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("What would you like to add?");
            builder.setItems(options, (dialog, item) -> {
                if (options[item].equals("Add Expense")) {
                    Intent intent = new Intent(this, AddExpenseActivity.class);
                    // Truyền ID sang AddExpenseActivity
                    intent.putExtra("USER_ID", currentUserId);
                    intent.putExtra("userId", currentUserId);
                    intent.putExtra("username", tvAdminUsername.getText().toString().replace("Hello, ", "")); // Truyền thêm username nếu cần
                    startActivity(intent);
                } else if (options[item].equals("Cancel")) {
                    dialog.dismiss();
                }
            });
            builder.show();
        });
    }

    private void loadAllExpensesFromDB() {
        allUserExpenses.clear();
        // Lấy dữ liệu theo currentUserId đã xác thực
        allUserExpenses.addAll(dbHelper.getExpensesForPeriod(currentUserId, "%"));
    }

    private void updateUI() {
        tvMonthYear.setText(formatMonthYear(selectedDate));
        ArrayList<LocalDate> daysInMonth = generateDaysInMonth(selectedDate);
        calendarAdapter.setDays(daysInMonth, selectedDate);
        calendarAdapter.notifyDataSetChanged();
        updateSummaryCard();
        onDayClick(selectedDate);
    }

    private void updateSummaryCard() {
        double totalExpense = 0;
        double totalBudget = 0;

        String budgetMonth = YearMonth.from(selectedDate).toString(); // "2025-11"

        for (Expense expense : allUserExpenses) {
            if (expense.getDate() != null && expense.getDate().startsWith(budgetMonth)) {
                totalExpense += expense.getAmount();
            }
        }

        List<CategoryWithBudget> budgets = dbHelper.getCategoriesAndBudgets(currentUserId, budgetMonth);
        for (CategoryWithBudget b : budgets) {
            totalBudget += b.getMonthlyBudget();
        }

        tvBudgetValue.setText(formatCurrency(totalBudget));
        tvExpenseValue.setText(formatCurrency(-totalExpense));
        tvTotalValue.setText(formatCurrency(totalBudget - totalExpense));
    }

    @Override
    public void onDayClick(LocalDate date) {
        if (date == null) return;
        selectedDate = date;
        calendarAdapter.updateSelectedDate(date);
        calendarAdapter.notifyDataSetChanged();

        expensesForSelectedDay.clear();
        String selectedDateString = date.format(dbDateFormatter);

        for (Expense expense : allUserExpenses) {
            if (expense.getDate() != null && expense.getDate().startsWith(selectedDateString)) {
                expensesForSelectedDay.add(expense);
            }
        }
        transactionAdapter.notifyDataSetChanged();
    }

    // --- HÀM HỖ TRỢ LỊCH ---

    private void previousMonth() {
        selectedDate = selectedDate.minusMonths(1);
        updateUI();
    }

    private void nextMonth() {
        selectedDate = selectedDate.plusMonths(1);
        updateUI();
    }

    private String formatMonthYear(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", localeEN);
        return date.format(formatter);
    }

    private ArrayList<LocalDate> generateDaysInMonth(LocalDate date) {
        ArrayList<LocalDate> daysInMonthArray = new ArrayList<>();
        YearMonth yearMonth = YearMonth.from(date);
        int firstDayOfMonth = date.withDayOfMonth(1).getDayOfWeek().getValue();
        int daysToPrepend = firstDayOfMonth - 1;
        if (daysToPrepend == -1) daysToPrepend = 6;
        LocalDate startOfGrid = date.withDayOfMonth(1).minusDays(daysToPrepend);
        for (int i = 0; i < 42; i++) {
            daysInMonthArray.add(startOfGrid.plusDays(i));
        }
        return daysInMonthArray;
    }

    private String formatCurrency(double amount) {
        return currencyFormatter.format(amount);
    }
}