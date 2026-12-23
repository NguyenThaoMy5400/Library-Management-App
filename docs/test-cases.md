# Bộ Test Case – Library Management App (Thành viên 4)

Bảng kiểm thử nghiệp vụ mượn/trả, tồn kho, quá hạn và thống kê cho `LibraryService` & luồng dữ liệu SQLite.

## 1. Test Case bắt buộc (TC-01 → TC-08)

| Mã TC | Tình huống | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-01 | Mượn khi còn sách | Sách `CNTT-001` (`so_luong = 2`), `tenDocGia = "Nguyen Van A"`, `hanTra = hôm nay + 7 ngày` | 1. Mở app, kiểm tra `soKhaDung("CNTT-001")`<br>2. Gọi `muonSach(...)`<br>3. Kiểm tra lại `soKhaDung("CNTT-001")` | Tạo phiếu mượn mới với `ngay_tra = NULL`; số khả dụng giảm 1 (còn 1) | | Chưa chạy |
| TC-02 | Mượn khi đã hết sách | Sách `CNTT-002` (`so_luong = 1`, đã có 1 phiếu chưa trả) | 1. Gọi `muonSach("CNTT-002", "Tran Thi B", hôm nay + 7 ngày)` | Ném `LibraryException("Sách đã hết, không thể mượn")`; không tạo phiếu mới | | Chưa chạy |
| TC-03 | Trả sách đang mượn | Phiếu đang mượn `maPhieu = 1` của sách `CNTT-002` (`soKhaDung = 0`) | 1. Gọi `traSach(1)`<br>2. Kiểm tra `ngay_tra` của phiếu 1<br>3. Kiểm tra `soKhaDung("CNTT-002")` | `ngay_tra` được cập nhật bằng ngày hôm nay (`yyyy-MM-dd`); số khả dụng tăng 1 (lên 1) | | Chưa chạy |
| TC-04 | Hạn trả quá 14 ngày | Sách còn bản, `hanTra = hôm nay + 15 ngày` | 1. Gọi `muonSach("CNTT-001", "Le Van C", hanTra)` | Ném `LibraryException`; không tạo phiếu mới | | Chưa chạy |
| TC-05 | Trả lại phiếu đã trả | Phiếu `maPhieu = 1` đã có `ngay_tra != NULL` | 1. Gọi `traSach(1)` lần thứ 2 | Ném `LibraryException`; không làm thay đổi `ngay_tra` cũ | | Chưa chạy |
| TC-06 | Phiếu có hạn trước hôm nay và chưa trả | Phiếu có `hanTra = hôm nay - 1 ngày`, `ngay_tra = NULL` | 1. Gọi `isQuaHan(record)` | Trả về `true` | | Chưa chạy |
| TC-07 | Thêm sách trùng mã | Đã tồn tại `CNTT-001`; thêm sách mới có `maSach = "CNTT-001"` | 1. Gọi `repo.addBook(bookTrungMa)` | Ném `IllegalArgumentException`; không ghi đè hoặc tạo bản ghi trùng | | Chưa chạy |
| TC-08 | Tắt và mở lại app sau khi mượn | Sách `CNTT-001` (`so_luong = 2`), vừa mượn 1 bản | 1. Đóng hẳn ứng dụng<br>2. Mở lại ứng dụng<br>3. Kiểm tra `soKhaDung("CNTT-001")` | Dữ liệu còn nguyên trong SQLite; số khả dụng vẫn là 1 | | Chưa chạy |

## 2. Test Case biên (Edge Cases) bổ sung (TC-09 → TC-13)

| Mã TC | Tình huống | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-09 | Mượn sách với tên độc giả rỗng | `tenDocGia = ""` hoặc `"   "` | 1. Gọi `muonSach("CNTT-001", "   ", hôm nay + 7 ngày)` | Ném `LibraryException`; không tạo phiếu | | Chưa chạy |
| TC-10 | Mượn sách với mã sách không tồn tại | `maSach = "KHONG-TON-TAI"` | 1. Gọi `muonSach("KHONG-TON-TAI", "Nguyen Van A", hôm nay + 7 ngày)` | Ném `LibraryException`; không tạo phiếu | | Chưa chạy |
| TC-11 | Hạn trả là ngày trong quá khứ | `hanTra = hôm nay - 1 ngày` | 1. Gọi `muonSach("CNTT-001", "Nguyen Van A", hanTra)` | Ném `LibraryException`; không tạo phiếu | | Chưa chạy |
| TC-12 | Kiểm tra quá hạn khi hạn trả đúng hôm nay | Phiếu có `hanTra = hôm nay`, `ngay_tra = NULL` | 1. Gọi `isQuaHan(record)` | Trả về `false` (chưa quá hạn) | | Chưa chạy |
| TC-13 | Thống kê số sách đang mượn & phiếu quá hạn | Có 2 phiếu chưa trả (1 quá hạn, 1 trong hạn) và 1 phiếu đã trả | 1. Gọi `tongSachDangMuon()`<br>2. Gọi `soPhieuQuaHan()` | `tongSachDangMuon() == 2`, `soPhieuQuaHan() == 1` | | Chưa chạy |
