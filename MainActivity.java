package com.example.libraryapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnOpenAddBook = findViewById(R.id.btnOpenAddBook);
        Button btnOpenBorrow = findViewById(R.id.btnOpenBorrow);

        // 1. Chuyển sang màn Thêm sách
        btnOpenAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddBookActivity.class);
            startActivity(intent);
        });

        // 2. Chuyển sang màn Mượn/Trả (chọn sách ở màn đó)
        btnOpenBorrow.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BorrowActivity.class);
            startActivity(intent);
        });
    }
}