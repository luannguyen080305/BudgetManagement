package com.example.basicandroid;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Chuyển thẳng sang LoginActivity
        Intent intent = new Intent(MainActivity.this, com.example.basicandroid.view.LoginActivity.class);
        startActivity(intent);
        finish(); // kết thúc MainActivity để back không quay lại
    }
}
