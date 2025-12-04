package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;

public class AdminActivity extends AppCompatActivity implements View.OnClickListener {

    private int userId; // Biến để lưu userId
    private String username; // <-- *** THÊM BIẾN NÀY ĐỂ LƯU USERNAME ***

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Lấy dữ liệu từ Intent
        Intent intent = getIntent();
        this.username = intent.getStringExtra("username"); // <-- Lưu vào biến class
        this.userId = intent.getIntExtra("userId", -1);

        // Hiển thị lời chào
        TextView tvAdminUsername = findViewById(R.id.tvAdminUsername);
        if (username != null && !username.isEmpty()) {
            tvAdminUsername.setText("Hello, " + username);
        }

        // Gán listener cho các nút
        findViewById(R.id.btnNotification).setOnClickListener(this);
        findViewById(R.id.btnCategoryManagement).setOnClickListener(this);
        findViewById(R.id.btnUserManagement).setOnClickListener(this);
        findViewById(R.id.btnSettings).setOnClickListener(this);
        findViewById(R.id.btnAdminProfile).setOnClickListener(this);
        findViewById(R.id.btnLogout).setOnClickListener(this);
    }

//    @Override
//    public void onClick(View v) {
//        Intent intent = null;
//        int id = v.getId();
//
//        if (id == R.id.btnNotification) {
//            intent = new Intent(this, ReportActivity.class);
//        } else if (id == R.id.btnCategoryManagement) {
//            intent = new Intent(this, CategoryManagementActivity.class);
//        } else if (id == R.id.btnUserManagement) {
//            intent = new Intent(this, UserManagementActivity.class);
//        } else if (id == R.id.btnSettings || id == R.id.btnAdminProfile) {
//            intent = new Intent(this, ProfileActivity.class);
//            // ProfileActivity chỉ cần userId là đủ (như logic cũ của bạn)
//            // nhưng truyền cả username cũng không sao.
//        }
//
//
//
//        if (intent != null) {
//            // *** ĐÂY LÀ MẤU CHỐT ***
//            // Luôn truyền thông tin user cho Activity tiếp theo
//            intent.putExtra("username", this.username);
//            intent.putExtra("userId", this.userId);
//
//            startActivity(intent);
//        }
//    }

    @Override
    public void onClick(View v) {
        Intent intent = null;
        int id = v.getId();

        if (id == R.id.btnNotification) {
            intent = new Intent(this, ReportActivity.class);
        } else if (id == R.id.btnCategoryManagement) {
            intent = new Intent(this, CategoryManagementActivity.class);
        } else if (id == R.id.btnUserManagement) {
            intent = new Intent(this, UserManagementActivity.class);
        } else if (id == R.id.btnSettings || id == R.id.btnAdminProfile) {
            intent = new Intent(this, ProfileActivity.class);

            // THÊM KHỐI NÀY:
        } else if (id == R.id.btnLogout) {
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();
            Intent logoutIntent = new Intent(this, LoginActivity.class);
            logoutIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(logoutIntent);
            finish(); // Đóng AdminActivity
            return;  // Rất quan trọng: Thoát khỏi hàm onClick ngay lập tức
        }
        // KẾT THÚC KHỐI THÊM

        if (intent != null) {
            // *** ĐÂY LÀ MẤU CHỐT ***
            // Luôn truyền thông tin user cho Activity tiếp theo
            intent.putExtra("username", this.username);
            intent.putExtra("userId", this.userId);

            startActivity(intent);
        }
    }
}