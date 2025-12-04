package com.example.basicandroid.view;

import android.content.Intent;
// import android.database.Cursor; // Không cần dùng Cursor nữa
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.ProfileAccount; // <-- Thêm import cho model

public class EditProfileActivity extends AppCompatActivity {

    private EditText etFullName, etAge;
    private Spinner spinnerGender;
    private TextView tvHelloUser, tvUserId;
    private LinearLayout btnCancel, btnUpdateProfile;
    private TextView btnProfileManagement, btnView; // Breadcrumbs

    private DBHelper dbHelper;
    private ArrayAdapter<CharSequence> genderAdapter;

    private int targetUserId = -1; // ID của user đang được chỉnh sửa
    private String loggedInUsername; // Tên của user đang đăng nhập

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = new DBHelper(this);

        // --- 1. Lấy dữ liệu từ Intent ---
        Intent intent = getIntent();
        targetUserId = intent.getIntExtra("userId", -1);
        loggedInUsername = intent.getStringExtra("username");

        // --- 2. Ánh xạ Views ---
        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        spinnerGender = findViewById(R.id.spinnerGender);
        tvHelloUser = findViewById(R.id.tvHelloUser);
        tvUserId = findViewById(R.id.tvUserId);
        btnCancel = findViewById(R.id.btnCancel);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnProfileManagement = findViewById(R.id.btnProfileManagement);
        btnView = findViewById(R.id.btnView);

        // --- 3. Hiển thị Hello, username ---
        if (loggedInUsername != null && !loggedInUsername.isEmpty()) {
            tvHelloUser.setText("Hello, " + loggedInUsername);
        }

        // --- 4. Thiết lập Gender Spinner ---
        setupGenderSpinner();

        // --- 5. Kiểm tra targetUserId và Tải dữ liệu ---
        if (targetUserId == -1) {
            Toast.makeText(this, "Error: Invalid User ID.", Toast.LENGTH_LONG).show();
            finish();
            return;
        } else {
            loadProfileData(targetUserId);
        }

        // --- 6. Thiết lập Listeners ---
        btnCancel.setOnClickListener(v -> finish());
        btnUpdateProfile.setOnClickListener(v -> saveProfileChanges());
        btnProfileManagement.setOnClickListener(v -> finish());
        btnView.setOnClickListener(v -> finish());
    }

    /**
     * Thiết lập dữ liệu cho Spinner Gender
     */
    private void setupGenderSpinner() {
        genderAdapter = ArrayAdapter.createFromResource(this,
                R.array.gender_options, android.R.layout.simple_spinner_item);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);
    }

    /**
     * Tải dữ liệu profile hiện có từ DB
     */
    private void loadProfileData(int userId) {
        // Hiển thị User ID (read-only)
        tvUserId.setText(String.valueOf(userId));

        // *** SỬ DỤNG PHƯƠNG THỨC MỚI CỦA BẠN ***
        ProfileAccount profile = dbHelper.getProfileAccount(userId);

        if (profile != null) {
            // Profile đã tồn tại, điền thông tin
            etFullName.setText(profile.getFullName());
            etAge.setText(String.valueOf(profile.getAge()));

            // Đặt lựa chọn cho spinner
            String gender = profile.getGender();
            if (gender != null) {
                int spinnerPosition = genderAdapter.getPosition(gender);
                if (spinnerPosition >= 0) {
                    spinnerGender.setSelection(spinnerPosition);
                }
            }
        }
        // Nếu profile là null (chưa tồn tại), các trường sẽ giữ nguyên giá trị mặc định
        // từ XML, và hàm updateUserProfile sẽ thực hiện INSERT mới.
    }

    /**
     * Xác thực và lưu thay đổi vào DB
     */
    private void saveProfileChanges() {
        // 1. Lấy dữ liệu từ các trường
        String fullName = etFullName.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem().toString();
        String ageStr = etAge.getText().toString().trim();

        // 2. Xác thực (Validation)
        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(ageStr)) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 120) {
                etAge.setError("Please enter a valid age.");
                Toast.makeText(this, "Please enter a valid age.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            etAge.setError("Please enter a valid number for age.");
            Toast.makeText(this, "Please enter a valid number for age.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Gọi phương thức "upsert" của DBHelper
        boolean isSuccess = dbHelper.updateUserProfile(targetUserId, fullName, gender, age);

        // 4. Xử lý kết quả
        if (isSuccess) {
            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            // Gửi kết quả OK về cho Activity trước (ProfileActivity)
            // để nó biết cần phải tải lại (refresh) dữ liệu
            setResult(RESULT_OK);
            finish(); // Quay lại trang trước đó
        } else {
            Toast.makeText(this, "Failed to update profile.", Toast.LENGTH_SHORT).show();
        }
    }
}