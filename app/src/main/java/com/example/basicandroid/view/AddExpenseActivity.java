package com.example.basicandroid.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AddExpenseActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private MaterialButton btnClose, btnSave;
    private EditText etAmount;
    private View rowCategory, rowDate, rowTime, rowNote;
    private TextView tvCategoryValue, tvDateValue, tvTimeValue, tvNoteValue;

    // View hiển thị Budget
    private TextView tvBudgetStatus;

    private SwitchMaterial switchRecurring;
    private LinearLayout recurringLayout;
    private View rowStartDate, rowEndDate;
    private TextView tvStartDateValue, tvEndDateValue;
    private View dividerDate, dividerTime;

    // Dữ liệu User
    private int currentUserId = -1;
    private String currentUsername;

    private Calendar selectedDateTime, selectedStartDate, selectedEndDate;
    private int selectedCategoryId = -1;
    private String note = "";

    // Formatters
    private final SimpleDateFormat uiDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat dbDateFormatOnly = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private NumberFormat currencyFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        dbHelper = new DBHelper(this);
        currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        // --- SỬA ĐỔI QUAN TRỌNG: NHẬN USER ID CHÍNH XÁC ---
        Intent intent = getIntent();
        if (intent != null) {
            this.currentUsername = intent.getStringExtra("username");

            // 1. Thử lấy ID bằng key "userId"
            this.currentUserId = intent.getIntExtra("userId", -1);

            // 2. Nếu vẫn là -1, thử lấy bằng key "USER_ID" (dự phòng)
            if (this.currentUserId == -1) {
                this.currentUserId = intent.getIntExtra("USER_ID", -1);
            }
        }

        // 3. Kiểm tra an toàn: Nếu vẫn là -1 -> Báo lỗi và thoát ngay
        if (this.currentUserId == -1) {
            Toast.makeText(this, "Lỗi: Không xác định được người dùng. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // ----------------------------------------------------

        // Khởi tạo ngày tháng
        selectedDateTime = Calendar.getInstance();
        selectedStartDate = Calendar.getInstance();
        selectedEndDate = Calendar.getInstance();
        selectedEndDate.add(Calendar.MONTH, 6); // Mặc định 6 tháng

        initViews();
        initListeners();
        setDefaultValues();
    }

    private void initViews() {
        btnClose = findViewById(R.id.btnClose);
        btnSave = findViewById(R.id.btnSave);
        etAmount = findViewById(R.id.etAmount);

        rowCategory = findViewById(R.id.rowCategory);
        tvBudgetStatus = findViewById(R.id.tvBudgetStatus);

        rowDate = findViewById(R.id.rowDate);
        rowTime = findViewById(R.id.rowTime);
        rowNote = findViewById(R.id.rowNote);

        dividerDate = findViewById(R.id.dividerDate);
        dividerTime = findViewById(R.id.dividerTime);

        tvCategoryValue = rowCategory.findViewById(R.id.tvRowValue);
        tvDateValue = rowDate.findViewById(R.id.tvRowValue);
        tvTimeValue = rowTime.findViewById(R.id.tvRowValue);
        tvNoteValue = rowNote.findViewById(R.id.tvRowValue);

        ((TextView) rowCategory.findViewById(R.id.tvRowTitle)).setText("Category");
        ((TextView) rowDate.findViewById(R.id.tvRowTitle)).setText("Date");
        ((TextView) rowTime.findViewById(R.id.tvRowTitle)).setText("Time");
        ((TextView) rowNote.findViewById(R.id.tvRowTitle)).setText("Note");

        switchRecurring = findViewById(R.id.switchRecurring);
        recurringLayout = findViewById(R.id.recurringLayout);
        rowStartDate = findViewById(R.id.rowStartDate);
        rowEndDate = findViewById(R.id.rowEndDate);

        tvStartDateValue = rowStartDate.findViewById(R.id.tvRowValue);
        tvEndDateValue = rowEndDate.findViewById(R.id.tvRowValue);
        ((TextView) rowStartDate.findViewById(R.id.tvRowTitle)).setText("Start Date");
        ((TextView) rowEndDate.findViewById(R.id.tvRowTitle)).setText("End Date");
    }

    private void setDefaultValues() {
        etAmount.setHint("0");
        tvCategoryValue.setText("Select category");
        tvNoteValue.setText("Add a note...");
        updateDateUI(selectedDateTime, tvDateValue);
        updateDateUI(selectedStartDate, tvStartDateValue);
        updateDateUI(selectedEndDate, tvEndDateValue);
        updateTimeUI();
    }

    private void initListeners() {
        btnClose.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveExpense());

        rowDate.setOnClickListener(v -> showDatePicker(selectedDateTime, tvDateValue, null));
        rowTime.setOnClickListener(v -> showTimePicker());
        rowCategory.setOnClickListener(v -> showCategoryPicker());
        rowNote.setOnClickListener(v -> showNoteDialog());

        switchRecurring.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleRecurringViews(isChecked);
            checkAndDisplayBudget();
        });

        rowStartDate.setOnClickListener(v -> showDatePicker(selectedStartDate, tvStartDateValue, null));
        rowEndDate.setOnClickListener(v -> showEndDatePicker());
    }

    private void toggleRecurringViews(boolean isChecked) {
        recurringLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        rowDate.setVisibility(isChecked ? View.GONE : View.VISIBLE);
        rowTime.setVisibility(isChecked ? View.GONE : View.VISIBLE);
        dividerDate.setVisibility(isChecked ? View.GONE : View.VISIBLE);
        dividerTime.setVisibility(isChecked ? View.GONE : View.VISIBLE);
    }

    private void checkAndDisplayBudget() {
        if (selectedCategoryId == -1) {
            tvBudgetStatus.setVisibility(View.GONE);
            return;
        }

        Calendar targetCal = switchRecurring.isChecked() ? selectedStartDate : selectedDateTime;
        SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        String monthString = monthFormat.format(targetCal.getTime());

        double[] budgetInfo = dbHelper.getBudgetInfo(currentUserId, selectedCategoryId, monthString);

        if (budgetInfo != null) {
            double limit = budgetInfo[0];
            double spent = budgetInfo[1];
            double remaining = limit - spent;

            tvBudgetStatus.setVisibility(View.VISIBLE);

            String text = "Remaining: " + currencyFormatter.format(remaining) +
                    " / Budget: " + currencyFormatter.format(limit);
            tvBudgetStatus.setText(text);

            if (remaining < 0) {
                tvBudgetStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
                tvBudgetStatus.setText("⚠️ Over budget by " + currencyFormatter.format(Math.abs(remaining)));
            } else {
                tvBudgetStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark));
            }
        } else {
            tvBudgetStatus.setVisibility(View.VISIBLE);
            tvBudgetStatus.setText("No budget set for " + monthString);
            tvBudgetStatus.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        }
    }

    // --- CÁC DIALOG PICKER ---

    private static class DatePickerConstraints {
        long minDate; long maxDate;
        DatePickerConstraints(long min, long max) { this.minDate = min; this.maxDate = max; }
    }

    private void showDatePicker(Calendar calendarToUpdate, TextView textViewToUpdate, DatePickerConstraints constraints) {
        int year = calendarToUpdate.get(Calendar.YEAR);
        int month = calendarToUpdate.get(Calendar.MONTH);
        int day = calendarToUpdate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    calendarToUpdate.set(year1, month1, dayOfMonth);
                    updateDateUI(calendarToUpdate, textViewToUpdate);
                    if (calendarToUpdate == selectedDateTime || calendarToUpdate == selectedStartDate) {
                        checkAndDisplayBudget();
                    }
                }, year, month, day);

        if (constraints != null) {
            datePickerDialog.getDatePicker().setMinDate(constraints.minDate);
            datePickerDialog.getDatePicker().setMaxDate(constraints.maxDate);
        }
        datePickerDialog.show();
    }

    private void showEndDatePicker() {
        Calendar minDate = (Calendar) selectedStartDate.clone();
        minDate.set(Calendar.HOUR_OF_DAY, 0); minDate.set(Calendar.MINUTE, 0);
        long minDateTime = minDate.getTimeInMillis();
        Calendar maxDate = Calendar.getInstance(); maxDate.add(Calendar.YEAR, 10);
        long maxDateTime = maxDate.getTimeInMillis();
        DatePickerConstraints constraints = new DatePickerConstraints(minDateTime, maxDateTime);
        showDatePicker(selectedEndDate, tvEndDateValue, constraints);
    }

    private void showCategoryPicker() {
        List<Category> allCategories = dbHelper.getAllCategories();
        List<Category> expenseCategories = allCategories.stream()
                .collect(Collectors.toList());

        if (expenseCategories.isEmpty()) {
            Toast.makeText(this, "No categories found", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] categoryNames = new String[expenseCategories.size()];
        for (int i = 0; i < expenseCategories.size(); i++) {
            categoryNames[i] = expenseCategories.get(i).getName();
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Category");
        builder.setItems(categoryNames, (dialog, which) -> {
            Category selected = expenseCategories.get(which);
            selectedCategoryId = selected.getCategoryId();
            tvCategoryValue.setText(selected.getName());
            checkAndDisplayBudget();
        });
        builder.show();
    }

    private void updateDateUI(Calendar calendar, TextView textView) { textView.setText(uiDateFormat.format(calendar.getTime())); }

    private void showTimePicker() {
        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY); int minute = selectedDateTime.get(Calendar.MINUTE);
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute1) -> {
            selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay); selectedDateTime.set(Calendar.MINUTE, minute1);
            updateTimeUI();
        }, hour, minute, true); timePickerDialog.show();
    }

    private void updateTimeUI() { SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault()); tvTimeValue.setText(timeFormat.format(selectedDateTime.getTime())); }

    private void showNoteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this); builder.setTitle("Note");
        View viewInflated = LayoutInflater.from(this).inflate(R.layout.note_dialog, null);
        final EditText input = viewInflated.findViewById(R.id.etNoteInput); input.setText(this.note);
        builder.setView(viewInflated);
        builder.setPositiveButton("Save", (dialog, which) -> { this.note = input.getText().toString(); tvNoteValue.setText(this.note.isEmpty() ? "Add a note..." : this.note); });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel()); builder.show();
    }

    // --- LOGIC LƯU CHI TIÊU ---

    private void saveExpense() {
        String amountString = etAmount.getText().toString();
        if (amountString.isEmpty()) { Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show(); return; }
        double amount;
        try {
            amount = Double.parseDouble(amountString);
            if (amount <= 0) { Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show(); return; }
        } catch (NumberFormatException e) { Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show(); return; }
        if (selectedCategoryId == -1) { Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show(); return; }

        String description = this.note;
        boolean isRecurring = switchRecurring.isChecked();

        if (isRecurring) {
            processRecurringExpense(description, amount);
        } else {
            processSingleExpense(description, amount);
        }
    }

    private void processSingleExpense(String description, double amount) {
        String dateString = dbDateFormat.format(selectedDateTime.getTime());
        // Lưu với currentUserId đã xác thực
        int statusCode = dbHelper.addExpense(description, amount, dateString, null, null, selectedCategoryId, false, currentUserId, null);
        handleSaveStatus(statusCode, 1);
    }

    private void processRecurringExpense(String description, double amount) {
        if (selectedStartDate.after(selectedEndDate)) {
            Toast.makeText(this, "Start date must be on or before end date", Toast.LENGTH_SHORT).show(); return;
        }
        String startDateString = dbDateFormatOnly.format(selectedStartDate.getTime());
        String endDateString = dbDateFormatOnly.format(selectedEndDate.getTime());
        Calendar loopCalendar = (Calendar) selectedStartDate.clone();
        Calendar endDateCal = (Calendar) selectedEndDate.clone();
        endDateCal.set(Calendar.HOUR_OF_DAY, 23); endDateCal.set(Calendar.MINUTE, 59);

        boolean allSuccess = true; boolean anyOverBudget = false; int count = 0;

        while (!loopCalendar.after(endDateCal)) {
            String dateString = dbDateFormatOnly.format(loopCalendar.getTime());
            // Lưu với currentUserId đã xác thực
            int statusCode = dbHelper.addExpense(description, amount, dateString, startDateString, endDateString, selectedCategoryId, true, currentUserId, null);

            if (statusCode == 0) allSuccess = false;
            if (statusCode == 2) anyOverBudget = true;
            if (!allSuccess) break;
            count++;
            loopCalendar.add(Calendar.MONTH, 1);
        }

        if (!allSuccess) { Toast.makeText(this, "Error: Could not save recurring expenses", Toast.LENGTH_SHORT).show(); }
        else if (anyOverBudget) { handleSaveStatus(2, count); }
        else { handleSaveStatus(1, count); }
    }

    private void handleSaveStatus(int statusCode, int count) {
        switch (statusCode) {
            case 1:
                String msgSuccess = (count == 1) ? "Expense saved!" : count + " recurring expenses saved!";
                Toast.makeText(this, msgSuccess, Toast.LENGTH_SHORT).show();
                finish();
                break;
            case 2:
                showOverBudgetDialog();
                new Handler(Looper.getMainLooper()).postDelayed(() -> finish(), 3000);
                break;
            default:
                Toast.makeText(this, "Error: Could not save expense", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void showOverBudgetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Warning: Budget Exceeded");
        builder.setMessage("You have exceeded your budget. Expense saved, but check your spending!");
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        final AlertDialog dialog = builder.create();
        dialog.show();
        new Handler(Looper.getMainLooper()).postDelayed(() -> { if (dialog.isShowing()) dialog.dismiss(); }, 3000);
    }
}