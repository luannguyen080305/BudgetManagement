package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.User;

public class StudentActivity extends AppCompatActivity {

    private TextView tvStudentUsername;
    private LinearLayout btnReport, btnNotification, btnExpense, btnBudget, btnProfile, btnHeaderProfile;
    private DBHelper dbHelper;
    private LinearLayout btnLogout;

    // Giống như AdminActivity, chúng ta lưu thông tin user
    private int loggedInUserId;
    private User loggedInUser;
    // private String loggedInUsername; // Không cần thiết vì đã có loggedInUser

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        dbHelper = new DBHelper(this);

        // --- 1. Lấy thông tin User đã đăng nhập ---
        // Lấy "userId" (đã sửa ở bước trước)
        loggedInUserId = getIntent().getIntExtra("userId", -1);

        // **LƯU Ý:** // LoginActivity CẦN GỬI CẢ "username" giống như khi gửi cho Admin
        // Giả sử LoginActivity đã gửi, chúng ta sẽ lấy nó.
        // Nếu không, loadUserData() sẽ tự lấy từ DB.

        if (loggedInUserId == -1) {
            Toast.makeText(this, "Login error. User ID not found..", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // --- 2. Ánh xạ Views từ XML ---
        tvStudentUsername = findViewById(R.id.tvAdminUsername);
        btnReport = findViewById(R.id.btnReport);
        btnNotification = findViewById(R.id.btnNotification);
        btnExpense = findViewById(R.id.btnExpense);
        btnBudget = findViewById(R.id.btnBudget);
        btnProfile = findViewById(R.id.btnProfile);
        btnHeaderProfile = findViewById(R.id.btnAdminProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // --- 3. Tải dữ liệu User và hiển thị ---
        loadUserData();

        // --- 4. Cài đặt các trình lắng nghe sự kiện click ---
        // Chỉ cài đặt nếu user đã được tải thành công
        if (loggedInUser != null) {
            setupListeners();
        } else {
            Toast.makeText(this, "Failed to load user data. Cannot set listeners.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserData() {
        // Tải toàn bộ thông tin User
        loggedInUser = dbHelper.getUserById(loggedInUserId);

        if (loggedInUser != null) {
            // Cập nhật lời chào
            tvStudentUsername.setText("Hello, " + loggedInUser.getUsername());
        } else {
            Toast.makeText(this, "Unable to load user data.", Toast.LENGTH_SHORT).show();
            tvStudentUsername.setText("Hello, Student"); // Dự phòng
        }
    }

    /**
     * Sửa lại toàn bộ hàm này để "userId" và "username"
     * luôn được truyền đi một cách nhất quán.
     */
    private void setupListeners() {

        // Nút Report
        btnReport.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, HomeActivity.class);
            intent.putExtra("userId", loggedInUserId); // Sửa key "USER_ID" -> "userId"
            intent.putExtra("username", loggedInUser.getUsername()); // Thêm username
            startActivity(intent);
        });

        // Nút Notification
        btnNotification.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, NotificationActivity.class);
            intent.putExtra("userId", loggedInUserId); // Sửa key "USER_ID" -> "userId"
            intent.putExtra("username", loggedInUser.getUsername()); // Thêm username
            startActivity(intent);
        });

        // Nút Expense
        btnExpense.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, CalendarActivity.class);
            intent.putExtra("userId", loggedInUserId); // Key đã đúng
            intent.putExtra("username", loggedInUser.getUsername()); // Thêm username
            startActivity(intent);
        });

        // Nút Budget
        btnBudget.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, BudgetActivity.class);
            intent.putExtra("userId", loggedInUserId); // Key đã đúng
            intent.putExtra("username", loggedInUser.getUsername()); // Thêm username
            startActivity(intent);
        });

        // Tạo một listener chung cho cả 2 nút Profile
        View.OnClickListener profileClickListener = v -> {
            Intent intent = new Intent(StudentActivity.this, ProfileStudentActivity.class);
            intent.putExtra("userId", loggedInUserId); // Key đã đúng
            intent.putExtra("username", loggedInUser.getUsername()); // Thêm username

            // Xóa dòng bị lặp
            // intent.putExtra("userId", loggedInUserId);

            startActivity(intent);
        };


        btnLogout.setOnClickListener(v -> {
            // Hiển thị thông báo
            Toast.makeText(StudentActivity.this, "Logging out...", Toast.LENGTH_SHORT).show();

            // Tạo Intent để quay về LoginActivity
            Intent intent = new Intent(StudentActivity.this, LoginActivity.class);

            // Cài đặt cờ (flags) để xóa tất cả các activity trước đó khỏi stack
            // (Ngăn người dùng nhấn "Back" để quay lại)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            // Bắt đầu LoginActivity
            startActivity(intent);

            // Kết thúc (đóng) StudentActivity
            finish();
        });
        // Gán listener cho cả 2 nút
        btnProfile.setOnClickListener(profileClickListener);
        btnHeaderProfile.setOnClickListener(profileClickListener);
    }
}