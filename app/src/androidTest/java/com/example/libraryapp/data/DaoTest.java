package com.example.libraryapp.data;

import static org.junit.Assert.*;

import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.libraryapp.model.Book;
import com.example.libraryapp.model.BorrowRecord;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DaoTest {
    private BookDao bookDao;
    private BorrowRecordDao borrowDao;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        ctx.deleteDatabase(DbHelper.DB_NAME);
        DbHelper h = new DbHelper(ctx);
        bookDao = new BookDao(h);
        borrowDao = new BorrowRecordDao(h);
    }

    @Test
    public void insertBook_thenFind() {
        bookDao.insert(new Book("B01", "Java", "Nam", 3));
        assertEquals("Java", bookDao.findByMa("B01").getTenSach());
    }

    @Test
    public void insertDuplicateMa_fails() {
        bookDao.insert(new Book("B01", "A", "x", 1));
        assertEquals(-1, bookDao.insert(new Book("b01", "B", "y", 1))); // không phân biệt hoa thường
    }

    @Test
    public void search_byTitleKeyword() {
        bookDao.insert(new Book("B01", "Lập trình Java", "Nam", 1));
        bookDao.insert(new Book("B02", "Mạng máy tính", "Lan", 1));
        assertEquals(1, bookDao.search("java").size());
    }

    @Test
    public void borrow_thenActive_thenReturn() {
        bookDao.insert(new Book("B01", "Java", "Nam", 2));
        BorrowRecord r = new BorrowRecord(0, "B01", "An", "2026-12-23", "2026-12-30", null);
        long id = borrowDao.insert(r);
        assertTrue(id > 0);
        assertEquals(1, borrowDao.getActive().size());

        r.setMaPhieu((int) id);
        r.setNgayTra("2026-12-24");
        borrowDao.update(r);
        assertEquals(0, borrowDao.getActive().size());
        assertEquals(1, borrowDao.getAll().size());
    }

    @Test
    public void borrow_unknownBook_fails() {
        long id = borrowDao.insert(new BorrowRecord(0, "XXX", "An", "2026-12-23", "2026-12-30", null));
        assertEquals(-1, id); // vi phạm khóa ngoại
    }
}