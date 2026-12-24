package com.example.libraryapp.data;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.libraryapp.model.Book;
import java.util.ArrayList;
import java.util.List;

public class BookDao {
    private static final String COLS = "ma_sach, ten_sach, tac_gia, so_luong";
    private final DbHelper helper;

    public BookDao(DbHelper helper) { this.helper = helper; }

    /** Trả -1 nếu lỗi (ví dụ trùng mã). */
    public long insert(Book b) {
        return helper.getWritableDatabase().insert(DbHelper.T_BOOK, null, toValues(b));
    }

    public List<Book> getAll() {
        return query("SELECT " + COLS + " FROM " + DbHelper.T_BOOK + " ORDER BY ten_sach", null);
    }

    public Book findByMa(String maSach) {
        List<Book> l = query("SELECT " + COLS + " FROM " + DbHelper.T_BOOK + " WHERE ma_sach = ?",
                new String[]{maSach});
        return l.isEmpty() ? null : l.get(0);
    }

    public List<Book> search(String keyword) {
        String like = "%" + keyword.trim() + "%";
        return query("SELECT " + COLS + " FROM " + DbHelper.T_BOOK +
                " WHERE ten_sach LIKE ? OR tac_gia LIKE ? OR ma_sach LIKE ? ORDER BY ten_sach",
                new String[]{like, like, like});
    }

    /** Trả số dòng bị ảnh hưởng. */
    public int update(Book b) {
        ContentValues v = toValues(b);
        v.remove("ma_sach");
        return helper.getWritableDatabase().update(DbHelper.T_BOOK, v,
                "ma_sach = ?", new String[]{b.getMaSach()});
    }

    public int delete(String maSach) {
        return helper.getWritableDatabase().delete(DbHelper.T_BOOK,
                "ma_sach = ?", new String[]{maSach});
    }

    public int count() {
        try (Cursor c = helper.getReadableDatabase()
                .rawQuery("SELECT COUNT(*) FROM " + DbHelper.T_BOOK, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private ContentValues toValues(Book b) {
        ContentValues v = new ContentValues();
        v.put("ma_sach", b.getMaSach());
        v.put("ten_sach", b.getTenSach());
        v.put("tac_gia", b.getTacGia());
        v.put("so_luong", b.getSoLuong());
        return v;
    }

    private List<Book> query(String sql, String[] args) {
        List<Book> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(new Book(c.getString(0), c.getString(1), c.getString(2), c.getInt(3)));
            }
        }
        return list;
    }
}
