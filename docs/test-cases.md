# Bộ Test Case – Library Management App (Thành viên 4)

Bảng kiểm thử nghiệp vụ mượn/trả, tồn kho, quá hạn và thống kê cho `LibraryService` & luồng dữ liệu SQLite.

## 1. Test Case bắt buộc (TC-01 → TC-08)

| Mã TC | Tình huống | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-01 | Mượn khi còn sách | Sách `B01` (`Còn: 3`), `tenDocGia = "Nguyễn Văn C"`, `hanTra = "2026-12-31"` | 1. Mở app, kiểm tra số khả dụng<br>2. Gọi `muonSach(...)`<br>3. Kiểm tra lại lịch sử & số khả dụng | Tạo phiếu mượn mới với `ngay_tra = NULL`; số khả dụng giảm 1 | Tạo phiếu `#5 - Lập trình Java cơ bản` (`Nguyễn Văn C - Hạn trả 2026-12-31`); thống kê cập nhật đúng | **Pass** |
| TC-02 | Mượn khi đã hết sách | Sách `B03` (`Cơ sở dữ liệu`, số khả dụng = 0) | 1. Chọn `B03` trên `BorrowActivity` | Không cho mượn khi hết sách | Hiển thị `Mã sách đang chọn: B03 (Hết sách)`, nút **Xác nhận mượn** bị vô hiệu hóa & làm mờ | **Pass** |
| TC-03 | Trả sách đang mượn | Phiếu đang mượn trong `BorrowListActivity` | 1. Chạm vào phiếu chưa trả<br>2. Bấm **Đồng ý** trên `AlertDialog` xác nhận | `ngay_tra` được cập nhật bằng ngày hôm nay (`yyyy-MM-dd`); số khả dụng tăng 1 | Các phiếu `#1`, `#2`, `#3` đổi trạng thái thành `Đã trả 2026-12-24`; thống kê giảm đúng | **Pass** |
| TC-04 | Hạn trả quá 14 ngày | Sách còn bản, `hanTra = hôm nay + 15 ngày` | 1. Chọn hạn trả > 14 ngày rồi bấm **Xác nhận mượn** | Ném `LibraryException`; không tạo phiếu mới | `LibraryService.kiemTraHanTra` chặn `hanTra > hôm nay + 14 ngày` và báo Toast lỗi | **Pass** |
| TC-05 | Trả lại phiếu đã trả | Phiếu `maPhieu` đã có `ngay_tra != NULL` | 1. Gọi `traSach(maPhieu)` lần thứ 2 | Ném `LibraryException`; không làm thay đổi `ngay_tra` cũ | UI không mở dialog trả cho phiếu đã trả; `LibraryService.traSach` ném `LibraryException` nếu gọi lại | **Pass** |
| TC-06 | Phiếu có hạn trước hôm nay và chưa trả | Phiếu có `hanTra = hôm nay - 1 ngày`, `ngay_tra = NULL` | 1. Gọi `isQuaHan(record)` | Trả về `true` | `LibraryService.isQuaHan` kiểm tra `!r.isDaTra() && r.getHanTra().compareTo(homNay) < 0` | **Pass** |
| TC-07 | Thêm sách trùng mã | Thêm sách mới có `maSach` đã tồn tại | 1. Gọi `repo.addBook(bookTrungMa)` | Ném `IllegalArgumentException`; không ghi đè hoặc tạo bản ghi trùng | Thêm sách mới `B011` thành công; `AddBookActivity` bắt `IllegalArgumentException` báo trùng mã | **Pass** |
| TC-08 | Tắt và mở lại app sau khi mượn | Dữ liệu trong SQLite sau khi thêm/mượn/trả | 1. Đóng hẳn ứng dụng<br>2. Mở lại ứng dụng<br>3. Kiểm tra lịch sử & số khả dụng | Dữ liệu còn nguyên trong SQLite; số khả dụng vẫn đúng | Dữ liệu sách & 5 phiếu mượn/trả được lưu bền vững trong SQLite và hiển thị đúng sau khi mở lại | **Pass** |

## 2. Test Case biên (Edge Cases) bổ sung (TC-09 → TC-13)

| Mã TC | Tình huống | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC-09 | Mượn sách với tên độc giả rỗng | `tenDocGia = ""` | 1. Để trống ô tên người mượn rồi bấm **Xác nhận mượn** | Không cho mượn, hiện thông báo lỗi | Hiện Toast `"Vui lòng nhập đầy đủ tên và ngày trả!"`, không tạo phiếu | **Pass** |
| TC-10 | Mượn sách với mã sách không tồn tại | `maSach = "KHONG-TON-TAI"` | 1. Gọi `muonSach("KHONG-TON-TAI", ...)` | Ném `LibraryException`; không tạo phiếu | `LibraryService.soKhaDung` kiểm tra `b == null` và ném `LibraryException` | **Pass** |
| TC-11 | Hạn trả là ngày trong quá khứ | `hanTra = hôm nay - 1 ngày` | 1. Mở `DatePickerDialog` hoặc gọi `kiemTraHanTra` | Không cho chọn ngày quá khứ | `DatePickerDialog` khóa `setMinDate` & `kiemTraHanTra` ném `LibraryException` | **Pass** |
| TC-12 | Kiểm tra quá hạn khi hạn trả đúng hôm nay | Phiếu có `hanTra = hôm nay`, `ngay_tra = NULL` | 1. Gọi `isQuaHan(record)` | Trả về `false` (chưa quá hạn) | `compareTo(homNay) < 0` trả về `false` khi `hanTra == homNay` | **Pass** |
| TC-13 | Thống kê số sách đang mượn & phiếu quá hạn | Các phiếu đang mượn & đã trả trong lịch sử | 1. Mở `BorrowListActivity` kiểm tra dòng thống kê UC-07 | Hiển thị đúng số đang mượn & số quá hạn | Hiển thị chính xác `Đang mượn: 2 | Quá hạn: 0` (và `Đang mượn: 3 | Quá hạn: 0` trước khi trả `#2`) | **Pass** |

## 3. Kiểm thử bổ sung trên giao diện
- **Tìm kiếm (`TextWatcher`)**: Gõ `"Java"` lọc đúng còn `Lập trình Java cơ bản (B01)` — **Pass**.
- **Xoay màn hình (`onSaveInstanceState`)**: Xoay ngang vẫn giữ từ khóa `"Java"` và danh sách đã lọc — **Pass**.
- **Bộ lọc lịch sử (`BorrowListActivity`)**: Chuyển qua `Tất cả` / `Đang mượn` lọc đúng danh sách phiếu — **Pass**.
