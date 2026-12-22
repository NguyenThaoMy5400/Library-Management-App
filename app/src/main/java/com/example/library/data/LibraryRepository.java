package com.example.libraryapp.data;

import android.content.Context;
import com.example.libraryapp.model.Book;
import com.example.libraryapp.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;

public class LibraryRepository {
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<BorrowRecord> records = new ArrayList<>();
    private int nextMaPhieu = 1;

    public LibraryRepository(Context ctx) {
        reload();
    }

    /** Đọc lại dữ liệu. Bản SQLite: nạp lại 2 list từ DB. Bản ArrayList: chỉ nạp dữ liệu mẫu nếu rỗng. */
    public void reload() {
        if (books.isEmpty()) {
            books.add(new Book("B01", "Lập trình Java cơ bản", "Nguyễn Văn A", 3));
            books.add(new Book("B02", "Cấu trúc dữ liệu và giải thuật", "Trần Thị B", 2));
            books.add(new Book("B03", "Cơ sở dữ liệu", "Lê Văn C", 1));
        }
    }

    // ---- Book ----
    public List<Book> getAllBooks() { return new ArrayList<>(books); }

    public Book findBook(String maSach) {
        if (maSach == null) return null;
        for (Book b : books) {
            if (b.getMaSach().equalsIgnoreCase(maSach.trim())) return b;
        }
        return null;
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllBooks();
        String k = keyword.toLowerCase().trim();
        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            if (contains(b.getTenSach(), k) || contains(b.getTacGia(), k) || contains(b.getMaSach(), k)) {
                result.add(b);
            }
        }
        return result;
    }

    private boolean contains(String field, String k) {
        return field != null && field.toLowerCase().contains(k);
    }

    /** IllegalArgumentException nếu mã/tên trống, số lượng < 0, hoặc trùng mã. */
    public void addBook(Book b) {
        if (b == null || isBlank(b.getMaSach()) || isBlank(b.getTenSach())) {
            throw new IllegalArgumentException("Mã sách và tên sách không được để trống");
        }
        if (b.getSoLuong() < 0) {
            throw new IllegalArgumentException("Số lượng không hợp lệ");
        }
        b.setMaSach(b.getMaSach().trim());
        if (findBook(b.getMaSach()) != null) {
            throw new IllegalArgumentException("Mã sách đã tồn tại: " + b.getMaSach());
        }
        books.add(b);
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    // ---- BorrowRecord ----
    public List<BorrowRecord> getActiveBorrows() {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) if (!r.isDaTra()) result.add(r);
        return result;
    }

    public List<BorrowRecord> getHistory() { return new ArrayList<>(records); }

    /** Gán maPhieu mới rồi lưu. */
    public void saveBorrow(BorrowRecord r) {
        r.setMaPhieu(nextMaPhieu++);
        records.add(r);
    }

    /** Cập nhật phiếu theo maPhieu (dùng khi trả sách). */
    public void updateBorrow(BorrowRecord r) {
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getMaPhieu() == r.getMaPhieu()) {
                records.set(i, r);
                return;
            }
        }
    }
}