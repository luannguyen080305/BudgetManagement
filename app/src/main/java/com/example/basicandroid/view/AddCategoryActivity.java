package com.example.basicandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicandroid.R;
import com.example.basicandroid.database.DBHelper;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText etCategoryName;
    private LinearLayout btnCreateCategory, btnCancel;
    private DBHelper dbHelper;
    private TextView tvHelloUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        dbHelper = new DBHelper(this);

        etCategoryName = findViewById(R.id.etCategoryName);
        btnCreateCategory = findViewById(R.id.btnCreateCategory);
        btnCancel = findViewById(R.id.btnCancel);
        tvHelloUser = findViewById(R.id.tvHelloUser);
        
        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        if (username != null && !username.isEmpty()) {
            tvHelloUser.setText("Hello, " + username);
        }

        TextView btnCategoryManagement = findViewById(R.id.btnCategoryManagement);

        btnCreateCategory.setOnClickListener(v -> createCategory());
        btnCancel.setOnClickListener(v -> finish());
        btnCategoryManagement.setOnClickListener(v -> finish());
    }

    private void createCategory() {
        String name = etCategoryName.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isSuccess = dbHelper.addCategory(name);

        if (isSuccess) {
            Toast.makeText(this, "Category created successfully!", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to create category. A category with this name may already exist.", Toast.LENGTH_LONG).show();
        }
    }
}
