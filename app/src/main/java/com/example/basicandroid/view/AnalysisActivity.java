package com.example.basicandroid.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast; // <-- THÊM IMPORT

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;
import com.example.basicandroid.adapter.ExpenseAdapter;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.CategoryWithBudget;
import com.example.basicandroid.model.Expense;
import com.example.basicandroid.model.User;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalysisActivity extends AppCompatActivity {

    // --- Enums for State Management ---
    private enum PeriodType { WEEK, MONTH, YEAR }
    private enum ChartType { PIE, BAR }

    // --- Views ---
    private TabLayout tabLayoutPeriod, tabLayoutType;
    private ImageView ivDateBack, ivDateForward;
    private TextView tvDateRange, tvSummaryExpense, tvBudgetMonth, tvListHeader;
    private PieChart pieChart;
    private BarChart barChart;
    private MaterialButtonToggleGroup toggleButtonChartType;
    private RecyclerView transactionsRecyclerViewAnalysis;
    private BottomNavigationView bottomNavigationView;
    private FloatingActionButton fab;

    // Views (Header)
    private TextView tvAdminUsername;
    private LinearLayout btnAdminProfile;
    private ImageView ivExit;

    // --- DB & Data ---
    private DBHelper dbHelper;
    private int currentUserId = -1; // Mặc định là -1 để kiểm tra lỗi
    private List<Expense> allUserExpenses = new ArrayList<>();
    private List<Expense> filteredTransactions = new ArrayList<>();
    private ExpenseAdapter transactionAdapter;

    // --- State ---
    private LocalDate currentDate;
    private PeriodType currentPeriod = PeriodType.WEEK;
    private ChartType currentChart = ChartType.PIE;

    // --- Formatters ---
    private final DateTimeFormatter dbDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final Locale localeVN = new Locale("vi", "VN");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(localeVN);
    private final Locale localeEN = Locale.ENGLISH;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        dbHelper = new DBHelper(this);

        // --- 1. NHẬN USER ID AN TOÀN ---
        Intent intent = getIntent();
        if (intent != null) {
            // Thử lấy key "userId" trước
            currentUserId = intent.getIntExtra("userId", -1);
            // Nếu không có, thử lấy key "USER_ID"
            if (currentUserId == -1) {
                currentUserId = intent.getIntExtra("USER_ID", -1);
            }
        }

        // Kiểm tra nếu không tìm thấy User hợp lệ
        if (currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // -------------------------------

        currentDate = LocalDate.now();

        initViews();
        loadUserData();
        setupToolbarListeners();
        setupNavigation();
        setupPeriodTabs();
        setupTypeTabs();
        setupChartToggle();
        setupDateNavigator();
        setupRecyclerView();

        loadAllDataFromDB();
        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentUserId != -1) {
            loadAllDataFromDB();
            updateUI();
        }
    }

    private void initViews() {
        // Views Header
        tvAdminUsername = findViewById(R.id.tvAdminUsername);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        ivExit = findViewById(R.id.ivExit);

        // Views nội dung
        tabLayoutPeriod = findViewById(R.id.tabLayoutPeriod);
        tabLayoutType = findViewById(R.id.tabLayoutType);
        ivDateBack = findViewById(R.id.ivDateBack);
        ivDateForward = findViewById(R.id.ivDateForward);
        tvDateRange = findViewById(R.id.tvDateRange);
        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        toggleButtonChartType = findViewById(R.id.toggleButtonChartType);
        tvSummaryExpense = findViewById(R.id.tvSummaryExpense);
        tvBudgetMonth = findViewById(R.id.tvBudgetMonth);
        tvListHeader = findViewById(R.id.tvListHeader);
        transactionsRecyclerViewAnalysis = findViewById(R.id.transactionsRecyclerViewAnalysis);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        fab = findViewById(R.id.fab);

        toggleButtonChartType.check(R.id.btnPieChart);
    }

    private void loadUserData() {
        User user = dbHelper.getUserById(currentUserId);
        if (user != null) {
            tvAdminUsername.setText("Hello, " + user.getUsername());
        } else {
            tvAdminUsername.setText("Hello, User");
        }

        btnAdminProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentActivity.class);
            // Truyền cả 2 key để đảm bảo Activity kia nhận được
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    private void setupToolbarListeners() {
        ivExit.setOnClickListener(v -> {
            finish(); // Đóng Activity hiện tại
        });
    }

    private void setupNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_analysis);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_history) {
                Intent intent = new Intent(this, CalendarActivity.class);
                // Truyền ID sang CalendarActivity
                intent.putExtra("USER_ID", currentUserId);
                intent.putExtra("userId", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_analysis) {
                return true;
            }
            return false;
        });

        fab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddExpenseActivity.class);
            // Truyền ID sang AddExpenseActivity
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    private void setupPeriodTabs() {
        tabLayoutPeriod.addTab(tabLayoutPeriod.newTab().setText("Week"));
        tabLayoutPeriod.addTab(tabLayoutPeriod.newTab().setText("Month"));
        tabLayoutPeriod.addTab(tabLayoutPeriod.newTab().setText("Year"));

        tabLayoutPeriod.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: currentPeriod = PeriodType.WEEK; break;
                    case 1: currentPeriod = PeriodType.MONTH; break;
                    case 2: currentPeriod = PeriodType.YEAR; break;
                }
                currentDate = LocalDate.now();
                updateUI();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupTypeTabs() {
        // Ẩn Tab (Chi Tiêu/Thu Nhập) vì ứng dụng chỉ quản lý chi tiêu
        tabLayoutType.setVisibility(View.GONE);
    }

    private void setupChartToggle() {
        toggleButtonChartType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnPieChart) {
                    currentChart = ChartType.PIE;
                    pieChart.setVisibility(View.VISIBLE);
                    barChart.setVisibility(View.GONE);
                } else if (checkedId == R.id.btnBarChart) {
                    currentChart = ChartType.BAR;
                    pieChart.setVisibility(View.GONE);
                    barChart.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setupDateNavigator() {
        ivDateBack.setOnClickListener(v -> navigateDate(-1));
        ivDateForward.setOnClickListener(v -> navigateDate(1));
    }

    private void setupRecyclerView() {
        transactionAdapter = new ExpenseAdapter(filteredTransactions, dbHelper, currentUserId);
        transactionsRecyclerViewAnalysis.setLayoutManager(new LinearLayoutManager(this));
        transactionsRecyclerViewAnalysis.setAdapter(transactionAdapter);
    }

    // --- DATA LOADING & UI UPDATE ---

    private void loadAllDataFromDB() {
        allUserExpenses.clear();
        // Lấy dữ liệu CỦA USER ĐANG ĐĂNG NHẬP
        allUserExpenses.addAll(dbHelper.getExpensesForPeriod(currentUserId, "%"));
    }

    private void navigateDate(int direction) {
        switch (currentPeriod) {
            case WEEK: currentDate = currentDate.plusWeeks(direction); break;
            case MONTH: currentDate = currentDate.plusMonths(direction); break;
            case YEAR: currentDate = currentDate.plusYears(direction); break;
        }
        updateUI();
    }

    private void updateUI() {
        updateDateRangeTextView();

        List<Expense> periodExpenses = filterExpensesByPeriod();
        double totalExpense = calculateExpenseTotal(periodExpenses);

        double totalBudget = 0;
        String budgetMonthPattern = "N/A";

        if (currentPeriod == PeriodType.MONTH) {
            budgetMonthPattern = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        } else if (currentPeriod == PeriodType.WEEK) {
            // Logic ngân sách theo tuần có thể cần điều chỉnh tuỳ nghiệp vụ,
            // tạm thời lấy ngân sách của tháng chứa tuần đó
            budgetMonthPattern = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        }

        if (!budgetMonthPattern.equals("N/A")) {
            List<CategoryWithBudget> budgets = dbHelper.getCategoriesAndBudgets(currentUserId, budgetMonthPattern);
            for(CategoryWithBudget b : budgets) {
                totalBudget += b.getMonthlyBudget();
            }
        }

        tvSummaryExpense.setText(formatCurrency(-totalExpense));
        tvBudgetMonth.setText(formatCurrency(totalBudget));
        double netTotal = totalBudget - totalExpense;
        tvListHeader.setText("Remaining: " + formatCurrency(netTotal));

        updatePieChart(periodExpenses);
        updateBarChart(periodExpenses);

        filteredTransactions.clear();
        filteredTransactions.addAll(periodExpenses);
        transactionAdapter.notifyDataSetChanged();
    }

    // --- HELPER FUNCTIONS ---

    private void updateDateRangeTextView() {
        String rangeText;
        DateTimeFormatter weekFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", localeEN);
        switch (currentPeriod) {
            case WEEK:
                LocalDate startOfWeek = currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate endOfWeek = currentDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                rangeText = startOfWeek.format(weekFormatter) + " - " + endOfWeek.format(weekFormatter);
                break;
            case MONTH:
                rangeText = currentDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", localeEN));
                break;
            case YEAR:
                rangeText = currentDate.format(DateTimeFormatter.ofPattern("yyyy", localeEN));
                break;
            default:
                rangeText = "N/A";
        }
        tvDateRange.setText(rangeText);
    }

    private List<Expense> filterExpensesByPeriod() {
        List<Expense> filtered = new ArrayList<>();
        LocalDate startDate, endDate;
        switch (currentPeriod) {
            case WEEK:
                startDate = currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                endDate = currentDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                break;
            case MONTH:
                startDate = currentDate.withDayOfMonth(1);
                endDate = currentDate.with(TemporalAdjusters.lastDayOfMonth());
                break;
            default: // YEAR
                startDate = currentDate.withDayOfYear(1);
                endDate = currentDate.with(TemporalAdjusters.lastDayOfYear());
                break;
        }
        for (Expense expense : allUserExpenses) {
            if (expense.getDate() == null) continue;
            LocalDate expenseDate = LocalDate.parse(expense.getDate().substring(0, 10), dbDateFormatter);
            if (!expenseDate.isBefore(startDate) && !expenseDate.isAfter(endDate)) {
                filtered.add(expense);
            }
        }
        return filtered;
    }

    private double calculateExpenseTotal(List<Expense> expenses) {
        double total = 0;
        for (Expense e : expenses) total += e.getAmount();
        return total;
    }

    private String formatCurrency(double amount) {
        return currencyFormatter.format(amount);
    }

    // --- CHARTING FUNCTIONS ---

    private void updatePieChart(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No expenses this period");
            pieChart.invalidate();
            return;
        }
        Map<Integer, Double> categorySpending = new HashMap<>();
        for (Expense e : expenses) {
            categorySpending.put(e.getCategoryId(), categorySpending.getOrDefault(e.getCategoryId(), 0.0) + e.getAmount());
        }
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : categorySpending.entrySet()) {
            Category cat = dbHelper.getCategoryById(entry.getKey());
            String catName = (cat != null) ? cat.getName() : "Other";
            entries.add(new PieEntry(entry.getValue().floatValue(), catName));
        }
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));
        dataSet.setSliceSpace(3f);
        PieData data = new PieData(dataSet);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setUsePercentValues(true);
        pieChart.getLegend().setEnabled(false);
        pieChart.setData(data);
        pieChart.invalidate();
    }

    private void updateBarChart(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            barChart.clear();
            barChart.setNoDataText("No expenses this period");
            barChart.invalidate();
            return;
        }
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        if (currentPeriod == PeriodType.WEEK) {
            Map<DayOfWeek, Double> dailyTotals = new HashMap<>();
            for (Expense e : expenses) {
                LocalDate d = LocalDate.parse(e.getDate().substring(0, 10));
                DayOfWeek dow = d.getDayOfWeek();
                dailyTotals.put(dow, dailyTotals.getOrDefault(dow, 0.0) + e.getAmount());
            }
            String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
            DayOfWeek[] dows = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY};
            for (int i = 0; i < 7; i++) {
                double total = dailyTotals.getOrDefault(dows[i], 0.0);
                entries.add(new BarEntry(i, (float) total));
                labels.add(days[i]);
            }
        } else {
            Map<Integer, Double> categorySpending = new HashMap<>();
            for (Expense e : expenses) {
                categorySpending.put(e.getCategoryId(), categorySpending.getOrDefault(e.getCategoryId(), 0.0) + e.getAmount());
            }
            int i = 0;
            for (Map.Entry<Integer, Double> entry : categorySpending.entrySet()) {
                Category cat = dbHelper.getCategoryById(entry.getKey());
                String catName = (cat != null) ? cat.getName() : "Other";
                entries.add(new BarEntry(i, entry.getValue().floatValue()));
                labels.add(catName);
                i++;
            }
        }
        BarDataSet dataSet = new BarDataSet(entries, "Expense");
        dataSet.setColor(ColorTemplate.MATERIAL_COLORS[0]);
        dataSet.setValueTextColor(Color.WHITE);
        BarData data = new BarData(dataSet);
        barChart.setData(data);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setTextColor(Color.WHITE);
        barChart.getAxisLeft().setTextColor(Color.WHITE);
        barChart.getAxisRight().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.getDescription().setEnabled(false);
        barChart.invalidate();
    }
}