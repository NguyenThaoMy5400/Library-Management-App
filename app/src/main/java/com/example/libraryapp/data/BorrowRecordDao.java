package com.example.libraryapp.data;

import android.content.ContentValues;
import android.database.Cursor;
import com.example.libraryapp.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDao {
    private static final String COLS =
            "ma_phieu, ma_sach, ten_doc_gia, ngay_muon, han_tra, ngay_tra";
    private final DbHelper helper;

    public BorrowRecordDao(DbHelper helper) { this.helper = helper; }

    /** Trả ma_phieu mới, hoặc -1 nếu lỗi (ví dụ mã sách không tồn tại). */
    public long insert(BorrowRecord r) {
        ContentValues v = new ContentValues();
        v.put("ma_sach", r.getMaSach());
        v.put("ten_doc_gia", r.getTenDocGia());
        v.put("ngay_muon", r.getNgayMuon());
        v.put("han_tra", r.getHanTra());
        if (r.getNgayTra() == null) v.putNull("ngay_tra"); else v.put("ngay_tra", r.getNgayTra());
        return helper.getWritableDatabase().insert(DbHelper.T_BORROW, null, v);
    }

    /** Cập nhật toàn bộ phiếu theo ma_phieu. Trả số dòng bị ảnh hưởng. */
    public int update(BorrowRecord r) {
        ContentValues v = new ContentValues();
        v.put("ten_doc_gia", r.getTenDocGia());
        v.put("ngay_muon", r.getNgayMuon());
        v.put("han_tra", r.getHanTra());
        if (r.getNgayTra() == null) v.putNull("ngay_tra"); else v.put("ngay_tra", r.getNgayTra());
        return helper.getWritableDatabase().update(DbHelper.T_BORROW, v,
                "ma_phieu = ?", new String[]{String.valueOf(r.getMaPhieu())});
    }

    public List<BorrowRecord> getAll() {
        return query("SELECT " + COLS + " FROM " + DbHelper.T_BORROW + " ORDER BY ma_phieu DESC", null);
    }

    public List<BorrowRecord> getActive() {
        return query("SELECT " + COLS + " FROM " + DbHelper.T_BORROW +
                " WHERE ngay_tra IS NULL ORDER BY han_tra", null);
    }

    private List<BorrowRecord> query(String sql, String[] args) {
        List<BorrowRecord> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                list.add(new BorrowRecord(c.getInt(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5))); // ngay_tra null -> null
            }
        }
        return list;
    }
}