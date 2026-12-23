package com.example.libraryapp.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "library.db";
    public static final int DB_VERSION = 1;

    public static final String T_BOOK = "book";
    public static final String T_BORROW = "borrow_record";

    public DbHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true); // bật ràng buộc khóa ngoại
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_BOOK + " (" +
                "ma_sach TEXT PRIMARY KEY COLLATE NOCASE," +
                "ten_sach TEXT NOT NULL," +
                "tac_gia TEXT," +
                "so_luong INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE " + T_BORROW + " (" +
                "ma_phieu INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ma_sach TEXT NOT NULL COLLATE NOCASE," +
                "ten_doc_gia TEXT NOT NULL," +
                "ngay_muon TEXT NOT NULL," +
                "han_tra TEXT NOT NULL," +
                "ngay_tra TEXT," +
                "FOREIGN KEY(ma_sach) REFERENCES " + T_BOOK + "(ma_sach))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + T_BORROW);
        db.execSQL("DROP TABLE IF EXISTS " + T_BOOK);
        onCreate(db);
    }
}