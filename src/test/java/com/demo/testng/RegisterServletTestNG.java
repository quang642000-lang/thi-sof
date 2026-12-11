package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
public class RegisterServletTestNG {

    @Mock
    private AuthService authService;
    @Mock
    private HttpServletRequest req;
    @Mock
    private HttpServletResponse resp;
    @Mock
    private RequestDispatcher loginDispatcher;
    @Mock
    private RequestDispatcher registerDispatcher;

    private AutoCloseable mocks;
    private RegisterServlet registerServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        registerServlet = new RegisterServlet(authService);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(loginDispatcher);
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(registerDispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(groups = {"smoke"}, description = "TC_NG_05: RegisterServlet.doPost đăng ký thành công gán success và forward về login.jsp")
    public void tcNg05_doPostRegisterSuccessForwardsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("new_student");
        when(req.getParameter("email")).thenReturn("new_student@library.local");
        when(req.getParameter("password")).thenReturn("Pass1234");
        when(req.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("new_student", "new_student@library.local", "Pass1234", "Pass1234"))
                .thenReturn(new User(4, "new_student", "new_student@library.local", "Pass1234", "USER", true));

        registerServlet.doPost(req, resp);

        verify(req).setAttribute(eq("success"), anyString());
        verify(loginDispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost thất bại giữ lại username/email và forward về register.jsp")
    public void tcNg06_doPostRegisterFailureKeepsInputsAndForwards() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("ab@library.local");
        when(req.getParameter("password")).thenReturn("Pass1234");
        when(req.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("ab", "ab@library.local", "Pass1234", "Pass1234"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập phải từ 3–20 ký tự"));

        registerServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập phải từ 3–20 ký tự");
        verify(req).setAttribute("username", "ab");
        verify(req).setAttribute("email", "ab@library.local");
        verify(registerDispatcher).forward(req, resp);
    }
}
