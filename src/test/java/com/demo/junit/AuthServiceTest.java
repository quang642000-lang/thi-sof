package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công không phân biệt hoa/thường và khoảng trắng đầu/cuối")
    void tcJu01_loginSuccessCaseInsensitiveAndTrimmed() {
        User user = authService.login("  ADMIN  ", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    static Stream<Arguments> invalidLoginProvider() {
        return Stream.of(
                Arguments.of("admin", "Wrong123"),
                Arguments.of("unknown", "Admin123"),
                Arguments.of(null, "Admin123"),
                Arguments.of("   ", "Admin123"),
                Arguments.of("admin", null),
                Arguments.of("admin", "")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidLoginProvider")
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai thông tin, null hoặc rỗng trả về null")
    void tcJu02_loginFailureInvalidOrBlankCredentials(String username, String password) {
        assertNull(authService.login(username, password));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập với tài khoản bị khóa ném IllegalStateException")
    void tcJu03_loginLockedAccountThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    static Stream<Arguments> passwordBoundaryProvider() {
        return Stream.of(
                Arguments.of("abcde1", true),
                Arguments.of("a".repeat(31) + "1", true),
                Arguments.of("abcd1", false),
                Arguments.of("a".repeat(32) + "1", false),
                Arguments.of("abc 12", false),
                Arguments.of("abcdef", false),
                Arguments.of("123456", false),
                Arguments.of(null, false)
        );
    }

    @ParameterizedTest
    @MethodSource("passwordBoundaryProvider")
    @DisplayName("TC_JU_04: Kiểm tra chính sách mật khẩu tại các giá trị biên (BR-AUTH-02)")
    void tcJu04_isValidPasswordBoundaryValues(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới hợp lệ tạo User role USER và active=true")
    void tcJu05_registerValidUser() {
        User created = authService.register(
                "  new_user01  ",
                "  newuser@library.local  ",
                "Password1",
                "Password1"
        );
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("newuser@library.local", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        User persisted = DataStore.getInstance().findUserByUsername("new_user01");
        assertNotNull(persisted);
        assertEquals(created.getId(), persisted.getId());
    }

    static Stream<Arguments> invalidRegisterProvider() {
        return Stream.of(
                Arguments.of("ADMIN", "unique1@library.local", "Password1", "Password1"),
                Arguments.of("ab", "unique2@library.local", "Password1", "Password1"),
                Arguments.of("valid_user2", "student@library.local", "Password1", "Password1"),
                Arguments.of("valid_user3", "bad-email", "Password1", "Password1"),
                Arguments.of("valid_user4", "unique4@library.local", "Password1", "Password2"),
                Arguments.of("valid_user5", "unique5@library.local", "short", "short")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRegisterProvider")
    @DisplayName("TC_JU_06: Đăng ký thất bại khi vi phạm định dạng, trùng lặp hoặc xác nhận mật khẩu sai")
    void tcJu06_registerInvalidInputThrows(String username, String email, String password, String confirmPassword) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword));
    }
}
