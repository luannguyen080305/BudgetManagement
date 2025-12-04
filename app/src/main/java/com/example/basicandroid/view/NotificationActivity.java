package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.basicandroid.R;
import com.example.basicandroid.adapter.NotificationAdapter;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Notification;
import com.example.basicandroid.model.User;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class NotificationActivity extends AppCompatActivity {

    // Views
    private RecyclerView notificationRecyclerView;
    private TextView tvHelloUser;
    private LinearLayout btnAdminProfile;
    private TextView btnDashboard;
    private Spinner spinnerBudgetMonth;
    private LinearLayout btnExit;

    // Database & Adapter
    private DBHelper dbHelper;
    private NotificationAdapter adapter;

    // Lists
    private List<Notification> allNotificationsList = new ArrayList<>();
    private List<Notification> filteredNotificationList = new ArrayList<>();
    private List<String> spinnerDataItems = new ArrayList<>();

    // Data
    private int currentUserId = -1; // SỬA: Mặc định -1 để kiểm tra lỗi
    private String currentUsername;

    // --- CÁC BIẾN FORMAT NGÀY THÁNG ---
    private final SimpleDateFormat dbMonthFormat = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
    private final SimpleDateFormat uiMonthFormat = new SimpleDateFormat("MMMM yyyy", Locale.ENGLISH);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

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

        // Kiểm tra an toàn: Nếu không tìm thấy User hợp lệ
        if (currentUserId == -1) {
            Toast.makeText(this, "Error: User not found.", Toast.LENGTH_SHORT).show();
            finish(); // Đóng Activity ngay lập tức
            return;
        }
        // -------------------------------

        initViews();
        setupHeader();
        setupRecyclerView();

        loadAllNotifications();
        setupSpinner();
    }

    private void initViews() {
        notificationRecyclerView = findViewById(R.id.notificationRecyclerView);
        tvHelloUser = findViewById(R.id.tvHelloUser);
        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        btnDashboard = findViewById(R.id.btnDashboard);
        spinnerBudgetMonth = findViewById(R.id.spinnerBudgetMonth);
        btnExit = findViewById(R.id.btnExit);
    }

    private void setupHeader() {
        if (currentUsername == null || currentUsername.isEmpty()) {
            User user = dbHelper.getUserById(currentUserId);
            if (user != null) {
                currentUsername = user.getUsername();
            } else {
                currentUsername = "User";
            }
        }
        tvHelloUser.setText("Hello, " + currentUsername);

        btnDashboard.setOnClickListener(v -> {
            finish();
        });

        btnExit.setOnClickListener(v -> {
            finish();
        });

        // SỬA: Truyền đủ ID khi sang trang Profile
        btnAdminProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            intent.putExtra("userId", currentUserId);
            startActivity(intent);
        });
    }

    private void setupRecyclerView() {
        // Lưu ý: Đảm bảo DBHelper có hàm updateNotificationStatus(notificationId, status)
        adapter = new NotificationAdapter(this, filteredNotificationList, dbHelper);
        notificationRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notificationRecyclerView.setAdapter(adapter);
    }

    private void loadAllNotifications() {
        allNotificationsList.clear();
        // Lấy thông báo CỦA CHÍNH USER ĐANG ĐĂNG NHẬP
        allNotificationsList.addAll(dbHelper.getAllNotifications(currentUserId));
    }

    /**
     * Cài đặt Spinner (Giữ nguyên logic đã sửa sang Tiếng Anh của bạn)
     */
    private void setupSpinner() {
        // 1. Lấy các tháng duy nhất (dạng "2025-11")
        Set<String> uniqueMonths = new HashSet<>();
        for (Notification notif : allNotificationsList) {
            if (notif.getBudgetMonth() != null && !notif.getBudgetMonth().isEmpty()) {
                uniqueMonths.add(notif.getBudgetMonth());
            }
        }

        // 2. Sắp xếp (mới nhất -> cũ nhất)
        List<String> sortedDataMonths = new ArrayList<>(uniqueMonths);
        Collections.sort(sortedDataMonths, Collections.reverseOrder());

        // 3. Xây dựng list
        spinnerDataItems.clear();
        List<String> spinnerDisplayItems = new ArrayList<>();

        spinnerDisplayItems.add("All Months");
        spinnerDataItems.add("All Months"); // Key để lọc

        // 5. Thêm các tháng đã sắp xếp
        for (String dbMonth : sortedDataMonths) {
            try {
                // Chuyển "2025-11" thành "November 2025"
                Date date = dbMonthFormat.parse(dbMonth);
                spinnerDisplayItems.add(uiMonthFormat.format(date));
                spinnerDataItems.add(dbMonth); // Lưu lại "key" gốc để so sánh
            } catch (ParseException e) {
                spinnerDisplayItems.add(dbMonth);
                spinnerDataItems.add(dbMonth);
            }
        }

        // 6. Cài đặt Adapter
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, spinnerDisplayItems);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBudgetMonth.setAdapter(spinnerAdapter);

        // 7. Cài đặt Listener
        spinnerBudgetMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedMonthFilter = spinnerDataItems.get(position);
                filterNotifications(selectedMonthFilter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 8. Lọc lần đầu
        if (!spinnerDataItems.isEmpty()) {
            filterNotifications(spinnerDataItems.get(0));
        }
    }


    /**
     * Lọc danh sách thông báo
     */
    private void filterNotifications(String selectedMonth) {
        filteredNotificationList.clear();

        if (selectedMonth.equals("All Months")) {
            filteredNotificationList.addAll(allNotificationsList);
        } else {
            for (Notification notif : allNotificationsList) {
                if (selectedMonth.equals(notif.getBudgetMonth())) {
                    filteredNotificationList.add(notif);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredNotificationList.isEmpty() && !selectedMonth.equals("All Months")) {
            Toast.makeText(this, "No notifications found for this period.", Toast.LENGTH_SHORT).show();
        } else if (allNotificationsList.isEmpty()) {
            Toast.makeText(this, "You have no notifications.", Toast.LENGTH_SHORT).show();
        }
    }
}