package com.example.basicandroid.view;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;
import com.example.basicandroid.adapter.MonthAdapter; // <-- Dùng Adapter tháng bạn đã tạo
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.MonthlyCategoryReport;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ReportActivity extends AppCompatActivity {

    // UI Components Mới
    private ImageView btnPrevYear, btnNextYear;
    private TextView tvCurrentYear;
    private RecyclerView rvMonthPicker;

    // UI Cũ
    private RecyclerView rvTopCategories;
    private TextView tvHeaderGreeting;
    private TextView btnDashboard;
    private LinearLayout btnExit;
    private CardView btnExportPdf;
    private static final int PERMISSION_REQUEST_CODE = 1001;

    private DBHelper dbHelper;
    private ReportAdapter reportAdapter;
    private MonthAdapter monthAdapter; // Adapter cho tháng

    // Dữ liệu
    private List<MonthlyCategoryReport> allReportData;
    private List<MonthlyCategoryReport> filteredReportList;

    // Biến thời gian
    private int displayYear;
    private int displayMonth; // 0 = Jan, 11 = Dec
    private final int MIN_YEAR = 2024; // Tùy chỉnh
    private final int MAX_YEAR = 2030; // 5 năm tới

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        dbHelper = new DBHelper(this);

        initViews();
        setupReportRecyclerView();
        loadAllReportData(); // Tải dữ liệu DB trước

        setupCustomDatePicker(); // <-- Cài đặt bộ chọn Năm/Tháng
        setupListeners();
    }

    private void initViews() {
        // Map view mới
        btnPrevYear = findViewById(R.id.btnPrevYear);
        btnNextYear = findViewById(R.id.btnNextYear);
        tvCurrentYear = findViewById(R.id.tvCurrentYear);
        rvMonthPicker = findViewById(R.id.rvMonthPicker);

        // Map view cũ
        rvTopCategories = findViewById(R.id.rvTopCategories);
        tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);
        btnDashboard = findViewById(R.id.btnDashboard);
        btnExit = findViewById(R.id.btnExit);
        btnExportPdf = findViewById(R.id.btnExportPdf);

        String username = getIntent().getStringExtra("username");
        if (username != null) {
            tvHeaderGreeting.setText("Hello, " + username);
        }
    }

    private void loadAllReportData() {
        allReportData = dbHelper.getTop5StudentCategoriesByMonth();
        if (allReportData == null) {
            allReportData = new ArrayList<>();
        }
    }

    private void setupReportRecyclerView() {
        filteredReportList = new ArrayList<>();
        reportAdapter = new ReportAdapter(this, filteredReportList);
        rvTopCategories.setLayoutManager(new LinearLayoutManager(this));
        rvTopCategories.setAdapter(reportAdapter);
        rvTopCategories.setNestedScrollingEnabled(false);
    }

    // --- LOGIC CHỌN NĂM/THÁNG (GIỐNG BUDGET ACTIVITY) ---
    private void setupCustomDatePicker() {
        // 1. Lấy thời gian hiện tại
        Calendar cal = Calendar.getInstance();
        displayYear = cal.get(Calendar.YEAR);
        displayMonth = cal.get(Calendar.MONTH);

        // 2. Thiết lập Năm
        tvCurrentYear.setText(String.valueOf(displayYear));

        // 3. Thiết lập RecyclerView Tháng
        List<String> monthNames = Arrays.asList(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        );

        monthAdapter = new MonthAdapter(this, monthNames, position -> {
            displayMonth = position; // Cập nhật tháng khi user chọn
            filterDataAndRefresh();  // Lọc lại dữ liệu
        });

        rvMonthPicker.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvMonthPicker.setAdapter(monthAdapter);

        // Chọn tháng hiện tại
        monthAdapter.setSelectedPosition(displayMonth);
        rvMonthPicker.scrollToPosition(displayMonth);

        // 4. Lọc dữ liệu lần đầu
        filterDataAndRefresh();
    }

    private void setupListeners() {
        btnDashboard.setOnClickListener(v -> finish());
        btnExit.setOnClickListener(v -> finish());
        btnExportPdf.setOnClickListener(v -> checkPermissionsAndExport());

        // Xử lý nút Năm
        btnPrevYear.setOnClickListener(v -> {
            if (displayYear > MIN_YEAR) {
                displayYear--;
                tvCurrentYear.setText(String.valueOf(displayYear));
                filterDataAndRefresh();
            } else {
                Toast.makeText(this, "Minimum year is " + MIN_YEAR, Toast.LENGTH_SHORT).show();
            }
        });

        btnNextYear.setOnClickListener(v -> {
            if (displayYear < MAX_YEAR) {
                displayYear++;
                tvCurrentYear.setText(String.valueOf(displayYear));
                filterDataAndRefresh();
            } else {
                Toast.makeText(this, "Maximum year is " + MAX_YEAR, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Hàm lọc dữ liệu dựa trên displayYear và displayMonth
     */
    private void filterDataAndRefresh() {
        filteredReportList.clear();

        // Tạo chuỗi "YYYY-MM" từ biến đã chọn
        // Lưu ý: displayMonth chạy từ 0-11 nên phải +1
        String selectedMonthKey = String.format(Locale.US, "%d-%02d", displayYear, displayMonth + 1);

        // Lọc trong danh sách tổng
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            List<MonthlyCategoryReport> matchingItems = allReportData.stream()
                    .filter(report -> report.getBudgetMonth().equals(selectedMonthKey))
                    .collect(Collectors.toList());
            filteredReportList.addAll(matchingItems);
        } else {
            for (MonthlyCategoryReport report : allReportData) {
                if (report.getBudgetMonth().equals(selectedMonthKey)) {
                    filteredReportList.add(report);
                }
            }
        }

        reportAdapter.notifyDataSetChanged();
    }

    // =====================================================================
    // PDF EXPORT (Cập nhật lấy tên file từ displayYear/displayMonth)
    // =====================================================================

    private void checkPermissionsAndExport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        PERMISSION_REQUEST_CODE);
            } else {
                exportReportToPdf();
            }
        } else {
            exportReportToPdf();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                exportReportToPdf();
            } else {
                Toast.makeText(this, "Permission Denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void exportReportToPdf() {
        if (filteredReportList == null || filteredReportList.isEmpty()) {
            Toast.makeText(this, "No data to export.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo tên hiển thị (VD: November 2025)
        String monthName = "";
        // Lấy tên tháng từ Calendar cho chuẩn
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, displayMonth);
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM", Locale.US);
        monthName = sdf.format(cal.getTime());

        String displayString = monthName + " " + displayYear;
        String fileName = "Report_" + displayString.replace(" ", "_") + ".pdf";

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.BLACK);
        titlePaint.setTextSize(18f);
        titlePaint.setFakeBoldText(true);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.BLACK);
        textPaint.setTextSize(12f);

        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        int y = 40;
        canvas.drawText("Top 5 Spending Report: " + displayString, 20, y, titlePaint);
        y += 40;

        for (int i = 0; i < filteredReportList.size(); i++) {
            MonthlyCategoryReport item = filteredReportList.get(i);
            String rank = (i + 1) + ".";
            String name = item.getCategoryName();
            String amount = currencyFormatter.format(item.getTotalAmount());

            String line = String.format("%s %s - %s", rank, name, amount);
            canvas.drawText(line, 20, y, textPaint);
            y += 20;
        }

        document.finishPage(page);

        // Lưu file (Logic giữ nguyên)
        savePdfToFile(document, fileName);
    }

    private void savePdfToFile(PdfDocument document, String fileName) {
        OutputStream outputStream = null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    outputStream = getContentResolver().openOutputStream(uri);
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists()) downloadsDir.mkdirs();
                File file = new File(downloadsDir, fileName);
                outputStream = new FileOutputStream(file);
            }

            if (outputStream != null) {
                document.writeTo(outputStream);
                Toast.makeText(this, "PDF saved to Downloads", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            document.close();
            try {
                if (outputStream != null) outputStream.close();
            } catch (IOException e) { e.printStackTrace(); }
        }
    }
}