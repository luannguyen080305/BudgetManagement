package com.example.basicandroid.view;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText; // <-- Đã đổi import
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;

public class EditCategoryActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvHeaderCategoryName, tvBreadcrumbCategoryName, tvCategoryIdValue;

    // Khai báo EditText để nhập tên mới
    private EditText etNewCategoryName;

    private LinearLayout btnSaveChanges, btnCancel;
    private int categoryId;
    private TextView tvHelloUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_category);

        dbHelper = new DBHelper(this);

        // --- Ánh xạ các View ---
        tvHeaderCategoryName = findViewById(R.id.tvHeaderCategoryName);
        tvBreadcrumbCategoryName = findViewById(R.id.tvBreadcrumbCategoryName);
        tvCategoryIdValue = findViewById(R.id.tvCategoryIdValue);

        // Ánh xạ EditText mới từ layout
        etNewCategoryName = findViewById(R.id.etNewCategoryName);

        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnCancel = findViewById(R.id.btnCancel);

        // Lấy category ID từ Intent
        categoryId = getIntent().getIntExtra(CategoryManagementActivity.CATEGORY_ID_EXTRA, -1);

        if (categoryId != -1) {
            loadCategoryData(categoryId);
        } else {
            Toast.makeText(this, "Category not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Cài đặt Listener cho các nút
        btnSaveChanges.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> finish());

        // --- Hiển thị Hello User ---
        tvHelloUser = findViewById(R.id.tvHelloUser);
        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }
    }

    private void loadCategoryData(int categoryId) {
        // (Giả sử dbHelper.getCategoryById(categoryId) trả về đầy đủ Category)
        Category category = dbHelper.getCategoryById(categoryId);
        if (category != null) {
            // Điền dữ liệu vào các TextView
            tvHeaderCategoryName.setText("Edit Category: " + category.getName());
            tvBreadcrumbCategoryName.setText(category.getName());
            tvCategoryIdValue.setText(String.format("#%03d", category.getCategoryId()));

            // Hiển thị tên cũ trong EditText để người dùng sửa
            etNewCategoryName.setText(category.getName());

        } else {
            Toast.makeText(this, "Could not load category data.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveChanges() {
        // Lấy tên mới từ EditText
        String newName = etNewCategoryName.getText().toString().trim();

        // --- Kiểm tra đầu vào ---
        if (TextUtils.isEmpty(newName)) {
            Toast.makeText(this, "Category name cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- Gọi hàm updateCategory trong DB (hàm này của bạn đã đúng) ---
        boolean isSuccess = dbHelper.updateCategory(categoryId, newName);

        if (isSuccess) {
            Toast.makeText(this, "Update successful!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK); // Báo cho activity trước (Management) biết để tải lại
            finish(); // Đóng Activity và quay lại
        } else {
            Toast.makeText(this, "Update failed. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}