# Bản nháp Báo cáo – Phần Nghiệp vụ & Kiểm thử (Thành viên 4)

## 1. Cơ chế cập nhật số lượng tồn (Số khả dụng)

Trong ứng dụng **Library Management App**, bảng `BOOK` chỉ lưu thuộc tính `so_luong` (tổng số bản của một đầu sách). Ứng dụng **không lưu cứng** cột `so_kha_dung` (hay `tinh_trang`) trong cơ sở dữ liệu.

### Cách tính dẫn xuất
Số sách khả dụng của một đầu sách được tính động trong tầng nghiệp vụ (`LibraryService.soKhaDung(maSach)`) từ bảng `BORROW_RECORD`:

```text
số khả dụng = book.so_luong − số phiếu trong BORROW_RECORD có cùng ma_sach và ngay_tra IS NULL
```

### Lý do thiết kế
- **Tránh lệch dữ liệu**: Nếu lưu cứng số khả dụng, mỗi lần mượn hoặc trả phải cập nhật đồng thời 2 bảng (`BOOK` và `BORROW_RECORD`). Khi ứng dụng bị đóng đột ngột hoặc phát sinh lỗi giữa chừng, dữ liệu ở hai nơi có thể không khớp.
- **Đảm bảo tính nhất quán khi khởi động lại**: Dữ liệu gốc luôn nằm ở các phiếu mượn (`BORROW_RECORD`). Khi tắt và mở lại ứng dụng (TC-08), `LibraryRepository` đọc lại từ SQLite và `LibraryService` tính lại chính xác số khả dụng hiện tại.
- **Đơn giản hóa truy vấn và bảo trì**: Trạng thái sách (còn sách / hết sách) và trạng thái phiếu (đang mượn / quá hạn / đã trả) đều suy ra trực tiếp từ `ngay_tra` và `han_tra`, không phải đồng bộ thêm cờ trạng thái thừa.

---

## 2. Xử lý nghiệp vụ trong `LibraryService`

1. **Mượn sách (`muonSach`)**:
   - Kiểm tra tên độc giả không được rỗng.
   - Kiểm tra đầu sách tồn tại và `soKhaDung(maSach) > 0`; nếu bằng 0 thì ném `LibraryException("Sách đã hết, không thể mượn")`.
   - Kiểm tra `hanTra` đúng định dạng `yyyy-MM-dd`, không nhỏ hơn ngày hôm nay và không quá `hôm nay + 14 ngày`.
   - Tạo `BorrowRecord` mới với `ngayTra = null` và lưu qua `repo.saveBorrow(...)`.
2. **Trả sách (`traSach`)**:
   - Tìm phiếu mượn theo `maPhieu`.
   - Nếu không tồn tại hoặc đã trả (`isDaTra() == true`) thì ném `LibraryException`.
   - Cập nhật `ngayTra = hôm nay` (`yyyy-MM-dd`) và lưu qua `repo.updateBorrow(...)`.
3. **Kiểm tra quá hạn (`isQuaHan`)**:
   - Phiếu bị coi là quá hạn khi chưa trả (`!r.isDaTra()`) và `hanTra.compareTo(hôm nay) < 0`.
4. **Thống kê đơn giản (UC-07)**:
   - `tongSachDangMuon()`: đếm số phiếu trong `repo.getActiveBorrows()`.
   - `soPhieuQuaHan()`: đếm số phiếu trong `repo.getActiveBorrows()` thỏa `isQuaHan(r) == true`.

---

## 3. Ràng buộc nghiệp vụ và nơi thực thi

| Quy tắc nghiệp vụ | Nơi thực thi |
| :--- | :--- |
| Không mượn khi hết sách | `LibraryService.muonSach` (kiểm tra `soKhaDung`) |
| Hạn trả không quá 14 ngày và không ở quá khứ | `LibraryService.kiemTraHanTra` |
| Không cho phép tên độc giả rỗng | `LibraryService.muonSach` |
| Mã sách không trùng | Khóa chính bảng `BOOK`, kiểm tra trong `LibraryRepository.addBook` |
| Chỉ trả mỗi phiếu một lần | `LibraryService.traSach` (kiểm tra `isDaTra()`) |
| Không xóa sách đang có phiếu chưa trả | Khóa ngoại `ON DELETE RESTRICT` trên `BORROW_RECORD` |

---

## 4. Kế hoạch kiểm thử nghiệp vụ

Chi tiết các ca kiểm thử từ `TC-01` đến `TC-13` được lưu trong file `docs/test-cases.md`, bao gồm:
- **TC-01 → TC-08**: Các tình huống bắt buộc theo yêu cầu đề bài (mượn còn sách, hết sách, trả sách, hạn trả > 14 ngày, trả trùng, kiểm tra quá hạn, trùng mã sách, lưu bền vững sau khi tắt/mở app).
- **TC-09 → TC-13**: Các tình huống biên (tên độc giả rỗng, mã sách không tồn tại, hạn trả quá khứ, hạn trả đúng hôm nay, thống kê UC-07).
