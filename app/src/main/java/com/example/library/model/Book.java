package com.example.library.model;

import java.io.Serializable;

public class Book implements Serializable {
    private int id;
    private String code;
    private String title;
    private String author;
    private int quantity; // tổng số bản

    public Book() {}

    public Book(int id, String code, String title, String author, int quantity) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.author = author;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}