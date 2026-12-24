
package com.example.libraryapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.libraryapp.data.LibraryRepository;
import com.example.libraryapp.model.Book;
import com.example.libraryapp.model.BorrowRecord;

public class BookDetailActivity extends AppCompatActivity {

    private TextView txtBookTitle;
    private TextView txtBookAuthor;
    private TextView txtTotalCopies;
    private TextView txtAvailableCopies;

    private LibraryRepository repository;
    private Book book;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        txtBookTitle = findViewById(R.id.txtBookTitle);
        txtBookAuthor = findViewById(R.id.txtBookAuthor);
        txtTotalCopies = findViewById(R.id.txtTotalCopies);
        txtAvailableCopies = findViewById(R.id.txtAvailableCopies);

        Button btnBorrowBook = findViewById(R.id.btnBorrowBook);

        repository = new LibraryRepository(this);

        // Nhận thông tin sách từ MainActivity
        book = (Book) getIntent().getSerializableExtra("book");

        if (book == null) {
            Toast.makeText(this, "Không tìm thấy thông tin sách",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Hiển thị thông tin
        txtBookTitle.setText(book.getTenSach());
        txtBookAuthor.setText(book.getTacGia());
        txtTotalCopies.setText(book.getSoLuong() + " cuốn");

        // Tính số sách đang được mượn
        int dangMuon = 0;

        for (BorrowRecord record : repository.getActiveBorrows()) {
            if (book.getMaSach().equalsIgnoreCase(record.getMaSach())) {
                dangMuon++;
            }
        }

        int khaDung = Math.max(0, book.getSoLuong() - dangMuon);

        txtAvailableCopies.setText(khaDung + " cuốn");

        btnBorrowBook.setOnClickListener(v -> {
            Toast.makeText(
                    this,
                    "Chức năng mượn sách sẽ được kết nối với Thành viên 3",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}
