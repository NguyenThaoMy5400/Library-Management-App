# Library Management App 

Ứng dụng Android quản lý đầu sách, mượn – trả sách và theo dõi hạn trả trong thư viện khoa (bài tập lớn môn **Lập trình ứng dụng di động** – Trường Đại học Thăng Long).

---

## 1. Phạm vi & Tính năng chính

Ứng dụng phục vụ một vai trò là **Thủ thư**, lưu trữ dữ liệu cục bộ bằng **SQLite** (kèm `ArrayList` làm bộ nhớ đệm khi chạy):

- **Quản lý danh sách sách (`MainActivity`)**:
  - Hiển thị danh sách đầu sách hiện có.
  - Tìm kiếm sách theo thời gian thực (`TextWatcher`) theo mã, tên sách hoặc tác giả.
  - Giữ nguyên từ khóa và kết quả lọc khi xoay màn hình (`onSaveInstanceState`).
  - Context Menu (giữ lâu vào sách): *Xem chi tiết* / *Mượn sách*.
  - Nút mở nhanh màn **Thêm sách** và màn **Lịch sử mượn / trả**.
- **Thêm sách mới (`AddBookActivity`)**:
  - Nhập mã sách, tên sách, tác giả, tổng số lượng.
  - Kiểm tra dữ liệu rỗng, số lượng là số nguyên `>= 1`, bắt lỗi trùng mã sách (`IllegalArgumentException`).
- **Chi tiết sách (`BookDetailActivity`)**:
  - Hiển thị tên sách, tác giả, tổng số bản và số lượng còn có thể mượn (khả dụng).
  - Nút **Mượn sách** truyền mã sách (`BOOK_ID`) sang màn mượn.
- **Mượn sách (`BorrowActivity`)**:
  - Chọn sách bằng `Spinner`, tự động chọn sẵn nếu mở từ màn danh sách/chi tiết.
  - Nhập tên độc giả và chọn hạn trả bằng `DatePickerDialog` (định dạng `yyyy-MM-dd`, khóa ngày quá khứ, tối đa **14 ngày**).
  - Tự động hiển thị `(Hết sách)` và vô hiệu hóa nút **Xác nhận mượn** khi số khả dụng bằng `0`.
- **Lịch sử mượn / trả & Thống kê (`BorrowListActivity`)**:
  - Hiển thị thống kê đơn giản (UC-07): **Đang mượn | Quá hạn**.
  - Bộ lọc 4 trạng thái: *Tất cả / Đang mượn / Quá hạn / Đã trả*.
  - Chạm vào phiếu chưa trả mở `AlertDialog` xác nhận trả sách.

---

## 2. Cơ chế tính số lượng tồn (Số khả dụng)

Bảng `BOOK` chỉ lưu `so_luong` (tổng số bản), **không lưu cứng** cột số khả dụng. Số khả dụng được tính dẫn xuất trong `LibraryService.soKhaDung(maSach)`:

```text
số khả dụng = book.so_luong − số phiếu trong BORROW_RECORD có cùng ma_sach và ngay_tra IS NULL
```

Thiết kế này giúp tránh lệch dữ liệu khi app đóng đột ngột và đảm bảo số lượng luôn chính xác sau khi tắt/mở lại ứng dụng.

---

## 3. Cấu trúc mã nguồn

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/library/
│   ├── MainActivity.java            # Màn chính, tìm kiếm, context menu
│   ├── BookDetailActivity.java      # Chi tiết sách
│   ├── AddBookActivity.java         # Thêm sách mới
│   ├── BorrowActivity.java          # Mượn sách + DatePickerDialog
│   ├── BorrowListActivity.java      # Lịch sử mượn/trả, lọc, thống kê UC-07
│   ├── model/
│   │   ├── Book.java
│   │   └── BorrowRecord.java
│   ├── data/
│   │   ├── DbHelper.java            # SQLiteOpenHelper (2 bảng BOOK, BORROW_RECORD)
│   │   ├── BookDao.java
│   │   ├── BorrowRecordDao.java
│   │   └── LibraryRepository.java   # Quản lý SQLite + ArrayList cache
│   └── service/
│       ├── LibraryService.java      # Nghiệp vụ tồn kho, mượn/trả, quá hạn, thống kê
│       └── LibraryException.java
└── res/
    ├── layout/                      # XML giao diện cho 5 Activity
    └── menu/menu_book_context.xml   # Context menu trên danh sách sách
docs/
├── bao-cao-tv4.md                   # Giải thích nghiệp vụ tồn kho & ràng buộc
└── test-cases.md                    # Bảng kiểm thử TC-01 → TC-13 (100% Pass)
```

---

## 4. Cách chạy dự án

1. Clone repository:
   ```bash
   git clone https://github.com/NguyenThaoMy5400/Library-Management-App.git
   ```
2. Mở thư mục dự án bằng **Android Studio**.
3. Chờ Gradle Sync hoàn tất.
4. Chọn máy ảo (Emulator) hoặc thiết bị Android thật rồi nhấn **Run**.

---

## 5. Phân công nhóm

| Thành viên | Vai trò chính |
| :--- | :--- |
| Trần Linh Chi | Model (`Book`, `BorrowRecord`), SQLite (`DbHelper`, `DAO`), `LibraryRepository` |
| Lại Thị Minh Châu | UI chính (`MainActivity`, `BookDetailActivity`), Context Menu, giữ trạng thái, Slide thuyết trình  |
| Nguyễn Đặng Thái Anh | Điều hướng Intent, `AddBookActivity`, `BorrowActivity`, `DatePickerDialog`, Tìm kiếm |
| Nguyễn Thị Thảo My | `LibraryService`, `LibraryException`, tách `BorrowListActivity`, Kiểm thử (`TC-01` → `TC-13`), Báo cáo  |

---

## 6. Kết quả kiểm thử

Toàn bộ 13 ca kiểm thử (`TC-01` → `TC-13`) đều đạt trạng thái **Pass**. Chi tiết xem tại [docs/test-cases.md](docs/test-cases.md).
