package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

class BookSeleniumTest extends BaseSeleniumSetup {

    private BooksPage booksPage;

    @BeforeEach
    void loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open(baseUrl);
        loginPage.login("admin", "Admin123");
        wait.until(ExpectedConditions.urlContains("/books"));
        booksPage = new BooksPage(driver, wait);
        booksPage.waitUntilLoaded();
    }

    @Test
    @DisplayName("TC_SE_06: Thêm sách mới thành công với mã sách động")
    void tcSe06_createBookWithDynamicCodeSuccess() {
        String code = uniqueBookCode();

        booksPage.createBook(code, "Selenium Testing", "35000", "5", "QA");

        assertTrue(booksPage.hasSuccessMessage(), "Phải hiển thị #success-msg khi thêm sách thành công");
        assertTrue(booksPage.hasBookCode(code), "Bảng sách phải chứa dòng có data-book-code=" + code);
    }

    @Test
    @DisplayName("TC_SE_07: Thêm sách thất bại khi nhập mã sách đã tồn tại (BK-001)")
    void tcSe07_createBookDuplicateCodeShowsError() {
        booksPage.createBook("BK-001", "Duplicate Book", "20000", "2", "Testing");

        assertTrue(booksPage.hasErrorMessage(), "Phải hiển thị #error-msg khi trùng mã sách");
        assertTrue(booksPage.getErrorMessage().contains("BK-001"));
    }

    @Test
    @DisplayName("TC_SE_08: Tìm kiếm sách theo từ khóa 'Clean Code' và khôi phục toàn bộ danh sách")
    void tcSe08_searchBooksByKeywordAndResetSearch() {
        booksPage.search("Clean Code");
        assertTrue(booksPage.hasBookCode("BK-001"));
        assertEquals(1, booksPage.getRowCount());

        booksPage.search("");
        assertTrue(booksPage.getRowCount() >= 5);
        assertTrue(booksPage.hasBookCode("BK-002"));
    }

    @Test
    @DisplayName("TC_SE_09: Xóa sách vừa tạo trên giao diện bằng nút Xóa")
    void tcSe09_deleteCreatedBookSuccess() {
        String code = uniqueBookCode();
        booksPage.createBook(code, "Book To Delete", "18000", "3", "Testing");
        assertTrue(booksPage.hasBookCode(code));

        booksPage.deleteBookByCode(code);

        assertTrue(booksPage.hasSuccessMessage(), "Phải hiển thị #success-msg khi xóa sách thành công");
        assertFalse(booksPage.hasBookCode(code), "Dòng sách vừa xóa phải biến mất khỏi #book-table");
    }

    @Test
    @DisplayName("TC_SE_10 [Bug BR-BOOK-04]: Cập nhật thông tin sách qua nút Sửa")
    void tcSe10_updateCreatedBookViaEditButton() {
        String code = uniqueBookCode();
        booksPage.createBook(code, "Original Title", "25000", "4", "Testing");
        assertTrue(booksPage.hasBookCode(code));

        booksPage.clickEditByCode(code);
        booksPage.updateTitleAndPriceAndSave("Updated Title", "45000");

        assertTrue(booksPage.hasSuccessMessage(),
                "Cập nhật sách hợp lệ phải hiển thị #success-msg (hiện bị lỗi: "
                        + (booksPage.hasErrorMessage() ? booksPage.getErrorMessage() : "không có thông báo") + ")");
        assertEquals("Updated Title", booksPage.getTitleByCode(code));
    }
}
