package com.demo.repository;

import com.demo.model.Book;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String BOOKS_CSV = "/data/books.csv";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Book> books = new ArrayList<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(0);
    private final AtomicInteger bookIdGenerator = new AtomicInteger(0);

    private DataStore() {
        reset();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public synchronized void reset() {
        users.clear();
        books.clear();
        loadUsers();
        loadBooks();
    }

    private void loadUsers() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(USERS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + USERS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    User user = new User(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            Boolean.parseBoolean(parts[5].trim())
                    );
                    users.add(user);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + USERS_CSV, e);
        }
        userIdGenerator.set(maxId);
    }

    private void loadBooks() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(BOOKS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + BOOKS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    Book book = new Book(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim()),
                            parts[5].trim()
                    );
                    books.add(book);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + BOOKS_CSV, e);
        }
        bookIdGenerator.set(maxId);
    }

    public synchronized List<User> findAllUsers() {
        List<User> copy = new ArrayList<>();
        for (User u : users) {
            copy.add(copyUser(u));
        }
        return copy;
    }

    public synchronized User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return copyUser(u);
            }
        }
        return null;
    }

    public synchronized User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return copyUser(u);
            }
        }
        return null;
    }

    public synchronized User saveUser(User user) {
        if (user.getId() <= 0) {
            User created = new User(
                    userIdGenerator.incrementAndGet(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole(),
                    user.isActive()
            );
            users.add(created);
            return copyUser(created);
        }
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == user.getId()) {
                User updated = copyUser(user);
                users.set(i, updated);
                return copyUser(updated);
            }
        }
        users.add(copyUser(user));
        return copyUser(user);
    }

    public synchronized List<Book> findAllBooks() {
        List<Book> copy = new ArrayList<>();
        for (Book b : books) {
            copy.add(copyBook(b));
        }
        return copy;
    }

    public synchronized Book findBookById(int id) {
        for (Book b : books) {
            if (b.getId() == id) {
                return copyBook(b);
            }
        }
        return null;
    }

    public synchronized Book findBookByCode(String code) {
        if (code == null) {
            return null;
        }
        for (Book b : books) {
            if (b.getCode().equalsIgnoreCase(code.trim())) {
                return copyBook(b);
            }
        }
        return null;
    }

    public synchronized Book saveBook(Book book) {
        if (book.getId() <= 0) {
            Book created = new Book(
                    bookIdGenerator.incrementAndGet(),
                    book.getCode(),
                    book.getTitle(),
                    book.getPrice(),
                    book.getCopies(),
                    book.getCategory()
            );
            books.add(created);
            return copyBook(created);
        }
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == book.getId()) {
                Book updated = copyBook(book);
                books.set(i, updated);
                return copyBook(updated);
            }
        }
        return null;
    }

    public synchronized boolean deleteBook(int id) {
        return books.removeIf(b -> b.getId() == id);
    }

    private User copyUser(User u) {
        return new User(u.getId(), u.getUsername(), u.getEmail(), u.getPassword(), u.getRole(), u.isActive());
    }

    private Book copyBook(Book b) {
        return new Book(b.getId(), b.getCode(), b.getTitle(), b.getPrice(), b.getCopies(), b.getCategory());
    }
}
