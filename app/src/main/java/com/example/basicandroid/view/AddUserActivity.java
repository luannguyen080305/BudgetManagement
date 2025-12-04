package com.example.basicandroid.view;

import android.content.Intent; // <-- Thêm import
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView; // <-- Thêm import
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;

public class AddUserActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Spinner spinnerRole;
    private LinearLayout btnCreateUser, btnCancel;
    private DBHelper dbHelper;
    private TextView tvHelloUser; // <-- Thêm biến cho TextView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_user);

        dbHelper = new DBHelper(this);

        // Initialize views from the layout
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnCreateUser = findViewById(R.id.btnCreateUser); 
        btnCancel = findViewById(R.id.btnCancel);

        // --- ÁNH XẠ VÀ HIỂN THỊ USERNAME ---
        // (Giả sử R.id.tvHelloUser tồn tại trong R.layout.activity_add_user)
        tvHelloUser = findViewById(R.id.tvHelloUser);

        Intent intent = getIntent();
        String username = intent.getStringExtra("username"); // Nhận username

        // Chỉ set text nếu username tồn tại và không rỗng
        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }

        // Populate the Role Spinner
        setupRoleSpinner();

        // --- Set Click Listeners ---

        // Cancel button: Simply finishes the activity and returns
        btnCancel.setOnClickListener(v -> {
            finish();
        });

        // Create User button: Contains all the logic
        btnCreateUser.setOnClickListener(v -> {
            saveUser();
        });
    }

    private void setupRoleSpinner() {
        // Create an adapter from the string array resource
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.user_roles, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
    }

    private void saveUser() {
        // Get text from input fields
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();

        // --- Input Validation ---

        // 1. Check for empty fields
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmPassword)) {
            Toast.makeText(this, "Please enter complete information", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Check for valid email format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email format");
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
            return;
        } else {
            etEmail.setError(null); // Clear error if valid
        }

        // 3. Check password length
        if (password.length() < 8) {
            etPassword.setError("Password must be at least 8 characters");
            Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show();
            return;
        } else {
            etPassword.setError(null); // Clear error if valid
        }

        // 4. Check if passwords match
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        } else {
            etConfirmPassword.setError(null); // Clear error if valid
        }

        // 5. Check if email already exists in the database
        if (dbHelper.checkEmailExists(email)) {
            etEmail.setError("Email already exists");
            Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- All checks passed, add user to DB ---
        long result = dbHelper.addUser(username, email, password, role);

        if (result != -1) {
            // Success case
            Toast.makeText(this, "User added successfully!", Toast.LENGTH_LONG).show();
            setResult(RESULT_OK); // Set result to notify UserManagementActivity to refresh
            finish(); // Close this activity and go back
        } else {
            // Failure case
            Toast.makeText(this, "Adding user failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
