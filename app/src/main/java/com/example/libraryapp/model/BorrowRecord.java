package com.example.libraryapp.model;

import java.io.Serializable;

public class BorrowRecord implements Serializable {
    private int maPhieu;
    private String maSach;
    private String tenDocGia;
    private String ngayMuon; // yyyy-MM-dd
    private String hanTra;   // yyyy-MM-dd
    private String ngayTra;  // null = chưa trả

    public BorrowRecord() {}

    public BorrowRecord(int maPhieu, String maSach, String tenDocGia,
                        String ngayMuon, String hanTra, String ngayTra) {
        this.maPhieu = maPhieu;
        this.maSach = maSach;
        this.tenDocGia = tenDocGia;
        this.ngayMuon = ngayMuon;
        this.hanTra = hanTra;
        this.ngayTra = ngayTra;
    }

    public boolean isDaTra() { return ngayTra != null; }

    public int getMaPhieu() { return maPhieu; }
    public void setMaPhieu(int maPhieu) { this.maPhieu = maPhieu; }
    public String getMaSach() { return maSach; }
    public void setMaSach(String maSach) { this.maSach = maSach; }
    public String getTenDocGia() { return tenDocGia; }
    public void setTenDocGia(String tenDocGia) { this.tenDocGia = tenDocGia; }
    public String getNgayMuon() { return ngayMuon; }
    public void setNgayMuon(String ngayMuon) { this.ngayMuon = ngayMuon; }
    public String getHanTra() { return hanTra; }
    public void setHanTra(String hanTra) { this.hanTra = hanTra; }
    public String getNgayTra() { return ngayTra; }
    public void setNgayTra(String ngayTra) { this.ngayTra = ngayTra; }
}