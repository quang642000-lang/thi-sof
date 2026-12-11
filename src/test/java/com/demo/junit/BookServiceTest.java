package com.demo.junit;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bookService = new BookService();
    }

    @Test
    @DisplayName("TC_JU_07: Thêm sách mới hợp lệ, chuẩn hóa mã in hoa và biên copies=0")
    void tcJu07_createBookValidNormalizesCodeAndZeroCopies() {
        Book created = bookService.create(
                "  bk-006  ",
                "  Domain-Driven Design  ",
                25_000.0,
                0,
                "  Architecture  "
        );
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("BK-006", created.getCode());
        assertEquals("Domain-Driven Design", created.getTitle());
        assertEquals(25_000.0, created.getPrice(), 0.01);
        assertEquals(0, created.getCopies());
        assertEquals("Architecture", created.getCategory());
    }

    static Stream<Arguments> invalidCreateBookProvider() {
        return Stream.of(
                Arguments.of("bk-001", "Valid Title", 10_000.0, 1, "Testing"),
                Arguments.of("AB", "Valid Title", 10_000.0, 1, "Testing"),
                Arguments.of("BK-010", "A", 10_000.0, 1, "Testing"),
                Arguments.of("BK-011", "Valid Title", 0.0, 1, "Testing"),
                Arguments.of("BK-012", "Valid Title", 1_000_001.0, 1, "Testing"),
                Arguments.of("BK-013", "Valid Title", Double.NaN, 1, "Testing"),
                Arguments.of("BK-014", "Valid Title", 10_000.0, -1, "Testing"),
                Arguments.of("BK-015", "Valid Title", 10_000.0, 1_001, "Testing"),
                Arguments.of("BK-016", "Valid Title", 10_000.0, 1, "X")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidCreateBookProvider")
    @DisplayName("TC_JU_08: Thêm sách thất bại khi vi phạm biên hoặc trùng mã")
    void tcJu08_createBookInvalidOrDuplicateThrows(
            String code, String title, double price, int copies, String category) {
        assertThrows(IllegalArgumentException.class,
                () -> bookService.create(code, title, price, copies, category));
    }

    @Test
    @DisplayName("TC_JU_09: Cập nhật sách hợp lệ tại biên trên và lỗi khi ID không tồn tại / trùng mã")
    void tcJu09_updateBookValidUpperBoundsAndInvalidCases() {
        Book updated = bookService.update(1, "BK-001", "Clean Code 2nd", 1_000_000.0, 1_000, "Software Engineering");
        assertNotNull(updated);
        assertEquals(1, updated.getId());
        assertEquals("Clean Code 2nd", updated.getTitle());
        assertEquals(1_000_000.0, updated.getPrice(), 0.01);
        assertEquals(1_000, updated.getCopies());

        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(999, "BK-999", "Unknown", 10_000.0, 1, "Testing"));
        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(1, "BK-002", "Clean Code", 15_000.0, 10, "Software Engineering"));
    }

    @Test
    @DisplayName("TC_JU_10: Xóa sách tồn tại thành công và xóa ID không tồn tại ném IllegalArgumentException")
    void tcJu10_deleteBookExistingAndNonExisting() {
        assertNotNull(bookService.findById(4));
        bookService.delete(4);
        assertNull(bookService.findById(4));

        assertThrows(IllegalArgumentException.class, () -> bookService.delete(999));
    }

    @Test
    @DisplayName("TC_JU_11: Tìm kiếm sách theo mã, tên, thể loại và từ khóa null/rỗng")
    void tcJu11_searchBooksByCodeTitleCategoryAndBlank() {
        assertEquals(5, bookService.search(null).size());
        assertEquals(5, bookService.search("   ").size());

        List<Book> byCode = bookService.search("bk-003");
        assertEquals(1, byCode.size());
        assertEquals("BK-003", byCode.get(0).getCode());

        List<Book> byTitle = bookService.search("clean");
        assertEquals(1, byTitle.size());
        assertEquals("BK-001", byTitle.get(0).getCode());

        List<Book> byCategory = bookService.search("software engineering");
        assertEquals(2, byCategory.size());
    }
}
