package com.example.libraryapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.libraryapp.data.LibraryRepository;
import com.example.libraryapp.model.Book;
import com.example.libraryapp.model.BorrowRecord;
import com.example.libraryapp.service.LibraryException;
import com.example.libraryapp.service.LibraryService;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BorrowActivity extends AppCompatActivity {

    private TextView tvBorrowBookInfo;
    private EditText edtBorrowerName, edtDueDate;
    private Button btnPickDate, btnConfirmBorrow, btnBackHome; // <-- Đã thêm btnBackHome
    private ListView lvBorrowHistory;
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
        btnPickDate = findViewById(R.id.btnPickDate);
        btnConfirmBorrow = findViewById(R.id.btnConfirmBorrow);
        btnBackHome = findViewById(R.id.btnBackHome); // <-- Đã thêm ánh xạ
        lvBorrowHistory = findViewById(R.id.lvBorrowHistory);

        // 1. Chọn sách cần mượn
        setupBookSpinner();

        // 2. Xử lý nút chọn ngày trả dự kiến bằng DatePickerDialog
        btnPickDate.setOnClickListener(v -> showDatePicker());
        edtDueDate.setOnClickListener(v -> showDatePicker());

        // 3. Xử lý sự kiện Mượn sách
        btnConfirmBorrow.setOnClickListener(v -> handleBorrowBook());

        // 4. Xử lý nút Quay lại trang chủ
        btnBackHome.setOnClickListener(v -> finish()); // <-- Đã thêm sự kiện

        // 5. Hiển thị lịch sử mượn / trả
        showHistory();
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
            public void onItemSelected(AdapterView<?> parent, android.view.View view,
                                       int position, long id) {
                bookId = books.get(position).getMaSach();
                tvBorrowBookInfo.setText("Mã sách đang chọn: " + bookId);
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
            showHistory(); // cập nhật danh sách ngay
        } catch (LibraryException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Đổ lịch sử vào ListView, bấm vào phiếu chưa trả để trả sách
    private void showHistory() {
        List<BorrowRecord> history = repository.getHistory();
        List<String> lines = new ArrayList<>();
        for (BorrowRecord r : history) {
            Book book = repository.findBook(r.getMaSach());
            String tenSach = book != null ? book.getTenSach() : r.getMaSach();
            String trangThai;
            if (r.isDaTra()) {
                trangThai = "Đã trả " + r.getNgayTra();
            } else if (libraryService.isQuaHan(r)) {
                trangThai = "QUÁ HẠN " + r.getHanTra();
            } else {
                trangThai = "Hạn trả " + r.getHanTra();
            }
            lines.add("#" + r.getMaPhieu() + " - " + tenSach + "\n" + r.getTenDocGia() + " - " + trangThai);
        }
        lvBorrowHistory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lines));
        lvBorrowHistory.setOnItemClickListener((parent, view, position, id) -> {
            BorrowRecord r = history.get(position);
            if (!r.isDaTra()) {
                showReturnConfirmDialog(r.getMaPhieu());
            }
        });
    }

    // Hàm hiển thị AlertDialog xác nhận khi người dùng bấm "Trả sách" trong lịch sử
    private void showReturnConfirmDialog(int maPhieu) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận trả sách")
                .setMessage("Bạn có chắc chắn muốn trả cuốn sách này không?")
                .setPositiveButton("Đồng ý", (dialog, which) -> {
                    try {
                        libraryService.traSach(maPhieu);
                        Toast.makeText(this, "Đã trả sách thành công!", Toast.LENGTH_SHORT).show();
                        showHistory();
                    } catch (LibraryException e) {
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}