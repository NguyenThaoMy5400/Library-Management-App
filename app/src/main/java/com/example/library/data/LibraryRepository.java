package com.example.library.data;

import com.example.library.model.Book;
import com.example.library.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;

public class LibraryRepository {
    private final ArrayList<Book> books = new ArrayList<>();
    private final ArrayList<BorrowRecord> records = new ArrayList<>();
    private int nextBookId = 1, nextRecordId = 1;

    // ================= Book =================

    /** Trả về id mới, hoặc -1 nếu trùng mã sách. */
    public long addBook(Book b) {
        for (Book x : books) {
            if (x.getCode() != null && x.getCode().equalsIgnoreCase(b.getCode())) return -1;
        }
        b.setId(nextBookId++);
        books.add(b);
        return b.getId();
    }

    public List<Book> getAllBooks() { return new ArrayList<>(books); }

    public Book getBookById(int id) {
        for (Book b : books) if (b.getId() == id) return b;
        return null;
    }

    /** Từ khóa rỗng thì trả về toàn bộ danh sách. */
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return getAllBooks();
        List<Book> result = new ArrayList<>();
        String k = keyword.toLowerCase().trim();
        for (Book b : books) {
            if (contains(b.getTitle(), k) || contains(b.getAuthor(), k) || contains(b.getCode(), k)) {
                result.add(b);
            }
        }
        return result;
    }

    private boolean contains(String field, String k) {
        return field != null && field.toLowerCase().contains(k);
    }

    public boolean updateBook(Book b) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == b.getId()) {
                books.set(i, b);
                return true;
            }
        }
        return false; // không tìm thấy id
    }

    /** Trả false nếu không tìm thấy hoặc sách còn phiếu chưa trả. */
    public boolean deleteBook(int id) {
        if (countBorrowing(id) > 0) return false;
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == id) {
                books.remove(i);
                return true;
            }
        }
        return false;
    }

    // ================= BorrowRecord =================

    public long addRecord(BorrowRecord r) {
        r.setId(nextRecordId++);
        records.add(r);
        return r.getId();
    }

    /** Trả false nếu không có phiếu hoặc phiếu đã trả rồi. */
    public boolean markReturned(int recordId, String returnDate) {
        for (BorrowRecord r : records) {
            if (r.getId() == recordId && !r.isReturned()) {
                r.setReturnDate(returnDate);
                return true;
            }
        }
        return false;
    }

    public List<BorrowRecord> getAllRecords() { return new ArrayList<>(records); }

    public List<BorrowRecord> getRecordsByBook(int bookId) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) {
            if (r.getBookId() == bookId) result.add(r);
        }
        return result;
    }

    // ================= Nghiệp vụ truy vấn =================

    /** Số bản của một đầu sách đang được mượn. */
    public int countBorrowing(int bookId) {
        int n = 0;
        for (BorrowRecord r : records) {
            if (r.getBookId() == bookId && !r.isReturned()) n++;
        }
        return n;
    }

    /** Tổng số bản đang được mượn (thống kê). */
    public int countAllBorrowing() {
        int n = 0;
        for (BorrowRecord r : records) if (!r.isReturned()) n++;
        return n;
    }

    /** Số bản còn khả dụng = quantity - số phiếu chưa trả. */
    public int getAvailable(int bookId) {
        Book b = getBookById(bookId);
        return b == null ? 0 : b.getQuantity() - countBorrowing(bookId);
    }

    /** today dạng yyyy-MM-dd. */
    public List<BorrowRecord> getOverdueRecords(String today) {
        List<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records) if (r.isOverdue(today)) result.add(r);
        return result;
    }
}