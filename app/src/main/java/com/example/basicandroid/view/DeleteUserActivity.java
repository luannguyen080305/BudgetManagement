package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.User;

public class DeleteUserActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvWarningMessage, tvBreadcrumbUserId;
    private LinearLayout btnDeleteUser, btnCancel;
    private int userId;
    private TextView tvHelloUser; // <-- Thêm biến cho TextView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_user);

        dbHelper = new DBHelper(this);

        // Initialize Views
        tvWarningMessage = findViewById(R.id.tvWarningMessage);
        tvBreadcrumbUserId = findViewById(R.id.tvBreadcrumbUserId);
        btnDeleteUser = findViewById(R.id.btnDeleteUser);
        btnCancel = findViewById(R.id.btnCancel);

        // Get user ID from the intent
        userId = getIntent().getIntExtra(UserManagementActivity.USER_ID_EXTRA, -1);

        if (userId != -1) {
            // Load user data to display in the warning
            loadUserData(userId);
        } else {
            // If no user ID is found, show an error and close the activity
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up button listeners
        btnDeleteUser.setOnClickListener(v -> deleteUser());
        btnCancel.setOnClickListener(v -> finish());
        // --- ÁNH XẠ VÀ HIỂN THỊ USERNAME ---
        // (Giả sử R.id.tvHelloUser tồn tại trong R.layout.activity_add_user)
        tvHelloUser = findViewById(R.id.tvHelloUser);

        Intent intent = getIntent();
        String username = intent.getStringExtra("username"); // Nhận username

        // Chỉ set text nếu username tồn tại và không rỗng
        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }
    }

    private void loadUserData(int userId) {
        // We only need the ID for the message, no need to fetch the whole user object
        String formattedUserId = String.format("#%03d", userId);
        tvWarningMessage.setText("Are you sure you want to delete user with ID: " + formattedUserId + "?");
        tvBreadcrumbUserId.setText(formattedUserId);
    }

    private void deleteUser() {
        dbHelper.deleteUser(userId);

        Toast.makeText(this, "User deleted successfully!", Toast.LENGTH_SHORT).show();

        // Notify UserManagementActivity that the user was deleted
        setResult(RESULT_OK);
        finish(); // Close this activity and return to the user list
    }
}
