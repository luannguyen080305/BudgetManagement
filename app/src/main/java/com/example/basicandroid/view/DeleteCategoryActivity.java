package com.example.basicandroid.view;

import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;

public class DeleteCategoryActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvWarningMessage, tvBreadcrumbCategoryId;
    private LinearLayout btnDeleteCategory, btnCancel;
    private int categoryId;
    private TextView tvHelloUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_category);

        dbHelper = new DBHelper(this);

        // Initialize Views
        tvWarningMessage = findViewById(R.id.tvWarningMessage);
        tvBreadcrumbCategoryId = findViewById(R.id.tvBreadcrumbCategoryId);
        btnDeleteCategory = findViewById(R.id.btnDeleteCategory);
        btnCancel = findViewById(R.id.btnCancel);
        tvHelloUser = findViewById(R.id.tvHelloUser);

        // --- Hiển thị Username ---
        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }

        // --- Lấy Category ID ---
        categoryId = getIntent().getIntExtra(CategoryManagementActivity.CATEGORY_ID_EXTRA, -1);

        if (categoryId != -1) {
            loadCategoryData(categoryId);
        } else {
            Toast.makeText(this, "Category not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // --- Cài đặt Listeners ---
        btnDeleteCategory.setOnClickListener(v -> deleteCategory());
        btnCancel.setOnClickListener(v -> finish()); // Nút Cancel đã hoạt động đúng
    }

    private void loadCategoryData(int categoryId) {
        // (Giả sử bạn có hàm getCategoryById)
        Category category = dbHelper.getCategoryById(categoryId);
        if (category != null) {
            String formattedCategoryId = String.format("#%03d", category.getCategoryId());
            String warningText = "Are you sure you want to delete the category '" + category.getName() + "' (ID: " + formattedCategoryId + ")?";

            tvWarningMessage.setText(warningText);
            tvBreadcrumbCategoryId.setText(formattedCategoryId);
        } else {
            Toast.makeText(this, "Category data could not be loaded.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    /**
     * SỬA LOGIC Ở ĐÂY
     * Hàm này được gọi khi nhấn nút "Delete Category"
     */
    private void deleteCategory() {
        // Gọi hàm DB và *lấy kết quả* trả về (true hoặc false)
        boolean isDeleted = dbHelper.deleteCategory(categoryId);

        if (isDeleted) {
            // Trường hợp thành công
            Toast.makeText(this, "Category deleted successfully!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK); // Báo cho màn hình trước đó (Management) để tải lại
            finish(); // Đóng Activity
        } else {
            // Trường hợp thất bại
            // Lý do phổ biến: Vẫn còn các chi tiêu (Expenses) thuộc về danh mục này.
            Toast.makeText(this, "Delete failed. Check if this category still has expenses.", Toast.LENGTH_LONG).show();
            // Không finish() và không setResult(RESULT_OK)
        }
    }
}