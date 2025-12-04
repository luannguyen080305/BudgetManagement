package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.ProfileAccount;
import com.example.basicandroid.model.User;

public class ProfileStudentActivity extends AppCompatActivity {

    private static final int EDIT_PROFILE_REQUEST = 1;

    private DBHelper dbHelper;
    private TextView tvProfileId, tvUserId, tvFullName, tvGender, tvAge;
    private TextView tvHeaderUsername, tvBreadcrumbUsername;
    private LinearLayout btnCancel, btnEditProfile;
    private TextView tvHelloUser;

    private int currentUserId;
    private String loggedInUsername; // <-- *** LƯU USERNAME RA BIẾN CLASS ***

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DBHelper(this);
        initializeViews();

        // --- LẤY DỮ LIỆU TỪ INTENT ---
        Intent intent = getIntent();
        currentUserId = intent.getIntExtra("userId", -1);
        this.loggedInUsername = intent.getStringExtra("username"); // <-- Lưu vào biến class

        // --- HIỂN THỊ HELLO USER ---
        tvHelloUser = findViewById(R.id.tvHelloUser);
        if (this.loggedInUsername != null && !this.loggedInUsername.isEmpty()) {
            tvHelloUser.setText("Hello, " + this.loggedInUsername);
        }
        // -----------------------------

        if (currentUserId != -1) {
            loadProfileData(currentUserId);
        } else {
            Toast.makeText(this, "User information not found.", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupButtonClickListeners();
    }

    private void initializeViews() {
        // Các view trong card
        tvProfileId = findViewById(R.id.tvProfileId);
        tvUserId = findViewById(R.id.tvUserId);
        tvFullName = findViewById(R.id.tvFullName);
        tvGender = findViewById(R.id.tvGender);
        tvAge = findViewById(R.id.tvAge);

        // Các view ở header và breadcrumb
        tvHeaderUsername = findViewById(R.id.tvHeaderUsername);
        tvBreadcrumbUsername = findViewById(R.id.tvBreadcrumbUsername);

        // Các nút bấm
        btnCancel = findViewById(R.id.btnCancel);
        btnEditProfile = findViewById(R.id.btnEditProfile);
    }

    private void loadProfileData(int userId) {
        ProfileAccount profile = dbHelper.getProfileAccount(userId);
        User user = dbHelper.getUserById(userId); // Lấy thông tin user để có username dự phòng

        // Ưu tiên hiển thị FullName, nếu không có thì dùng username
        String displayName = (user != null) ? user.getUsername() : "User"; // Mặc định
        if (profile != null && profile.getFullName() != null && !profile.getFullName().isEmpty()) {
            displayName = profile.getFullName(); // Nếu có FullName thì dùng nó
        }

        // Cập nhật header và breadcrumb
        tvHeaderUsername.setText("Profile Details: " + displayName);
        tvBreadcrumbUsername.setText(displayName);

        if (profile != null) {
            // Hiển thị thông tin profile chi tiết
            tvProfileId.setText(String.format("#%03d", profile.getProfileId()));
            tvFullName.setText(profile.getFullName());
            tvGender.setText(profile.getGender());
            tvAge.setText(profile.getAge() + " Age"); // "Age" có thể không cần thiết nếu đơn vị rõ ràng
        } else {
            // Nếu chưa có profile, hiển thị thông tin mặc định
            tvFullName.setText("No information yet");
            tvGender.setText("No information yet");
            tvAge.setText("No information yet");
            tvProfileId.setText("N/A");
        }

        // Luôn hiển thị userId
        tvUserId.setText(String.format("#%03d", userId));
    }


    private void setupButtonClickListeners() {
        btnCancel.setOnClickListener(v -> finish());

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileStudentActivity.this, EditProfileActivity.class);
            intent.putExtra("userId", currentUserId);

            // --- *** PHẦN SỬA ĐỔI QUAN TRỌNG *** ---
            // Chuyển tiếp username cho màn hình Edit
            intent.putExtra("username", this.loggedInUsername);
            // ------------------------------------

            startActivityForResult(intent, EDIT_PROFILE_REQUEST);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Logic này đã chính xác
        if (requestCode == EDIT_PROFILE_REQUEST && resultCode == RESULT_OK) {
            Toast.makeText(this, "Profile update sucessfully!", Toast.LENGTH_SHORT).show(); // Thông báo nhỏ
            // Khi quay lại từ màn hình Edit, tải lại dữ liệu để cập nhật thay đổi
            loadProfileData(currentUserId);
        }
    }
}