package com.demo.service;

import com.demo.model.Book;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class BookService {
    public static final double MAX_PRICE = 1_000_000.0;
    public static final int MAX_COPIES = 1_000;
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");

    private final DataStore dataStore;

    public BookService() {
        this(DataStore.getInstance());
    }

    public BookService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Book> findAll() {
        return dataStore.findAllBooks();
    }

    public List<Book> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String q = keyword.trim().toLowerCase(Locale.ROOT);
        List<Book> result = new ArrayList<>();
        for (Book book : dataStore.findAllBooks()) {
            if (book.getCode().toLowerCase(Locale.ROOT).contains(q)
                    || book.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || book.getCategory().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(book);
            }
        }
        return result;
    }

    public Book findById(int id) {
        return dataStore.findBookById(id);
    }

    public Book create(String code, String title, double price, int copies, String category) {
        String normalizedCode = validateAndNormalizeCode(code);
        if (dataStore.findBookByCode(normalizedCode) != null) {
            throw new IllegalArgumentException("Mã sách đã tồn tại: " + normalizedCode);
        }
        String trimmedTitle = validateTitle(title);
        validatePrice(price);
        validateCopies(copies);
        String trimmedCategory = validateCategory(category);

        Book book = new Book(0, normalizedCode, trimmedTitle, price, copies, trimmedCategory);
        return dataStore.saveBook(book);
    }

    public Book update(int id, String code, String title, double price, int copies, String category) {
        Book existingById = dataStore.findBookById(id);
        if (existingById == null) {
            throw new IllegalArgumentException("Không tìm thấy sách với ID: " + id);
        }
        String normalizedCode = validateAndNormalizeCode(code);
        Book existingByCode = dataStore.findBookByCode(normalizedCode);
        if (existingByCode != null && existingByCode.getId() != id) {
            throw new IllegalArgumentException("Mã sách đã tồn tại: " + normalizedCode);
        }
        String trimmedTitle = validateTitle(title);
        validatePrice(price);
        validateCopies(copies);
        String trimmedCategory = validateCategory(category);

        Book updated = new Book(id, normalizedCode, trimmedTitle, price, copies, trimmedCategory);
        return dataStore.saveBook(updated);
    }

    public void delete(int id) {
        boolean deleted = dataStore.deleteBook(id);
        if (!deleted) {
            throw new IllegalArgumentException("Không tìm thấy sách với ID: " + id);
        }
    }

    private String validateAndNormalizeCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã sách không được để trống");
        }
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã sách phải từ 3–15 ký tự (chữ cái, số, dấu gạch ngang)");
        }
        return normalized;
    }

    private String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sách không được để trống");
        }
        String trimmed = title.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên sách phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validatePrice(double price) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0 || price > MAX_PRICE) {
            throw new IllegalArgumentException("Giá mượn phải lớn hơn 0 và không vượt quá " + (long) MAX_PRICE);
        }
    }

    private void validateCopies(int copies) {
        if (copies < 0 || copies > MAX_COPIES) {
            throw new IllegalArgumentException("Số bản sao phải từ 0 đến " + MAX_COPIES);
        }
    }

    private String validateCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Thể loại không được để trống");
        }
        String trimmed = category.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            throw new IllegalArgumentException("Thể loại phải từ 2–50 ký tự");
        }
        return trimmed;
    }
}
