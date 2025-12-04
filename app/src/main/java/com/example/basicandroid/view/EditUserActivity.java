package com.example.basicandroid.view;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.User;

public class EditUserActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvHeaderUsername, tvBreadcrumbUsername, tvUserIdValue, tvUsernameValue, tvEmailValue, tvRole;
    private LinearLayout roleSelector, btnSaveChanges, btnCancel;
    private int userId;
    private String selectedRole;
    private TextView tvHelloUser; // <-- Thêm biến cho TextView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user);

        dbHelper = new DBHelper(this);

        // Initialize Views based on the original XML with IDs
        tvHeaderUsername = findViewById(R.id.tvHeaderUsername);
        tvBreadcrumbUsername = findViewById(R.id.tvBreadcrumbUsername);
        tvUserIdValue = findViewById(R.id.tvUserIdValue);
        tvUsernameValue = findViewById(R.id.tvUsernameValue);
        tvEmailValue = findViewById(R.id.tvEmailValue);
        tvRole = findViewById(R.id.tvRole);
        roleSelector = findViewById(R.id.roleSelector); // This is the clickable LinearLayout
        btnSaveChanges = findViewById(R.id.btnSaveChanges); // This is a LinearLayout
        btnCancel = findViewById(R.id.btnCancel); // This is a LinearLayout

        // Get user ID from intent
        userId = getIntent().getIntExtra(UserManagementActivity.USER_ID_EXTRA, -1);

        if (userId != -1) {
            loadUserData(userId);
        } else {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set up listeners for the LinearLayouts
        roleSelector.setOnClickListener(v -> showRoleSelectionDialog());
        btnSaveChanges.setOnClickListener(v -> saveChanges());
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
        User user = dbHelper.getUserById(userId);
        if (user != null) {
            tvHeaderUsername.setText("Edit User: " + user.getUsername());
            tvBreadcrumbUsername.setText(user.getUsername());
            tvUserIdValue.setText(String.format("#%03d", user.getUserId()));
            tvUsernameValue.setText(user.getUsername());
            tvEmailValue.setText(user.getEmail());
            
            selectedRole = user.getRole();
            tvRole.setText(selectedRole);
        } else {
            Toast.makeText(this, "Could not load user data.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showRoleSelectionDialog() {
        final String[] roles = {"STUDENT", "ADMIN"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Role");
        builder.setItems(roles, (dialog, which) -> {
            selectedRole = roles[which];
            tvRole.setText(selectedRole);
        });
        builder.show();
    }

    private void saveChanges() {
        dbHelper.updateUser(userId, selectedRole);

        Toast.makeText(this, "Update successful!", Toast.LENGTH_SHORT).show();
        
        // Notify the previous activity that a change was made
        setResult(RESULT_OK);
        finish(); // Go back to UserManagementActivity
    }
}
