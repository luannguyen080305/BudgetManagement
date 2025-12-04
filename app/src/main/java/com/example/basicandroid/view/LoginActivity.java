package com.example.basicandroid.view;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;
import com.example.basicandroid.model.User;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin, btnGoogleLogin;
    TextView tvSignUpLink;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);

        // Find views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        tvSignUpLink = findViewById(R.id.tvSignUpLink);

        // Setup password toggle
        setupPasswordToggle(etPassword);

        // Login button click
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            User user = dbHelper.login(email, password);

            if (user != null) {
                Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();

                // Navigate based on role
                if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                    Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                    intent.putExtra("userId", user.getUserId());
                    intent.putExtra("username", user.getUsername());
                    startActivity(intent);
                } else if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                    Intent intent = new Intent(LoginActivity.this, StudentActivity.class);
                    intent.putExtra("userId", user.getUserId());
                    intent.putExtra("username", user.getUsername());
                    startActivity(intent);
                }
                finish(); // Close the login screen
            } else {
                Toast.makeText(LoginActivity.this, "Incorrect email or password", Toast.LENGTH_SHORT).show();
            }
        });

        // Sign Up click
        tvSignUpLink.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        // Google Login click
        btnGoogleLogin.setOnClickListener(v -> {
            Toast.makeText(this, "Google Login not implemented yet", Toast.LENGTH_SHORT).show();
        });
    }

    // Function to show/hide password
    private void setupPasswordToggle(EditText editText) {
        // Set initial drawableEnd
        editText.setCompoundDrawablesWithIntrinsicBounds(null, null, getResources().getDrawable(R.drawable.ic_password), null);
        // Ensure padding is appropriate so the icon is not obscured
        editText.setPadding(
                editText.getPaddingStart(), // Left padding
                editText.getPaddingTop(),   // Top padding
                40,                         // Right padding (adjust to fit marginEnd 12dp + icon size)
                editText.getPaddingBottom() // Bottom padding
        );
        editText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_END = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                Drawable drawableEnd = editText.getCompoundDrawables()[DRAWABLE_END];
                if (drawableEnd != null) {
                    // Check if touch is on drawableEnd
                    if (event.getRawX() >= (editText.getRight() - drawableEnd.getBounds().width() - editText.getPaddingEnd())) {
                        // Toggle password visibility
                        if ((editText.getInputType() & InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) {
                            // Hide password
                            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        } else {
                            // Show password
                            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        }
                        // Reset drawable after changing inputType
                        editText.setCompoundDrawablesWithIntrinsicBounds(null, null, getResources().getDrawable(R.drawable.ic_password), null);
                        // Move cursor to end
                        editText.setSelection(editText.getText().length());
                        return true;
                    }
                }
            }
            return false;
        });
    }
}
