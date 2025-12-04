package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.User;

import java.util.List;

public class UserManagementActivity extends AppCompatActivity {

    private static final int ADD_USER_REQUEST = 1;
    private static final int EDIT_USER_REQUEST = 2;
    private static final int DELETE_USER_REQUEST = 3;
    public static final String USER_ID_EXTRA = "user_id";

    private LinearLayout userListContainer;
    private DBHelper dbHelper;
    private EditText etSearch;

    private String currentUsername;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        dbHelper = new DBHelper(this);
        userListContainer = findViewById(R.id.userListContainer);
        etSearch = findViewById(R.id.etSearch);
        TextView tvHeaderGreeting = findViewById(R.id.tvHeaderGreeting);

        // Lấy thông tin user từ Intent
        Intent intent = getIntent();
        currentUsername = intent.getStringExtra("username");
        currentUserId = intent.getIntExtra("userId", -1);

        // Cập nhật lời chào
        if (currentUsername != null && !currentUsername.isEmpty()) {
            tvHeaderGreeting.setText("Hello, " + currentUsername);
        }

        setupViews();
        displayUsers(dbHelper.getAllUsers());
        setupSearch();
    }

    private void setupViews() {
        findViewById(R.id.btnDashboard).setOnClickListener(v -> navigateToAdmin());
        findViewById(R.id.btnExit).setOnClickListener(v -> navigateToAdmin());
        findViewById(R.id.btnAddUser).setOnClickListener(v -> {
            Intent intent = new Intent(UserManagementActivity.this, AddUserActivity.class);
            passUserData(intent);
            startActivityForResult(intent, ADD_USER_REQUEST);
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    displayUsers(dbHelper.getAllUsers());
                } else {
                    displayUsers(dbHelper.searchUsersByUsername(query));
                }
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void navigateToAdmin() {
        Intent intent = new Intent(UserManagementActivity.this, AdminActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        passUserData(intent);
        startActivity(intent);
        finish();
    }

    private void displayUsers(List<User> userList) {
        userListContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (userList.isEmpty()) {
            TextView noResultsView = new TextView(this);
            noResultsView.setText("No users found.");
            noResultsView.setGravity(android.view.Gravity.CENTER);
            noResultsView.setPadding(16, 32, 16, 32);
            userListContainer.addView(noResultsView);
            return;
        }

        for (User user : userList) {
            View userCard = inflater.inflate(R.layout.user_card_item, userListContainer, false);

            TextView tvUserId = userCard.findViewById(R.id.tvUserId);
            TextView tvUsername = userCard.findViewById(R.id.tvUsername);
            TextView tvEmail = userCard.findViewById(R.id.tvEmail);
            TextView tvRole = userCard.findViewById(R.id.tvRole);

            tvUserId.setText(String.format("#%03d", user.getUserId()));
            tvUsername.setText(user.getUsername());
            tvEmail.setText(user.getEmail());
            tvRole.setText(user.getRole());

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                tvRole.setBackgroundResource(R.drawable.role_admin_bg);
            } else {
                tvRole.setBackgroundResource(R.drawable.role_student_bg);
            }

            LinearLayout btnView = userCard.findViewById(R.id.btnView);
            LinearLayout btnEdit = userCard.findViewById(R.id.btnEdit);
            LinearLayout btnDelete = userCard.findViewById(R.id.btnDelete);

            btnView.setOnClickListener(v -> {
                Intent intent = new Intent(UserManagementActivity.this, ViewUserActivity.class);
                intent.putExtra(USER_ID_EXTRA, user.getUserId());
                passUserData(intent);
                startActivity(intent);
            });

            btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(UserManagementActivity.this, EditUserActivity.class);
                intent.putExtra(USER_ID_EXTRA, user.getUserId());
                passUserData(intent);
                startActivityForResult(intent, EDIT_USER_REQUEST);
            });

            btnDelete.setOnClickListener(v -> {
                Intent intent = new Intent(UserManagementActivity.this, DeleteUserActivity.class);
                intent.putExtra(USER_ID_EXTRA, user.getUserId());
                passUserData(intent);
                startActivityForResult(intent, DELETE_USER_REQUEST);
            });

            userListContainer.addView(userCard);
        }
    }

    private void passUserData(Intent intent) {
        intent.putExtra("userId", currentUserId);
        intent.putExtra("username", currentUsername);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == ADD_USER_REQUEST || requestCode == EDIT_USER_REQUEST || requestCode == DELETE_USER_REQUEST) {
                displayUsers(dbHelper.getAllUsers());
            }
        }
    }
}
