
package com.example.library;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

import com.example.library.data.LibraryRepository;
import com.example.library.model.Book;
import com.example.library.model.BorrowRecord;

public class BookDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        TextView txtBookTitle = findViewById(R.id.txtBookTitle);
        TextView txtBookAuthor = findViewById(R.id.txtBookAuthor);
        TextView txtTotalCopies = findViewById(R.id.txtTotalCopies);
        TextView txtAvailableCopies = findViewById(R.id.txtAvailableCopies);

        Button btnBorrowBook = findViewById(R.id.btnBorrowBook);

        LibraryRepository repository = new LibraryRepository(this);

        // Nhận thông tin sách từ MainActivity
        Book book = IntentCompat.getSerializableExtra(getIntent(), "book", Book.class);

        if (book == null) {
            Toast.makeText(this, R.string.error_book_not_found,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Hiển thị thông tin
        txtBookTitle.setText(book.getTenSach());
        txtBookAuthor.setText(book.getTacGia());
        txtTotalCopies.setText(getString(R.string.book_copies_format, book.getSoLuong()));

        // Tính số sách đang được mượn
        int dangMuon = 0;

        for (BorrowRecord record : repository.getActiveBorrows()) {
            if (book.getMaSach().equalsIgnoreCase(record.getMaSach())) {
                dangMuon++;
            }
        }

        int khaDung = Math.max(0, book.getSoLuong() - dangMuon);

        txtAvailableCopies.setText(getString(R.string.book_copies_format, khaDung));

        btnBorrowBook.setOnClickListener(v -> {
            Intent intent = new Intent(
                    BookDetailActivity.this,
                    BorrowActivity.class
            );
            intent.putExtra("BOOK_ID", book.getMaSach());
            startActivity(intent);
        });
    }
}
