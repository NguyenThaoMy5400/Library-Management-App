package com.example.libraryapp.service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Bản nháp LibraryService (Thành viên 4).
 *
 * Lưu ý khi tích hợp:
 * - Di chuyển LibraryException.java và LibraryService.java vào:
 *   app/src/main/java/com/example/libraryapp/service/
 * - Khi Thành viên 1 hoàn tất T3 (Book, BorrowRecord, LibraryRepository),
 *   bỏ comment các import và phương thức bên dưới rồi kiểm tra lại tên getter/setter.
 */
// import com.example.libraryapp.data.LibraryRepository;
// import com.example.libraryapp.model.Book;
// import com.example.libraryapp.model.BorrowRecord;

public class LibraryService {

    public static final int MAX_BORROW_DAYS = 14;
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    // private final LibraryRepository repo;
    //
    // public LibraryService(LibraryRepository repo) {
    //     this.repo = repo;
    // }

    /**
     * Tính số lượng sách khả dụng: so_luong - số phiếu chưa trả cùng maSach.
     */
    /*
    public int soKhaDung(String maSach) {
        if (maSach == null || maSach.trim().isEmpty()) {
            throw new LibraryException("Mã sách không hợp lệ");
        }
        Book b = repo.findBook(maSach);
        if (b == null) {
            throw new LibraryException("Không tìm thấy sách với mã: " + maSach);
        }
        int dangMuon = 0;
        for (BorrowRecord r : repo.getActiveBorrows()) {
            if (maSach.equals(r.getMaSach())) {
                dangMuon++;
            }
        }
        return b.getSoLuong() - dangMuon;
    }
    */

    /**
     * Lập phiếu mượn sách mới.
     */
    /*
    public void muonSach(String maSach, String tenDocGia, String hanTra) {
        if (tenDocGia == null || tenDocGia.trim().isEmpty()) {
            throw new LibraryException("Tên độc giả không được để trống");
        }
        if (soKhaDung(maSach) <= 0) {
            throw new LibraryException("Sách đã hết, không thể mượn");
        }

        String homNay = homNayChuoi();
        kiemTraHanTra(hanTra, homNay);

        // Điều chỉnh constructor theo đúng BorrowRecord.java của Thành viên 1
        BorrowRecord record = new BorrowRecord(
                0,
                maSach.trim(),
                tenDocGia.trim(),
                homNay,
                hanTra,
                null
        );
        repo.saveBorrow(record);
    }
    */

    /**
     * Xác nhận trả sách theo mã phiếu.
     */
    /*
    public void traSach(int maPhieu) {
        BorrowRecord target = null;
        for (BorrowRecord r : repo.getHistory()) {
            if (r.getMaPhieu() == maPhieu) {
                target = r;
                break;
            }
        }
        if (target == null) {
            throw new LibraryException("Không tìm thấy phiếu mượn #" + maPhieu);
        }
        if (target.isDaTra()) {
            throw new LibraryException("Phiếu mượn #" + maPhieu + " đã được trả trước đó");
        }
        target.setNgayTra(homNayChuoi());
        repo.updateBorrow(target);
    }
    */

    /**
     * Kiểm tra một phiếu mượn có bị quá hạn hay không.
     */
    /*
    public boolean isQuaHan(BorrowRecord r) {
        return r != null
                && !r.isDaTra()
                && r.getHanTra() != null
                && r.getHanTra().compareTo(homNayChuoi()) < 0;
    }
    */

    /**
     * UC-07: Tổng số sách đang được mượn (số phiếu chưa trả).
     */
    /*
    public int tongSachDangMuon() {
        return repo.getActiveBorrows().size();
    }
    */

    /**
     * UC-07: Số phiếu đang quá hạn.
     */
    /*
    public int soPhieuQuaHan() {
        int count = 0;
        for (BorrowRecord r : repo.getActiveBorrows()) {
            if (isQuaHan(r)) {
                count++;
            }
        }
        return count;
    }
    */

    /**
     * Trả về chuỗi ngày hôm nay theo định dạng yyyy-MM-dd (không dùng java.time).
     */
    public String homNayChuoi() {
        SimpleDateFormat sdf = createDateFormat();
        return sdf.format(new Date());
    }

    /**
     * Kiểm tra hạn trả hợp lệ: đúng định dạng yyyy-MM-dd, >= hôm nay và <= hôm nay + 14 ngày.
     */
    public void kiemTraHanTra(String hanTra, String homNay) {
        if (hanTra == null || hanTra.trim().isEmpty()) {
            throw new LibraryException("Hạn trả không được để trống");
        }

        Date todayDate = parseDateStrict(homNay);
        Date dueDate = parseDateStrict(hanTra);

        if (dueDate.before(todayDate)) {
            throw new LibraryException("Hạn trả không được nhỏ hơn ngày hôm nay");
        }

        Calendar maxCal = Calendar.getInstance();
        maxCal.setTime(todayDate);
        maxCal.add(Calendar.DAY_OF_MONTH, MAX_BORROW_DAYS);
        Date maxDate = maxCal.getTime();

        if (dueDate.after(maxDate)) {
            throw new LibraryException("Hạn trả không được quá " + MAX_BORROW_DAYS + " ngày");
        }
    }

    private Date parseDateStrict(String value) {
        SimpleDateFormat sdf = createDateFormat();
        sdf.setLenient(false);
        try {
            return sdf.parse(value);
        } catch (ParseException e) {
            throw new LibraryException("Ngày không đúng định dạng yyyy-MM-dd: " + value, e);
        }
    }

    private SimpleDateFormat createDateFormat() {
        return new SimpleDateFormat(DATE_PATTERN, Locale.US);
    }
}
