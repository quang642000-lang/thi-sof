package com.demo.model;

public class Book {
    private int id;
    private String code;
    private String title;
    private double price;
    private int copies;
    private String category;

    public Book() {
    }

    public Book(int id, String code, String title, double price, int copies, String category) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.price = price;
        this.copies = copies;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getCopies() {
        return copies;
    }

    public void setCopies(int copies) {
        this.copies = copies;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
