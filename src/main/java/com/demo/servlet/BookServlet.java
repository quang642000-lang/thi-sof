package com.demo.servlet;

import com.demo.model.Book;
import com.demo.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class BookServlet extends HttpServlet {
    private final BookService bookService;

    public BookServlet() {
        this(new BookService());
    }

    public BookServlet(BookService bookService) {
        this.bookService = bookService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<Book> books = (keyword == null || keyword.trim().isEmpty())
                ? bookService.findAll()
                : bookService.search(keyword);
        req.setAttribute("books", books);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                bookService.delete(id);
                req.setAttribute("success", "Đã xóa sách thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String title = req.getParameter("title");
                String category = req.getParameter("category");

                double price;
                int copies;
                try {
                    price = Double.parseDouble(req.getParameter("price"));
                    copies = Integer.parseInt(req.getParameter("copies"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Giá mượn và số lượng phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    bookService.create(code, title, price, copies, category);
                    req.setAttribute("success", "Thêm sách mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    bookService.update(id, code, title, price, copies, category);
                    req.setAttribute("success", "Cập nhật sách thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("books", bookService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(req, resp);
    }
}
