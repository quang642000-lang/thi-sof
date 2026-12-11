package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@Listeners(ExtentReportListener.class)
public class LoginServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private HttpSession session;
    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet loginServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        loginServlet = new LoginServlet(authService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward về login.jsp")
    public void tcNg01_doGetUnauthenticatedForwardsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        loginServlet.doGet(req, resp);

        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập redirect về /books")
    public void tcNg02_doGetAuthenticatedRedirectsToBooks() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser"))
                .thenReturn(new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true));

        loginServlet.doGet(req, resp);

        verify(resp).sendRedirect("/books");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke"}, description = "TC_NG_03: LoginServlet.doPost đăng nhập thành công lưu session và redirect /books")
    public void tcNg03_doPostLoginSuccessSetsSessionAndRedirects() throws Exception {
        User admin = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(req.getSession(true)).thenReturn(session);

        loginServlet.doPost(req, resp);

        verify(session).setAttribute("currentUser", admin);
        verify(resp).sendRedirect("/books");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: LoginServlet.doPost thất bại khi sai mật khẩu hoặc tài khoản bị khóa")
    public void tcNg04_doPostLoginFailureInvalidAndLockedAccount() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Wrong123");
        when(authService.login("admin", "Wrong123")).thenReturn(null);

        loginServlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher, times(1)).forward(req, resp);

        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        loginServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher, times(2)).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
