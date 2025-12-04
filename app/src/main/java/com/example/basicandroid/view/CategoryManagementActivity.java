package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.Category;
import java.util.List;
import com.example.basicandroid.utils.IconUtils;

public class CategoryManagementActivity extends AppCompatActivity {

    public static final String CATEGORY_ID_EXTRA = "category_id";
    private static final int REQUEST_CODE_MANAGE_CATEGORY = 1;

    private LinearLayout categoryListContainer;
    private DBHelper dbHelper;
    private EditText etSearch;
    private String currentUsername;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_management);

        dbHelper = new DBHelper(this);
        categoryListContainer = findViewById(R.id.categoryListContainer);
        etSearch = findViewById(R.id.etSearch);
        TextView tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);

        Intent intent = getIntent();
        currentUsername = intent.getStringExtra("username");
        currentUserId = intent.getIntExtra("userId", -1);

        if (currentUsername != null && !currentUsername.isEmpty()) {
            tvHeaderGreeting.setText("Hello, " + currentUsername);
        }

        setupClickListeners();
        // Initial display of all categories
        displayCategories(dbHelper.getAllCategories());
        setupSearch();
    }

    private void setupClickListeners() {
        findViewById(R.id.btnAddCategory).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddCategoryActivity.class);
            passUserData(intent);
            startActivityForResult(intent, REQUEST_CODE_MANAGE_CATEGORY);
        });

        findViewById(R.id.btnExit).setOnClickListener(v -> finish());
        findViewById(R.id.btnDashboard).setOnClickListener(v -> {
             Intent intent = new Intent(this, AdminActivity.class);
             intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
             passUserData(intent);
             startActivity(intent);
             finish();
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                // Search or show all categories based on the query
                List<Category> categories = query.isEmpty() ? dbHelper.getAllCategories() : dbHelper.searchCategories(query);
                displayCategories(categories);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    // THAY THẾ HÀM NÀY
    private void displayCategories(List<Category> categoryList) {
        categoryListContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (categoryList.isEmpty()) {
            TextView noResultsView = new TextView(this);
            noResultsView.setText("No categories found.");
            noResultsView.setGravity(android.view.Gravity.CENTER);
            noResultsView.setPadding(16, 32, 16, 32);
            categoryListContainer.addView(noResultsView);
            return;
        }

        for (Category category : categoryList) {
            View categoryCard = inflater.inflate(R.layout.category_card_item, categoryListContainer, false);

            TextView tvCategoryId = categoryCard.findViewById(R.id.tvCategoryId);
            TextView tvCategoryName = categoryCard.findViewById(R.id.tvCategoryName);
            LinearLayout btnView = categoryCard.findViewById(R.id.btnView);
            LinearLayout btnEdit = categoryCard.findViewById(R.id.btnEdit);
            LinearLayout btnDelete = categoryCard.findViewById(R.id.btnDelete);

            // <-- BẮT ĐẦU CẬP NHẬT -->
            ImageView imgCategoryIcon = categoryCard.findViewById(R.id.imgCategoryIcon);
            String categoryName = category.getName();

            // Gọi IconUtils để đặt icon
            imgCategoryIcon.setImageResource(IconUtils.getIconResourceId(categoryName));
            // <-- KẾT THÚC CẬP NHẬT -->

            // Set the correct data from the Category object
            tvCategoryId.setText(String.format("#%03d", category.getCategoryId()));
            tvCategoryName.setText(categoryName); // Dùng lại biến categoryName

            // --- Set up button actions for each category ---
            btnView.setOnClickListener(v -> {
                Intent intent = new Intent(this, ViewCategoryActivity.class);
                intent.putExtra(CATEGORY_ID_EXTRA, category.getCategoryId());
                passUserData(intent);
                startActivity(intent);
            });

            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(this, EditCategoryActivity.class);
                intent.putExtra(CATEGORY_ID_EXTRA, category.getCategoryId());
                passUserData(intent);
                startActivityForResult(intent, REQUEST_CODE_MANAGE_CATEGORY);
            });

            btnDelete.setOnClickListener(v -> {
                Intent intent = new Intent(this, DeleteCategoryActivity.class);
                intent.putExtra(CATEGORY_ID_EXTRA, category.getCategoryId());
                passUserData(intent);
                startActivityForResult(intent, REQUEST_CODE_MANAGE_CATEGORY);
            });

            categoryListContainer.addView(categoryCard);
        }
    }

    private void passUserData(Intent intent) {
        intent.putExtra("userId", currentUserId);
        intent.putExtra("username", currentUsername);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // When returning from Add, Edit, or Delete activity, refresh the list
        if (requestCode == REQUEST_CODE_MANAGE_CATEGORY && resultCode == RESULT_OK) {
            displayCategories(dbHelper.getAllCategories());
        }
    }
}