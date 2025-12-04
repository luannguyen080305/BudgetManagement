package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;

public class ViewCategoryActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvHeaderCategoryName, tvBreadcrumbCategoryName, tvCategoryIdValue, tvCategoryNameValue;
    private LinearLayout btnExit;
    private TextView btnCategoryManagement;
    private TextView tvHelloUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_category);

        dbHelper = new DBHelper(this);

        // Initialize Views
        tvHeaderCategoryName = findViewById(R.id.tvHeaderCategoryName);
        tvBreadcrumbCategoryName = findViewById(R.id.tvBreadcrumbCategoryName);
        tvCategoryIdValue = findViewById(R.id.tvCategoryIdValue);
        tvCategoryNameValue = findViewById(R.id.tvCategoryNameValue);
        btnExit = findViewById(R.id.btnExit);
        btnCategoryManagement = findViewById(R.id.btnCategoryManagement);
        tvHelloUser = findViewById(R.id.tvHelloUser);

        Intent intent = getIntent();
        String username = intent.getStringExtra("username"); 

        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }

        int categoryId = getIntent().getIntExtra(CategoryManagementActivity.CATEGORY_ID_EXTRA, -1);

        if (categoryId != -1) {
            loadCategoryData(categoryId);
        } else {
            Toast.makeText(this, "Category not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnExit.setOnClickListener(v -> finish());
        btnCategoryManagement.setOnClickListener(v -> finish());
    }

    private void loadCategoryData(int categoryId) {
        Category category = dbHelper.getCategoryById(categoryId);

        if (category != null) {
            tvHeaderCategoryName.setText("Category Details: " + category.getName());
            tvBreadcrumbCategoryName.setText(category.getName());
            tvCategoryIdValue.setText(String.format("#%03d", category.getCategoryId()));
            tvCategoryNameValue.setText(category.getName());
        } else {
            Toast.makeText(this, "Category data could not be loaded", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
