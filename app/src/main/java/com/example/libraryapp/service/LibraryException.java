package com.example.libraryapp.service;

/**
 * Ngoại lệ nghiệp vụ cho các thao tác mượn/trả sách trong LibraryService.
 */
public class LibraryException extends RuntimeException {

    public LibraryException(String message) {
        super(message);
    }

    public LibraryException(String message, Throwable cause) {
        super(message, cause);
    }
}
