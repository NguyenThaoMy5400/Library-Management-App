package com.example.library; // fixing bom

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.library.data.LibraryRepository;
import com.example.library.model.Book;
import com.example.library.service.LibraryException;
import com.example.library.service.LibraryService;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BorrowActivity extends AppCompatActivity {

    private TextView tvBorrowBookInfo;
    private EditText edtBorrowerName, edtDueDate;
    private Button btnConfirmBorrow;
    private String bookId;
    private LibraryRepository repository;
    private LibraryService libraryService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrow);
        repository = new LibraryRepository(this);
        libraryService = new LibraryService(repository);

        // Ánh xạ view
        tvBorrowBookInfo = findViewById(R.id.tvBorrowBookInfo);
        edtBorrowerName = findViewById(R.id.edtBorrowerName);
        edtDueDate = findViewById(R.id.edtDueDate);
        Button btnPickDate = findViewById(R.id.btnPickDate);
        btnConfirmBorrow = findViewById(R.id.btnConfirmBorrow);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        // 1. Chọn sách cần mượn
        setupBookSpinner();

        // 2. Xử lý nút chọn ngày trả dự kiến bằng DatePickerDialog
        btnPickDate.setOnClickListener(v -> showDatePicker());
        edtDueDate.setOnClickListener(v -> showDatePicker());

        // 3. Xử lý sự kiện Mượn sách
        btnConfirmBorrow.setOnClickListener(v -> handleBorrowBook());

        // 4. Xử lý nút Quay lại trang chủ
        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(BorrowActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void setupBookSpinner() {
        Spinner spnBooks = findViewById(R.id.spnBooks);
        List<Book> books = repository.getAllBooks();

        ArrayAdapter<Book> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, books);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnBooks.setAdapter(adapter);

        spnBooks.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view,
                                       int position, long id) {
                bookId = books.get(position).getMaSach();
                updateBookAvailabilityUI();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                bookId = null;
            }
        });

        // Nếu mở từ danh sách ở màn Thêm sách thì chọn sẵn cuốn đó
        String selected = getIntent().getStringExtra("BOOK_ID");
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getMaSach().equalsIgnoreCase(selected)) {
                spnBooks.setSelection(i);
            }
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    // Đã đổi sang định dạng chuẩn yyyy-MM-dd
                    String dateStr = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    edtDueDate.setText(dateStr);
                },
                year, month, day
        );
        // Không cho chọn ngày trong quá khứ
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void handleBorrowBook() {
        String borrower = edtBorrowerName.getText().toString().trim();
        String dueDate = edtDueDate.getText().toString().trim();

        if (borrower.isEmpty() || dueDate.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ tên và ngày trả!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Kiểm tra tồn kho
            boolean isAvailable = libraryService.soKhaDung(bookId) > 0;

            if (!isAvailable) {
                new AlertDialog.Builder(this)
                        .setTitle("Thông báo")
                        .setMessage("Sách này đã hết, không thể mượn!")
                        .setPositiveButton("Đóng", null)
                        .show();
                return;
            }

            libraryService.muonSach(bookId, borrower, dueDate);
            Toast.makeText(this, "Mượn sách thành công!", Toast.LENGTH_SHORT).show();
            edtBorrowerName.setText("");
            edtDueDate.setText("");
            updateBookAvailabilityUI();
        } catch (LibraryException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBookAvailabilityUI() {
        if (bookId == null) {
            btnConfirmBorrow.setEnabled(false);
            return;
        }
        int available = libraryService.soKhaDung(bookId);
        if (available <= 0) {
            tvBorrowBookInfo.setText(getString(R.string.borrow_book_info_format, bookId) + " (Hết sách)");
            btnConfirmBorrow.setEnabled(false);
            btnConfirmBorrow.setAlpha(0.5f);
        } else {
            tvBorrowBookInfo.setText(getString(R.string.borrow_book_info_format, bookId) + " (Còn: " + available + ")");
            btnConfirmBorrow.setEnabled(true);
            btnConfirmBorrow.setAlpha(1.0f);
        }
    }
}