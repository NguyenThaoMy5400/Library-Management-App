package com.example.libraryapp.data;

import android.content.Context;
import com.example.libraryapp.model.Book;
import com.example.libraryapp.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;

public class LibraryRepository {
    private final BookDao bookDao;
    private final BorrowRecordDao borrowDao;

    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<BorrowRecord> records = new ArrayList<>();

    public LibraryRepository(Context ctx) {
        DbHelper helper = new DbHelper(ctx.getApplicationContext());
        bookDao = new BookDao(helper);
        borrowDao = new BorrowRecordDao(helper);
        seedIfEmpty();
        reload();
    }

    /** Đọc lại toàn bộ dữ liệu từ SQLite vào 2 list. */
    public void reload() {
        books.clear();
        books.addAll(bookDao.getAll());
        records.clear();
        records.addAll(borrowDao.getAll());
    }

    // ================= Book =================
    public List<Book> getAllBooks() { return new ArrayList<>(books); }

    public Book findBook(String maSach) {
        if (isBlank(maSach)) return null;
        return bookDao.findByMa(maSach.trim());
    }

    public List<Book> searchBooks(String keyword) {
        if (isBlank(keyword)) return getAllBooks();
        return bookDao.search(keyword);
    }

    /** IllegalArgumentException nếu trống, số lượng < 0 hoặc trùng mã. */
    public void addBook(Book b) {
        if (b == null || isBlank(b.getMaSach()) || isBlank(b.getTenSach())) {
            throw new IllegalArgumentException("Mã sách và tên sách không được để trống");
        }
        if (b.getSoLuong() < 0) {
            throw new IllegalArgumentException("Số lượng không hợp lệ");
        }
        b.setMaSach(b.getMaSach().trim());
        b.setTenSach(b.getTenSach().trim());
        if (bookDao.insert(b) == -1) {
            throw new IllegalArgumentException("Mã sách đã tồn tại: " + b.getMaSach());
        }
        books.clear();
        books.addAll(bookDao.getAll());
    }

    // --- Bổ sung cho context menu (báo nhóm trước khi dùng) ---
    public boolean updateBook(Book b) {
        if (b == null || isBlank(b.getTenSach()) || b.getSoLuong() < 0) return false;
        boolean ok = bookDao.update(b) > 0;
        if (ok) { books.clear(); books.addAll(bookDao.getAll()); }
        return ok;
    }

    /** false nếu không có sách hoặc sách còn phiếu chưa trả. */
    public boolean deleteBook(String maSach) {
        if (isBlank(maSach)) return false;
        for (BorrowRecord r : borrowDao.getActive()) {
            if (r.getMaSach().equalsIgnoreCase(maSach.trim())) return false;
        }
        boolean ok = bookDao.delete(maSach.trim()) > 0;
        if (ok) { books.clear(); books.addAll(bookDao.getAll()); }
        return ok;
    }

    // ================= BorrowRecord =================
    public List<BorrowRecord> getActiveBorrows() { return borrowDao.getActive(); }

    public List<BorrowRecord> getHistory() { return new ArrayList<>(records); }

    /** Lưu phiếu mới, gán maPhieu do SQLite sinh ra. */
    public void saveBorrow(BorrowRecord r) {
        long id = borrowDao.insert(r);
        if (id == -1) {
            throw new IllegalArgumentException("Không lưu được phiếu mượn (mã sách không tồn tại?)");
        }
        r.setMaPhieu((int) id);
        records.add(0, r);
    }

    /** Cập nhật phiếu theo maPhieu (dùng khi trả sách). */
    public void updateBorrow(BorrowRecord r) {
        if (borrowDao.update(r) == 0) return;
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).getMaPhieu() == r.getMaPhieu()) {
                records.set(i, r);
                return;
            }
        }
    }

    // ================= Helper =================
    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private void seedIfEmpty() {
        if (bookDao.count() > 0) return;
        bookDao.insert(new Book("B01", "Lập trình Java cơ bản", "Nguyễn Văn A", 3));
        bookDao.insert(new Book("B02", "Cấu trúc dữ liệu và giải thuật", "Trần Thị B", 2));
        bookDao.insert(new Book("B03", "Cơ sở dữ liệu", "Lê Văn C", 1));
        bookDao.insert(new Book("B04", "Lập trình Android", "Phạm Văn D", 4));
        bookDao.insert(new Book("B05", "Mạng máy tính", "Hoàng Thị E", 2));
    }
}