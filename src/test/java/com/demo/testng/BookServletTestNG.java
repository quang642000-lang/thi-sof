package com.demo.testng;

import com.demo.model.Book;
import com.demo.model.User;
import com.demo.service.BookService;
import com.demo.servlet.BookServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Listeners(ExtentReportListener.class)
public class BookServletTestNG {

    @Mock
    private BookService bookService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private BookServlet bookServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        bookServlet = new BookServlet(bookService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/books.jsp")).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    private void stubAuthenticatedSession() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser"))
                .thenReturn(new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true));
    }

    @Test(groups = {"smoke"}, description = "TC_NG_08: BookServlet.doGet redirect /login khi chưa đăng nhập và tìm kiếm sách khi đã đăng nhập")
    public void tcNg08_doGetUnauthenticatedRedirectsAndAuthenticatedSearches() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        bookServlet.doGet(req, resp);
        verify(resp).sendRedirect("/login");
        verifyNoInteractions(bookService);

        stubAuthenticatedSession();
        List<Book> matched = List.of(new Book(2, "BK-002", "Effective Java", 18000, 5, "Programming"));
        when(req.getParameter("keyword")).thenReturn("Java");
        when(bookService.search("Java")).thenReturn(matched);

        bookServlet.doGet(req, resp);

        verify(bookService).search("Java");
        verify(req).setAttribute("books", matched);
        verify(req).setAttribute("keyword", "Java");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: BookServlet.doPost khi đã đăng nhập thực hiện tạo, sửa, xóa và bắt lỗi định dạng số")
    public void tcNg09_doPostAuthenticatedCrudAndInvalidNumber() throws Exception {
        stubAuthenticatedSession();
        when(bookService.findAll()).thenReturn(List.of());

        // Create
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("BK-010");
        when(req.getParameter("title")).thenReturn("Test Book");
        when(req.getParameter("price")).thenReturn("20000");
        when(req.getParameter("copies")).thenReturn("3");
        when(req.getParameter("category")).thenReturn("Testing");
        bookServlet.doPost(req, resp);
        verify(bookService).create("BK-010", "Test Book", 20000.0, 3, "Testing");

        // Update
        when(req.getParameter("id")).thenReturn("1");
        bookServlet.doPost(req, resp);
        verify(bookService).update(1, "BK-010", "Test Book", 20000.0, 3, "Testing");

        // Delete
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        bookServlet.doPost(req, resp);
        verify(bookService).delete(1);

        // Invalid number
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("price")).thenReturn("abc");
        bookServlet.doPost(req, resp);
        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher, times(4)).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_10 [Bug BR-BOOK-01]: BookServlet.doPost khi chưa đăng nhập phải redirect /login và không thay đổi dữ liệu")
    public void tcNg10_doPostUnauthenticatedMustRedirectAndNotMutate() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        when(bookService.findAll()).thenReturn(List.of());

        bookServlet.doPost(req, resp);

        verify(resp).sendRedirect("/login");
        verify(bookService, never()).delete(anyInt());
    }
}
