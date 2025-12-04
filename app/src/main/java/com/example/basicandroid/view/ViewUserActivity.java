package com.example.basicandroid.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.User;

public class ViewUserActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvHeaderUsername, tvBreadcrumbUsername, tvUserIdValue, tvUsernameValue, tvEmailValue, tvRoleValue;
    private LinearLayout btnExit; // Correct type
    private TextView btnUserManagement; // Correct type
    private TextView tvHelloUser; // <-- Thêm biến cho TextView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_user);

        dbHelper = new DBHelper(this);

        // Initialize TextViews
        tvHeaderUsername = findViewById(R.id.tvHeaderUsername);
        tvBreadcrumbUsername = findViewById(R.id.tvBreadcrumbUsername);
        tvUserIdValue = findViewById(R.id.tvUserIdValue);
        tvUsernameValue = findViewById(R.id.tvUsernameValue);
        tvEmailValue = findViewById(R.id.tvEmailValue);
        tvRoleValue = findViewById(R.id.tvRoleValue);

        // Initialize Buttons
        btnExit = findViewById(R.id.btnExit);
        btnUserManagement = findViewById(R.id.btnUserManagement);

        // --- ÁNH XẠ VÀ HIỂN THỊ USERNAME ---
        // (Giả sử R.id.tvHelloUser tồn tại trong R.layout.activity_add_user)
        tvHelloUser = findViewById(R.id.tvHelloUser);

        Intent intent = getIntent();
        String username = intent.getStringExtra("username"); // Nhận username

        // Chỉ set text nếu username tồn tại và không rỗng
        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }

        // Get user ID from the intent
        int userId = getIntent().getIntExtra(UserManagementActivity.USER_ID_EXTRA, -1);

        if (userId != -1) {
            // Load user data from the database
            loadUserData(userId);
        } else {
            // Handle the case where no user ID was provided
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish(); // Close the activity if no user is specified
        }

        // Set up button listeners
        btnExit.setOnClickListener(v -> finish());
        btnUserManagement.setOnClickListener(v -> {
            // Navigate back to User Management screen
            Intent intent1 = new Intent(ViewUserActivity.this, UserManagementActivity.class);
            intent1.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clear the activity stack
            startActivity(intent1);
        });
    }

    private void loadUserData(int userId) {
        User user = dbHelper.getUserById(userId);

        if (user != null) {
            // Set the text for all the TextViews
            tvHeaderUsername.setText("User Details: " + user.getUsername());
            tvBreadcrumbUsername.setText(user.getUsername());
            tvUserIdValue.setText(String.format("#%03d", user.getUserId()));
            tvUsernameValue.setText(user.getUsername());
            tvEmailValue.setText(user.getEmail());
            tvRoleValue.setText(user.getRole());

            // Set role text color and background based on the user's design
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                tvRoleValue.setBackground(null); // No background for student role
                tvRoleValue.setTextColor(Color.parseColor("#4CAF50")); // Set green text color
            } else { // For STUDENT
                tvRoleValue.setBackground(null); // No background for student role
                tvRoleValue.setTextColor(Color.parseColor("#4CAF50")); // Set green text color
            }
        } else {
            // Handle the case where the user is not found in the database
            Toast.makeText(this, "User data could not be loaded", Toast.LENGTH_SHORT).show();
            finish(); // Go back if user is not found
        }
    }
}
