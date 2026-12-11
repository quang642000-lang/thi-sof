package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

class AuthSeleniumTest extends BaseSeleniumSetup {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới hợp lệ với dữ liệu động và đăng nhập thành công")
    void tcSe01_registerNewUserAndLoginSuccess() {
        String username = uniqueUsername();
        String email = username + "@library.local";

        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);
        registerPage.register(username, email, "Pass1234", "Pass1234");

        LoginPage loginPage = new LoginPage(driver, wait);
        assertTrue(loginPage.hasSuccessMessage(), "Phải hiển thị #success-msg sau khi đăng ký thành công");

        loginPage.login(username, "Pass1234");
        wait.until(ExpectedConditions.urlContains("/books"));

        BooksPage booksPage = new BooksPage(driver, wait);
        booksPage.waitUntilLoaded();
        assertTrue(booksPage.getWelcomeText().contains(username),
                "#welcome-user phải chứa tên tài khoản vừa đăng ký");
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi xác nhận mật khẩu không khớp và giữ lại username/email")
    void tcSe02_registerFailurePasswordMismatchKeepsFields() {
        String username = uniqueUsername();
        String email = username + "@library.local";

        RegisterPage registerPage = new RegisterPage(driver, wait);
        registerPage.open(baseUrl);
        registerPage.register(username, email, "Pass1234", "Pass9999");

        assertTrue(registerPage.isAtRegisterPage(), "Phải ở lại trang /register khi đăng ký lỗi");
        String errorText = registerPage.getErrorMessage();
        assertFalse(errorText.isBlank(), "Phải hiển thị #error-msg");
        assertEquals(username, registerPage.getUsernameValue());
        assertEquals(email, registerPage.getEmailValue());
    }

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin")
    void tcSe03_loginAdminSuccessShowsBooksPage() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "Admin123");

        wait.until(ExpectedConditions.urlContains("/books"));
        BooksPage booksPage = new BooksPage(driver, wait);
        booksPage.waitUntilLoaded();

        assertTrue(booksPage.getWelcomeText().contains("admin"));
        assertTrue(booksPage.getRowCount() >= 5);
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại khi sai mật khẩu và khi tài khoản bị khóa")
    void tcSe04_loginFailureWrongPasswordAndLockedAccount() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);

        loginPage.login("admin", "WrongPass1");
        assertTrue(loginPage.isAtLoginPage());
        assertTrue(loginPage.hasErrorMessage());

        loginPage.login("locked", "Locked123");
        assertTrue(loginPage.isAtLoginPage());
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"),
                "Tài khoản bị khóa phải hiển thị thông báo 'Tài khoản đã bị khóa'");
    }

    @Test
    @DisplayName("TC_SE_05: Đăng xuất và kiểm tra bảo vệ phiên truy cập /books")
    void tcSe05_logoutAndDirectAccessBooksRedirectsToLogin() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "Admin123");
        wait.until(ExpectedConditions.urlContains("/books"));

        BooksPage booksPage = new BooksPage(driver, wait);
        booksPage.waitUntilLoaded();
        booksPage.logout();

        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(loginPage.isAtLoginPage());

        booksPage.open(baseUrl);
        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(loginPage.isAtLoginPage(), "Truy cập /books sau khi đăng xuất phải redirect về /login");
    }
}
