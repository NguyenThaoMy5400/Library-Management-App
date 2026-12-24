
package com.example.libraryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.libraryapp.data.LibraryRepository;
import com.example.libraryapp.model.Book;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText edtSearch;
    private ListView listBooks;

    private LibraryRepository repository;
    private ArrayAdapter<Book> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtSearch = findViewById(R.id.edtSearch);
        listBooks = findViewById(R.id.listBooks);

        // Khởi tạo Repository
        repository = new LibraryRepository(this);

        // Tạo Adapter cho ListView
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                repository.getAllBooks()
        );

        listBooks.setAdapter(adapter);

        // Đăng ký Context Menu
        registerForContextMenu(listBooks);

        // Khôi phục từ khóa tìm kiếm khi xoay màn hình
        if (savedInstanceState != null) {
            String keyword = savedInstanceState.getString(
                    "SEARCH_KEYWORD", ""
            );
            edtSearch.setText(keyword);
        }

        // Nhấn vào sách để xem chi tiết
        listBooks.setOnItemClickListener((parent, view, position, id) -> {
            Book book = adapter.getItem(position);
            if (book != null) {
                openDetail(book);
            }
        });
    }

    // Cập nhật danh sách sách
    private void refreshBookList() {
        List<Book> books = repository.getAllBooks();
        adapter.clear();
        adapter.addAll(books);
        adapter.notifyDataSetChanged();
    }

    // Mở màn hình chi tiết
    private void openDetail(Book book) {
        Intent intent = new Intent(
                MainActivity.this,
                BookDetailActivity.class
        );

        intent.putExtra("book", book);
        startActivity(intent);
    }

    // Hiển thị Context Menu
    @Override
    public void onCreateContextMenu(
            ContextMenu menu,
            View v,
            ContextMenu.ContextMenuInfo menuInfo) {

        super.onCreateContextMenu(menu, v, menuInfo);

        getMenuInflater().inflate(
                R.menu.menu_book_context, menu
        );

        menu.setHeaderTitle("Chọn thao tác");
    }

    // Xử lý khi chọn Context Menu
    @Override
    public boolean onContextItemSelected(MenuItem item) {

        if (!(item.getMenuInfo()
                instanceof AdapterView.AdapterContextMenuInfo)) {
            return super.onContextItemSelected(item);
        }

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();

        Book book = adapter.getItem(info.position);

        if (book == null) {
            return super.onContextItemSelected(item);
        }

        int id = item.getItemId();

        if (id == R.id.ctx_detail) {
            openDetail(book);
            return true;
        }

        if (id == R.id.ctx_borrow) {
            Toast.makeText(
                    this,
                    "Đã chọn mượn sách: " + book.getTenSach()
                            + ". Chờ kết nối màn hình mượn sách.",
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        }

        return super.onContextItemSelected(item);
    }

    // Lưu từ khóa khi xoay màn hình
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(
                "SEARCH_KEYWORD",
                edtSearch.getText().toString()
        );

        super.onSaveInstanceState(outState);
    }

    // Làm mới danh sách khi quay lại màn hình
    @Override
    protected void onResume() {
        super.onResume();

        if (repository != null && adapter != null) {
            repository.reload();
            refreshBookList();
        }
    }
}
