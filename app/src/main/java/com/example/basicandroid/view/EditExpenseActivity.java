package com.example.basicandroid.view;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import com.example.basicandroid.model.Expense;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class EditExpenseActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private MaterialButton btnClose, btnSave;
    private EditText etAmount;
    private View rowCategory, rowDate, rowTime, rowNote;
    private TextView tvCategoryValue, tvDateValue, tvTimeValue, tvNoteValue;
    private View dividerDate, dividerTime;

    // Phần Định kỳ
    private SwitchMaterial switchRecurring;
    private LinearLayout recurringLayout;
    private View rowStartDate, rowEndDate;
    private TextView tvStartDateValue, tvEndDateValue;

    // Dữ liệu
    private int currentUserId = -1;
    private int expenseIdToEdit = -1;
    private Expense currentExpense;

    // Calendar
    private Calendar selectedDateTime, selectedStartDate, selectedEndDate;
    private int selectedCategoryId = -1;
    private String note = "";

    // Formatters
    private final SimpleDateFormat uiDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat dbDateFormatOnly = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_expense);

        dbHelper = new DBHelper(this);

        // --- 1. NHẬN USER ID & EXPENSE ID AN TOÀN ---
        Intent intent = getIntent();
        if (intent != null) {
            // Lấy User ID
            currentUserId = intent.getIntExtra("userId", -1);
            if (currentUserId == -1) {
                currentUserId = intent.getIntExtra("USER_ID", -1);
            }
            // Lấy Expense ID
            expenseIdToEdit = intent.getIntExtra("EXPENSE_ID", -1);
        }

        // Kiểm tra lỗi
        if (currentUserId == -1 || expenseIdToEdit == -1) {
            Toast.makeText(this, "Error: Data missing. Please try again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // ---------------------------------------------

        selectedDateTime = Calendar.getInstance();
        selectedStartDate = Calendar.getInstance();
        selectedEndDate = Calendar.getInstance();
        selectedEndDate.add(Calendar.MONTH, 6); // Mặc định 6 tháng

        initViews();
        initListeners();
        loadExpenseData();
    }

    private void initViews() {
        btnClose = findViewById(R.id.btnClose);
        btnSave = findViewById(R.id.btnSave);
        etAmount = findViewById(R.id.etAmount);

        rowCategory = findViewById(R.id.rowCategory);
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

    private void initListeners() {
        btnClose.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveExpense());

        // Chọn ngày thường
        rowDate.setOnClickListener(v -> showDatePicker(selectedDateTime, tvDateValue, null));
        rowTime.setOnClickListener(v -> showTimePicker());
        rowCategory.setOnClickListener(v -> showCategoryPicker());
        rowNote.setOnClickListener(v -> showNoteDialog());

        // Toggle Recurring
        switchRecurring.setOnCheckedChangeListener((buttonView, isChecked) -> {
            toggleRecurringViews(isChecked);
        });

        // Chọn ngày Định kỳ
        rowStartDate.setOnClickListener(v -> showDatePicker(selectedStartDate, tvStartDateValue, null));
        rowEndDate.setOnClickListener(v -> showEndDatePicker());
    }

    private void loadExpenseData() {
        // Lấy danh sách expense của User hiện tại để tìm
        List<Expense> allExpenses = dbHelper.getExpensesForPeriod(currentUserId, "%");
        for (Expense e : allExpenses) {
            if (e.getExpenseId() == expenseIdToEdit) {
                currentExpense = e;
                break;
            }
        }

        if (currentExpense == null) {
            Toast.makeText(this, "Error: Could not load expense.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Đổ dữ liệu lên UI
        etAmount.setText(String.format(Locale.US, "%.0f", currentExpense.getAmount()));
        note = currentExpense.getDescription();
        tvNoteValue.setText(note.isEmpty() ? "Add a note..." : note);
        selectedCategoryId = currentExpense.getCategoryId();
        updateCategoryUI();

        boolean isRecurring = currentExpense.isRecurring();
        switchRecurring.setChecked(isRecurring);
        toggleRecurringViews(isRecurring);

        if (isRecurring) {
            // Parse ngày định kỳ
            try {
                if (currentExpense.getStartDate() != null) {
                    selectedStartDate.setTime(dbDateFormatOnly.parse(currentExpense.getStartDate().trim()));
                }
                if (currentExpense.getEndDate() != null) {
                    selectedEndDate.setTime(dbDateFormatOnly.parse(currentExpense.getEndDate().trim()));
                }
                // Vẫn load ngày hiển thị cho chắc
                if (currentExpense.getDate() != null) {
                    selectedDateTime.setTime(dbDateFormatOnly.parse(currentExpense.getDate().trim()));
                }
            } catch (ParseException | NullPointerException e) {
                Log.e("EditExpense", "Error parsing recurring dates", e);
            }
            updateDateUI(selectedStartDate, tvStartDateValue);
            updateDateUI(selectedEndDate, tvEndDateValue);
            updateDateUI(selectedDateTime, tvDateValue); // Chỉ để hiển thị nếu cần
            updateTimeUI();
        } else {
            // Parse ngày thường
            try {
                if (currentExpense.getDate() != null) {
                    selectedDateTime.setTime(dbDateFormat.parse(currentExpense.getDate().trim()));
                }
            } catch (ParseException | NullPointerException e) {
                Log.e("EditExpense", "Error parsing date from DB", e);
            }
            updateDateUI(selectedDateTime, tvDateValue);
            updateTimeUI();

            // Cập nhật text cho Start/End date để nếu user bật switch thì có sẵn ngày
            updateDateUI(selectedStartDate, tvStartDateValue);
            updateDateUI(selectedEndDate, tvEndDateValue);
        }
    }

    private void toggleRecurringViews(boolean isChecked) {
        recurringLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        rowDate.setVisibility(isChecked ? View.GONE : View.VISIBLE);
        rowTime.setVisibility(isChecked ? View.GONE : View.VISIBLE);
        dividerDate.setVisibility(isChecked ? View.GONE : View.VISIBLE);
        dividerTime.setVisibility(isChecked ? View.GONE : View.VISIBLE);
    }

    // --- UI Update Helpers ---

    private void updateDateUI(Calendar calendar, TextView textView) {
        textView.setText(uiDateFormat.format(calendar.getTime()));
    }

    private void updateTimeUI() {
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        tvTimeValue.setText(timeFormat.format(selectedDateTime.getTime()));
    }

    private void updateCategoryUI() {
        if (selectedCategoryId != -1) {
            Category cat = dbHelper.getCategoryById(selectedCategoryId);
            tvCategoryValue.setText(cat != null ? cat.getName() : "Unknown");
        } else {
            tvCategoryValue.setText("Select Category");
        }
    }

    // --- Pickers ---

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    updateTimeUI();
                },
                selectedDateTime.get(Calendar.HOUR_OF_DAY),
                selectedDateTime.get(Calendar.MINUTE),
                true);
        timePickerDialog.show();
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
        });
        builder.show();
    }

    private void showNoteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Note");
        View viewInflated = LayoutInflater.from(this).inflate(R.layout.note_dialog, null);
        final EditText input = viewInflated.findViewById(R.id.etNoteInput);
        input.setText(this.note);
        builder.setView(viewInflated);
        builder.setPositiveButton("Save", (dialog, which) -> {
            this.note = input.getText().toString();
            tvNoteValue.setText(this.note.isEmpty() ? "Add a note..." : this.note);
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- Date Picker Logic ---

    private static class DatePickerConstraints {
        long minDate;
        long maxDate;
        DatePickerConstraints(long min, long max) {
            this.minDate = min;
            this.maxDate = max;
        }
    }

    private void showDatePicker(Calendar calendarToUpdate, TextView textViewToUpdate, DatePickerConstraints constraints) {
        int year = calendarToUpdate.get(Calendar.YEAR);
        int month = calendarToUpdate.get(Calendar.MONTH);
        int day = calendarToUpdate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    calendarToUpdate.set(year1, month1, dayOfMonth);
                    updateDateUI(calendarToUpdate, textViewToUpdate);
                }, year, month, day);

        if (constraints != null) {
            datePickerDialog.getDatePicker().setMinDate(constraints.minDate);
            datePickerDialog.getDatePicker().setMaxDate(constraints.maxDate);
        }
        datePickerDialog.show();
    }

    private void showEndDatePicker() {
        // Min Date = Start Date
        Calendar minDate = (Calendar) selectedStartDate.clone();
        minDate.set(Calendar.HOUR_OF_DAY, 0);
        minDate.set(Calendar.MINUTE, 0);
        long minDateTime = minDate.getTimeInMillis();

        // Max Date = 10 năm sau
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, 10);
        long maxDateTime = maxDate.getTimeInMillis();

        DatePickerConstraints constraints = new DatePickerConstraints(minDateTime, maxDateTime);
        showDatePicker(selectedEndDate, tvEndDateValue, constraints);
    }

    // --- LOGIC LƯU (SAVE) ---

    private void saveExpense() {
        // 1. Validate
        String amountString = etAmount.getText().toString();
        if (amountString.isEmpty()) { Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show(); return; }
        double amount;
        try {
            amount = Double.parseDouble(amountString);
            if (amount <= 0) { Toast.makeText(this, "Amount must be greater than 0", Toast.LENGTH_SHORT).show(); return; }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show(); return;
        }
        if (selectedCategoryId == -1) { Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show(); return; }

        String description = this.note;
        boolean isRecurring = switchRecurring.isChecked();
        boolean wasRecurring = currentExpense.isRecurring();

        // 2. Phân loại xử lý
        if (!wasRecurring && !isRecurring) {
            // Case 1: Thường -> Thường (Update đơn giản)
            processSingleUpdate(description, amount);
        }
        else if (wasRecurring && isRecurring) {
            // Case 2: Định kỳ -> Định kỳ (Xóa nhóm cũ, tạo nhóm mới)
            processRecurringUpdate(description, amount);
        }
        else {
            // Case 3: Chuyển đổi (Thường <-> Định kỳ) (Xóa cũ, tạo mới)
            processRecurringUpdate(description, amount);
        }
    }

    private void processSingleUpdate(String description, double amount) {
        String dateString = dbDateFormat.format(selectedDateTime.getTime());

        // Gọi DB Update
        int statusCode = dbHelper.updateExpense(
                expenseIdToEdit,
                description,
                amount,
                dateString,
                null, // startDate
                null, // endDate
                selectedCategoryId,
                false, // isRecurring
                currentUserId, // Dữ liệu User
                null
        );

        handleSaveStatus(statusCode, 1);
    }

    private void processRecurringUpdate(String description, double amount) {
        // 1. XÓA DỮ LIỆU CŨ
        int oldCategoryId = currentExpense.getCategoryId();
        String oldStartDate = currentExpense.getStartDate();

        if (!currentExpense.isRecurring()) {
            // Nếu cũ là thường -> Xóa 1 cái
            dbHelper.deleteExpense(currentExpense.getExpenseId(), currentUserId);
        } else if (oldStartDate != null && !oldStartDate.isEmpty()) {
            // Nếu cũ là định kỳ -> Xóa cả nhóm theo StartDate và Category
            dbHelper.deleteRecurringExpenseGroup(currentUserId, oldCategoryId, oldStartDate);
        }

        // 2. THÊM DỮ LIỆU MỚI
        if (switchRecurring.isChecked()) {
            // Thêm lại chuỗi mới
            if (selectedStartDate.after(selectedEndDate)) {
                Toast.makeText(this, "Start date must be on or before end date", Toast.LENGTH_SHORT).show();
                return;
            }

            String newStartDate = dbDateFormatOnly.format(selectedStartDate.getTime());
            String newEndDate = dbDateFormatOnly.format(selectedEndDate.getTime());
            Calendar loopCalendar = (Calendar) selectedStartDate.clone();
            Calendar endDateCal = (Calendar) selectedEndDate.clone();
            endDateCal.set(Calendar.HOUR_OF_DAY, 23);
            endDateCal.set(Calendar.MINUTE, 59);

            boolean allSuccess = true;
            boolean anyOverBudget = false;
            int count = 0;

            while (!loopCalendar.after(endDateCal)) {
                String dateString = dbDateFormatOnly.format(loopCalendar.getTime());
                int statusCode = dbHelper.addExpense(
                        description, amount, dateString,
                        newStartDate, newEndDate,
                        selectedCategoryId, true, currentUserId, null
                );

                if (statusCode == 0) allSuccess = false;
                if (statusCode == 2) anyOverBudget = true;
                if (!allSuccess) break;
                count++;
                loopCalendar.add(Calendar.MONTH, 1);
            }

            if (!allSuccess) {
                Toast.makeText(this, "Error: Could not save updated expenses", Toast.LENGTH_SHORT).show();
            } else if (anyOverBudget) {
                handleSaveStatus(2, count);
            } else {
                handleSaveStatus(1, count);
            }
        }
        else {
            // Thêm lại 1 cái (chuyển từ Định kỳ -> Thường)
            String dateString = dbDateFormat.format(selectedDateTime.getTime());
            int statusCode = dbHelper.addExpense(
                    description, amount, dateString,
                    null, null,
                    selectedCategoryId, false, currentUserId, null
            );
            handleSaveStatus(statusCode, 1);
        }
    }

    private void handleSaveStatus(int statusCode, int count) {
        switch (statusCode) {
            case 1:
                String msgSuccess = (count == 1) ? "Expense updated!" : "Recurring expenses updated!";
                Toast.makeText(this, msgSuccess, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
                break;
            case 2:
                showOverBudgetDialog();
                setResult(RESULT_OK);
                new Handler(Looper.getMainLooper()).postDelayed(() -> finish(), 3000);
                break;
            default:
                Toast.makeText(this, "Error: Could not update expense", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void showOverBudgetDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Warning: Budget Exceeded");
        builder.setMessage("You have exceeded your budget. The expense has been updated, but check your spending!");
        builder.setIcon(android.R.drawable.ic_dialog_alert);

        final AlertDialog dialog = builder.create();
        dialog.show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        }, 3000);
    }
}