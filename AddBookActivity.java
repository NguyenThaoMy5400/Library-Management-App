package com.example.libraryapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.libraryapp.data.LibraryRepository;
import com.example.libraryapp.model.Book;

public class AddBookActivity extends AppCompatActivity {

    private EditText edtBookId, edtBookTitle, edtBookAuthor, edtBookQuantity;
    private Button btnSaveBook, btnBackHome;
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
        btnSaveBook = findViewById(R.id.btnSaveBook);
        btnBackHome = findViewById(R.id.btnBackHome);

        btnBackHome.setOnClickListener(v -> finish());
        btnSaveBook.setOnClickListener(v -> handleSaveBook());
    }

    private void handleSaveBook() {
        String bookId = edtBookId.getText().toString().trim();
        String bookTitle = edtBookTitle.getText().toString().trim();
        String bookAuthor = edtBookAuthor.getText().toString().trim();
        String quantityStr = edtBookQuantity.getText().toString().trim();

        if (bookId.isEmpty() || bookTitle.isEmpty() || bookAuthor.isEmpty() || quantityStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin sách!", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số lượng phải là số nguyên >= 1!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantity < 1) {
            Toast.makeText(this, "Số lượng phải >= 1!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            repository.addBook(new Book(bookId, bookTitle, bookAuthor, quantity));
            Toast.makeText(this, "Thêm sách thành công!", Toast.LENGTH_SHORT).show();

        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}