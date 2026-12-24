package com.example.library;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.library.data.LibraryRepository;
import com.example.library.model.Book;

public class AddBookActivity extends AppCompatActivity {

    private EditText edtBookId, edtBookTitle, edtBookAuthor, edtBookQuantity;
    private LibraryRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        repository = new LibraryRepository(this);

        edtBookId = findViewById(R.id.edtBookId);
        edtBookTitle = findViewById(R.id.edtBookTitle);
        edtBookAuthor = findViewById(R.id.edtBookAuthor);
        edtBookQuantity = findViewById(R.id.edtBookQuantity);
        Button btnSaveBook = findViewById(R.id.btnSaveBook);

        btnSaveBook.setOnClickListener(v -> handleSaveBook());
    }

    private void handleSaveBook() {
        String maSach = edtBookId.getText().toString().trim();
        String tenSach = edtBookTitle.getText().toString().trim();
        String tacGia = edtBookAuthor.getText().toString().trim();
        String soLuongStr = edtBookQuantity.getText().toString().trim();

        if (maSach.isEmpty() || tenSach.isEmpty() || tacGia.isEmpty() || soLuongStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin sách!", Toast.LENGTH_SHORT).show();
            return;
        }

        int soLuong;
        try {
            soLuong = Integer.parseInt(soLuongStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số lượng phải là số nguyên!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (soLuong < 1) {
            Toast.makeText(this, "Số lượng sách phải >= 1!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            repository.addBook(new Book(maSach, tenSach, tacGia, soLuong));
            Toast.makeText(this, "Thêm sách thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
