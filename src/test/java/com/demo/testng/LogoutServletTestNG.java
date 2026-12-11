package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

@Listeners(ExtentReportListener.class)
public class LogoutServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private HttpSession session;

    private AutoCloseable mocks;
    private LogoutServlet logoutServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        logoutServlet = new LogoutServlet(authService);
        when(req.getContextPath()).thenReturn("");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"regression"}, description = "TC_NG_07: LogoutServlet.doGet và doPost hủy session hiện tại và redirect về /login")
    public void tcNg07_doGetAndDoPostInvalidateSessionAndRedirect() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        logoutServlet.doGet(req, resp);
        verify(session).invalidate();
        verify(resp, times(1)).sendRedirect("/login");

        when(req.getSession(false)).thenReturn(null);
        logoutServlet.doPost(req, resp);
        verify(resp, times(2)).sendRedirect("/login");
    }
}
