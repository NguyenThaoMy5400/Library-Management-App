package com.example.library;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.library.data.LibraryRepository;
import com.example.library.model.Book;
import com.example.library.model.BorrowRecord;
import com.example.library.service.LibraryException;
import com.example.library.service.LibraryService;

import java.util.ArrayList;
import java.util.List;

public class BorrowListActivity extends AppCompatActivity {

    private static final String[] FILTERS = {
            "Tất cả",
            "Đang mượn",
            "Quá hạn",
            "Đã trả"
    };

    private Spinner spnFilter;
    private TextView tvStats;
    private ListView lvBorrowHistory;
    private LibraryRepository repository;
    private LibraryService libraryService;
    private int currentFilter = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrow_list);

        repository = new LibraryRepository(this);
        libraryService = new LibraryService(repository);

        spnFilter = findViewById(R.id.spnFilter);
        tvStats = findViewById(R.id.tvStats);
        lvBorrowHistory = findViewById(R.id.lvBorrowHistory);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        setupFilterSpinner();

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(BorrowListActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        repository.reload();
        showHistory();
    }

    private void setupFilterSpinner() {
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                FILTERS
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFilter.setAdapter(filterAdapter);

        spnFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFilter = position;
                showHistory();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentFilter = 0;
            }
        });
    }

    private void showHistory() {
        tvStats.setText("Đang mượn: " + libraryService.tongSachDangMuon()
                + " | Quá hạn: " + libraryService.soPhieuQuaHan());
        List<BorrowRecord> allHistory = repository.getHistory();
        List<BorrowRecord> filtered = new ArrayList<>();

        for (BorrowRecord r : allHistory) {
            boolean quaHan = libraryService.isQuaHan(r);
            if (currentFilter == 0) {
                filtered.add(r);
            } else if (currentFilter == 1 && !r.isDaTra()) {
                filtered.add(r);
            } else if (currentFilter == 2 && quaHan) {
                filtered.add(r);
            } else if (currentFilter == 3 && r.isDaTra()) {
                filtered.add(r);
            }
        }

        List<String> lines = new ArrayList<>();
        for (BorrowRecord r : filtered) {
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

        lvBorrowHistory.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                lines
        ));

        lvBorrowHistory.setOnItemClickListener((parent, view, position, id) -> {
            BorrowRecord r = filtered.get(position);
            if (!r.isDaTra()) {
                showReturnConfirmDialog(r.getMaPhieu());
            }
        });
    }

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
