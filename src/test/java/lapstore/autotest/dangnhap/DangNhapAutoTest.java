package lapstore.autotest.dangnhap;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử tự động chức năng Đăng nhập - Phân quyền (UC001),
 * ánh xạ từ sheet "Đăng nhập - Phân quyền" trong Lapstore_Manual_Test_Cases.xlsx.
 *
 * <p>Chạy bằng Maven profile autotest: {@code mvn test -Pautotest}</p>
 */
@Tag("autotest")
@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class DangNhapAutoTest {

    private static final String LOGIN_URL = "/login";
    private static final String LOGIN_ERROR_URL = "/login?error";
    private static final String LOGIN_LOGOUT_URL = "/login?logout";
    private static final String LOGOUT_URL = "/logout";
    private static final String PRODUCTS_SEARCH_URL = "/products/search";
    private static final String SALES_HISTORY_URL = "/sales/history";
    private static final String SALES_INVOICES_URL = "/sales/invoices";
    private static final String CSS_URL = "/css/lapstore.css";
    private static final String LOGIN_JS_URL = "/js/login.js";

    private static final String USERNAME_PARAM = "username";
    private static final String PASSWORD_PARAM = "password";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_SALES_STAFF = "SALES_STAFF";

    private static final String ADMIN_USERNAME = "admin.nam";
    private static final String ADMIN_FULL_NAME = "Nguyễn Hoàng Nam";
    private static final String STAFF_USERNAME = "nv.minhanh";
    private static final String LOCKED_USERNAME = "tuan.dm";
    private static final String UNKNOWN_USERNAME = "khongco";
    private static final String DEFAULT_PASSWORD = "123456";
    private static final String WRONG_PASSWORD = "000000";
    private static final String SQL_INJECTION_PAYLOAD = "' OR '1'='1";

    private static final String LOGIN_ERROR_MESSAGE =
            "Tên đăng nhập hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.";
    private static final String ADMIN_ROLE_LABEL = "Admin";
    private static final String ADMIN_MENU_LABEL = "Quản trị cửa hàng";
    private static final String STAFF_ROLE_LABEL = "Nhân viên bán hàng";
    private static final String QUICK_CHIP_LABEL = "Admin: admin.nam";
    private static final String ACCESS_DENIED_BACK_BUTTON = "Quay lại trang chính";
    private static final String BCRYPT_PREFIX = "$2a$";
    private static final int BCRYPT_HASH_LENGTH = 60;

    private static final String SELECT_PASSWORD_HASH_SQL =
            "SELECT password_hash FROM user_account";

    private static final Pattern LOGIN_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/login(?:\\?.*)?$");
    private static final Pattern LOGIN_ERROR_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/login\\?error(?:[=&].*)?$");
    private static final Pattern LOGIN_LOGOUT_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/login\\?logout(?:[=&].*)?$");
    private static final Pattern PRODUCTS_SEARCH_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/products/search(?:\\?.*)?$");

    private static final Pattern INPUT_TAG_PATTERN =
            Pattern.compile("<input(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern REQUIRED_ATTR_PATTERN =
            Pattern.compile("(?:^|\\s)required(?:\\s*=|(?=[\\s/>])|$)", Pattern.CASE_INSENSITIVE);

    private final MockMvc mockMvc;
    private final JdbcTemplate jdbcTemplate;

    public DangNhapAutoTest(MockMvc mockMvc, JdbcTemplate jdbcTemplate) {
        this.mockMvc = mockMvc;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Test
    @DisplayName("TC_001 - [UC001] Hiển thị trang đăng nhập và tải đúng CSS/JS")
    public void shouldDisplayLoginPageAndStaticAssets() throws Exception {
        MvcResult result = mockMvc.perform(get(LOGIN_URL))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(result);
        assertTrue(containsInputWithName(html, USERNAME_PARAM),
                "Trang đăng nhập thiếu ô nhập username");
        assertTrue(containsInputWithName(html, PASSWORD_PARAM),
                "Trang đăng nhập thiếu ô nhập password");
        assertTrue(html.contains("Đăng nhập"),
                "Trang đăng nhập thiếu nút Đăng nhập");
        assertTrue(html.contains(CSS_URL),
                "Trang đăng nhập chưa liên kết " + CSS_URL);
        assertTrue(html.contains(LOGIN_JS_URL),
                "Trang đăng nhập chưa liên kết " + LOGIN_JS_URL);

        mockMvc.perform(get(CSS_URL)).andExpect(status().isOk());
        mockMvc.perform(get(LOGIN_JS_URL)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("TC_002 - [UC001] Admin đăng nhập thành công")
    public void shouldLoginSuccessfullyAsAdmin() throws Exception {
        MockHttpSession session = loginExpectSuccess(
                ADMIN_USERNAME, DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);

        MvcResult page = mockMvc.perform(get(PRODUCTS_SEARCH_URL).session(session))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(page);
        assertTrue(html.contains(ADMIN_FULL_NAME),
                "Không thấy họ tên Admin: " + ADMIN_FULL_NAME);
        assertTrue(html.contains(ADMIN_ROLE_LABEL),
                "Không thấy vai trò: " + ADMIN_ROLE_LABEL);
        assertTrue(html.contains(ADMIN_MENU_LABEL),
                "Không thấy nhóm menu: " + ADMIN_MENU_LABEL);
    }

    @Test
    @DisplayName("TC_003 - [UC001] Nhân viên đăng nhập thành công")
    public void shouldLoginSuccessfullyAsSalesStaff() throws Exception {
        MockHttpSession session = loginExpectSuccess(
                STAFF_USERNAME, DEFAULT_PASSWORD, STAFF_USERNAME, ROLE_SALES_STAFF);

        MvcResult page = mockMvc.perform(get(PRODUCTS_SEARCH_URL).session(session))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(page);
        assertTrue(html.contains(STAFF_ROLE_LABEL),
                "Không thấy vai trò: " + STAFF_ROLE_LABEL);
        assertFalse(html.contains(ADMIN_MENU_LABEL),
                "Nhân viên bán hàng không được thấy menu: " + ADMIN_MENU_LABEL);
    }

    @Test
    @DisplayName("TC_004 - [UC001] Đăng nhập thất bại khi sai mật khẩu")
    public void shouldRejectLoginWithWrongPassword() throws Exception {
        String errorHtml = loginExpectFailureAndGetErrorPage(ADMIN_USERNAME, WRONG_PASSWORD);
        assertTrue(errorHtml.contains(LOGIN_ERROR_MESSAGE),
                "Thông báo lỗi sai mật khẩu không khớp yêu cầu");
    }

    @Test
    @DisplayName("TC_005 - [UC001] Tên đăng nhập không tồn tại trả về cùng thông báo lỗi")
    public void shouldRejectLoginWithUnknownUsernameUsingSameMessage() throws Exception {
        String errorHtml = loginExpectFailureAndGetErrorPage(UNKNOWN_USERNAME, DEFAULT_PASSWORD);
        assertTrue(errorHtml.contains(LOGIN_ERROR_MESSAGE),
                "Thông báo lỗi tài khoản không tồn tại phải giống sai mật khẩu");
    }

    @Test
    @DisplayName("TC_006 - [UC001] Từ chối đăng nhập khi tài khoản bị khóa (tuan.dm)")
    public void shouldRejectLoginForLockedAccount() throws Exception {
        String errorHtml = loginExpectFailureAndGetErrorPage(LOCKED_USERNAME, DEFAULT_PASSWORD);
        assertTrue(errorHtml.contains(LOGIN_ERROR_MESSAGE),
                "Tài khoản bị khóa phải bị từ chối và hiển thị thông báo lỗi");
    }

    @Test
    @DisplayName("TC_007 - [UC001] Bỏ trống tên đăng nhập hoặc mật khẩu")
    public void shouldRequireUsernameAndPasswordAndRejectBlankSubmission() throws Exception {
        MvcResult loginPage = mockMvc.perform(get(LOGIN_URL))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(loginPage);
        assertTrue(hasRequiredAttribute(html, USERNAME_PARAM),
                "Ô username cần thuộc tính required ở phía trình duyệt");
        assertTrue(hasRequiredAttribute(html, PASSWORD_PARAM),
                "Ô password cần thuộc tính required ở phía trình duyệt");

        // Bảo vệ bổ sung phía máy chủ nếu request vẫn được gửi đi
        loginExpectFailure(ADMIN_USERNAME, "");
        loginExpectFailure("", DEFAULT_PASSWORD);
        loginExpectFailure("", "");
    }

    @Test
    @DisplayName("TC_008 - [UC001] Tên đăng nhập không phân biệt hoa thường và bỏ khoảng trắng thừa")
    public void shouldLoginWithUppercaseAndTrimmedUsername() throws Exception {
        loginExpectSuccess("  ADMIN.NAM  ", DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);
    }

    @Test
    @DisplayName("TC_009 - [UC001] Mật khẩu phân biệt khoảng trắng đầu cuối")
    public void shouldRejectPasswordWithLeadingAndTrailingSpaces() throws Exception {
        loginExpectFailure(ADMIN_USERNAME, " " + DEFAULT_PASSWORD + " ");
    }

    @Test
    @DisplayName("TC_010 - [UC001] Chặn chuỗi SQL Injection khi đăng nhập, không lỗi 500")
    public void shouldRejectSqlInjectionWithoutServerError() throws Exception {
        MvcResult result = mockMvc.perform(formLogin(LOGIN_URL)
                        .user(USERNAME_PARAM, SQL_INJECTION_PAYLOAD)
                        .password(PASSWORD_PARAM, SQL_INJECTION_PAYLOAD))
                .andExpect(unauthenticated())
                .andReturn();

        int responseStatus = result.getResponse().getStatus();
        assertFalse(responseStatus >= 500,
                "Không được phát sinh lỗi HTTP 5xx khi nhập chuỗi SQL Injection, thực tế: " + responseStatus);
        assertTrue(responseStatus >= 300 && responseStatus < 400,
                "Phải chuyển hướng về trang lỗi đăng nhập, thực tế: " + responseStatus);
        assertRedirectedTo(result, LOGIN_ERROR_REDIRECT_PATTERN, "/login?error");
    }

    @Test
    @DisplayName("TC_011 - [UC001] Trang đăng nhập cung cấp script ẩn/hiện mật khẩu (cần kiểm tra JS trên trình duyệt)")
    public void shouldServeLoginScriptForPasswordVisibilityToggle() throws Exception {
        MvcResult loginPage = mockMvc.perform(get(LOGIN_URL))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(loginPage);
        assertTrue(html.contains(LOGIN_JS_URL),
                "Trang đăng nhập phải nạp " + LOGIN_JS_URL + " cho nút ẩn/hiện mật khẩu");

        MvcResult scriptResult = mockMvc.perform(get(LOGIN_JS_URL))
                .andExpect(status().isOk())
                .andReturn();
        assertFalse(getUtf8Content(scriptResult).isBlank(),
                "File " + LOGIN_JS_URL + " không được rỗng");
    }

    @Test
    @DisplayName("TC_012 - [UC001] Trang đăng nhập có chip chọn nhanh tài khoản Admin (cần kiểm tra JS & rà soát bảo mật)")
    public void shouldContainQuickFillAdminChipOnLoginPage() throws Exception {
        MvcResult loginPage = mockMvc.perform(get(LOGIN_URL))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(loginPage);
        assertTrue(html.contains(QUICK_CHIP_LABEL),
                "Không thấy chip chọn nhanh: " + QUICK_CHIP_LABEL);
    }

    @Test
    @DisplayName("TC_013 - [UC001] Đăng xuất thành công và hủy phiên đăng nhập")
    public void shouldLogoutAndInvalidateSession() throws Exception {
        MockHttpSession session = loginExpectSuccess(
                ADMIN_USERNAME, DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);

        MvcResult logoutResult = mockMvc.perform(post(LOGOUT_URL).with(csrf()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();
        assertRedirectedTo(logoutResult, LOGIN_LOGOUT_REDIRECT_PATTERN, "/login?logout");

        assertTrue(session.isInvalid(), "Phiên HttpSession phải bị hủy sau khi đăng xuất");

        MvcResult logoutPage = mockMvc.perform(get(LOGIN_LOGOUT_URL))
                .andExpect(status().isOk())
                .andReturn();
        assertTrue(getUtf8Content(logoutPage).toLowerCase(Locale.ROOT).contains("đăng xuất"),
                "Trang /login?logout phải hiển thị thông báo đã đăng xuất");

        MvcResult retryResult = mockMvc.perform(get(SALES_HISTORY_URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();
        assertRedirectedTo(retryResult, LOGIN_REDIRECT_PATTERN, "/login");
    }

    @Test
    @DisplayName("TC_014 - [UC001] Chặn xem lại dữ liệu sau khi đăng xuất (chống cache & hết hạn phiên)")
    public void shouldPreventViewingProtectedDataAfterLogout() throws Exception {
        MockHttpSession session = loginExpectSuccess(
                ADMIN_USERNAME, DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);

        MvcResult protectedPage = mockMvc.perform(get(SALES_HISTORY_URL).session(session))
                .andExpect(status().isOk())
                .andReturn();

        String cacheControl = protectedPage.getResponse().getHeader("Cache-Control");
        assertNotNull(cacheControl, "Trang nội bộ cần có header Cache-Control");
        String normalizedCacheControl = cacheControl.toLowerCase(Locale.ROOT);
        assertTrue(normalizedCacheControl.contains("no-store")
                        || normalizedCacheControl.contains("no-cache"),
                "Header Cache-Control cần chặn lưu cache (no-store/no-cache) để nút Back không lộ dữ liệu");

        MvcResult logoutResult = mockMvc.perform(post(LOGOUT_URL).with(csrf()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();
        assertRedirectedTo(logoutResult, LOGIN_LOGOUT_REDIRECT_PATTERN, "/login?logout");

        assertTrue(session.isInvalid(), "Phiên phải hết hiệu lực sau khi đăng xuất");

        MvcResult retryResult = mockMvc.perform(get(SALES_HISTORY_URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();
        assertRedirectedTo(retryResult, LOGIN_REDIRECT_PATTERN, "/login");
    }

    @ParameterizedTest(name = "TC_015 - Chưa đăng nhập truy cập {0} phải chuyển về /login")
    @ValueSource(strings = {"/", "/sales/new", "/sales/history", "/admin/accounts"})
    @DisplayName("TC_015 - [UC001] Chưa đăng nhập truy cập trang nội bộ")
    public void shouldRedirectUnauthenticatedUserToLogin(String url) throws Exception {
        MvcResult result = mockMvc.perform(get(url))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();
        assertRedirectedTo(result, LOGIN_REDIRECT_PATTERN, "/login");
    }

    @ParameterizedTest(name = "TC_016 - Nhân viên truy cập {0} bị chặn 403")
    @ValueSource(strings = {
            "/admin/accounts",
            "/admin/products",
            "/admin/manufacturers",
            "/admin/reports"
    })
    @DisplayName("TC_016 - [UC001] Nhân viên bán hàng bị chặn khi truy cập URL quản trị")
    public void shouldForbidSalesStaffFromAdminUrls(String adminUrl) throws Exception {
        MockHttpSession staffSession = loginExpectSuccess(
                STAFF_USERNAME, DEFAULT_PASSWORD, STAFF_USERNAME, ROLE_SALES_STAFF);

        MvcResult result = mockMvc.perform(get(adminUrl).session(staffSession))
                .andExpect(status().isForbidden())
                .andReturn();

        String forwardedUrl = result.getResponse().getForwardedUrl();
        if (forwardedUrl != null && !forwardedUrl.isBlank()) {
            String normalizedForward = forwardedUrl.startsWith("/") ? forwardedUrl : "/" + forwardedUrl;
            MvcResult errorPage = mockMvc.perform(get(normalizedForward).session(staffSession))
                    .andReturn();
            int errorPageStatus = errorPage.getResponse().getStatus();
            assertTrue(errorPageStatus == 200 || errorPageStatus == 403,
                    "Trang lỗi quyền truy cập phải trả 200 hoặc 403, thực tế: " + errorPageStatus);
            assertTrue(getUtf8Content(errorPage).contains(ACCESS_DENIED_BACK_BUTTON),
                    "Trang 403 cần có nút: " + ACCESS_DENIED_BACK_BUTTON);
        }
    }

    @ParameterizedTest(name = "TC_017 - Admin truy cập {0} trả về 200 OK")
    @ValueSource(strings = {
            "/admin/accounts",
            "/admin/products",
            "/admin/manufacturers",
            "/admin/reports"
    })
    @DisplayName("TC_017 - [UC001] Admin truy cập đầy đủ 4 chức năng quản trị")
    public void shouldAllowAdminToAccessAllAdminUrls(String adminUrl) throws Exception {
        MockHttpSession adminSession = loginExpectSuccess(
                ADMIN_USERNAME, DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);

        mockMvc.perform(get(adminUrl).session(adminSession))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("TC_018 - [UC001] POST thiếu CSRF token bị từ chối với HTTP 403")
    public void shouldRejectPostWithoutCsrfToken() throws Exception {
        MockHttpSession staffSession = loginExpectSuccess(
                STAFF_USERNAME, DEFAULT_PASSWORD, STAFF_USERNAME, ROLE_SALES_STAFF);

        // Lưu ý theo manual test: nếu /error/403 chỉ khai báo GET, khi chạy Tomcat thật POST forward có thể trả 405.
        mockMvc.perform(post(SALES_INVOICES_URL).session(staffSession))
                .andExpect(status().isForbidden());
    }

    @Test
    @Disabled("Dự đoán FAIL theo ghi chú manual test (trạng thái khóa chỉ kiểm tra lúc đăng nhập). "
            + "Bật lại và điền URL khóa tài khoản của Admin khi đã xác nhận route/tham số ở nhánh feature/dang-nhap-phan-quyen.")
    @DisplayName("TC_019 - [UC001] Tài khoản bị khóa khi đang đăng nhập phải bị chặn ngay")
    public void shouldBlockSessionImmediatelyWhenAccountIsLocked() throws Exception {
        MockHttpSession staffSession = loginExpectSuccess(
                STAFF_USERNAME, DEFAULT_PASSWORD, STAFF_USERNAME, ROLE_SALES_STAFF);
        MockHttpSession adminSession = loginExpectSuccess(
                ADMIN_USERNAME, DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);

        assertNotNull(adminSession);
        // TODO: Gửi POST khóa tài khoản nv.minhanh bằng adminSession kèm CSRF token.
        MvcResult result = mockMvc.perform(get("/sales/new").session(staffSession))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        assertRedirectedTo(result, LOGIN_REDIRECT_PATTERN, "/login");
    }

    @Test
    @DisplayName("TC_020 - [UC001] Mật khẩu trong bảng user_account lưu dạng băm BCrypt ($2a$)")
    public void shouldStorePasswordsAsBcryptHashes() {
        List<String> passwordHashes = jdbcTemplate.queryForList(
                SELECT_PASSWORD_HASH_SQL, String.class);

        assertFalse(passwordHashes.isEmpty(),
                "Bảng user_account phải có dữ liệu tài khoản mẫu");
        for (String hash : passwordHashes) {
            assertNotNull(hash, "password_hash không được null");
            assertTrue(hash.startsWith(BCRYPT_PREFIX),
                    "Mật khẩu băm phải bắt đầu bằng " + BCRYPT_PREFIX);
            assertTrue(hash.length() == BCRYPT_HASH_LENGTH,
                    "Mật khẩu băm BCrypt phải dài " + BCRYPT_HASH_LENGTH + " ký tự");
            assertNotEquals(DEFAULT_PASSWORD, hash,
                    "Không được lưu mật khẩu thô trong cơ sở dữ liệu");
        }
    }

    private MockHttpSession loginExpectSuccess(
            String inputUsername,
            String inputPassword,
            String expectedPrincipal,
            String expectedRole) throws Exception {
        MvcResult result = mockMvc.perform(formLogin(LOGIN_URL)
                        .user(USERNAME_PARAM, inputUsername)
                        .password(PASSWORD_PARAM, inputPassword))
                .andExpect(status().is3xxRedirection())
                .andExpect(authenticated().withUsername(expectedPrincipal).withRoles(expectedRole))
                .andReturn();
        assertRedirectedTo(result, PRODUCTS_SEARCH_REDIRECT_PATTERN, "/products/search");

        HttpSession session = result.getRequest().getSession(false);
        assertNotNull(session, "Phải tạo HttpSession sau khi đăng nhập thành công");
        return assertInstanceOf(MockHttpSession.class, session,
                "HttpSession trong MockMvc phải là MockHttpSession");
    }

    private MvcResult loginExpectFailure(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(formLogin(LOGIN_URL)
                        .user(USERNAME_PARAM, username)
                        .password(PASSWORD_PARAM, password))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();
        assertRedirectedTo(result, LOGIN_ERROR_REDIRECT_PATTERN, "/login?error");
        return result;
    }

    private String loginExpectFailureAndGetErrorPage(String username, String password)
            throws Exception {
        MvcResult failedResult = loginExpectFailure(username, password);
        HttpSession session = failedResult.getRequest().getSession(false);

        MvcResult errorPage;
        if (session instanceof MockHttpSession mockSession) {
            errorPage = mockMvc.perform(get(LOGIN_ERROR_URL).session(mockSession))
                    .andExpect(status().isOk())
                    .andReturn();
        } else {
            errorPage = mockMvc.perform(get(LOGIN_ERROR_URL))
                    .andExpect(status().isOk())
                    .andReturn();
        }
        return getUtf8Content(errorPage);
    }

    private void assertRedirectedTo(
            MvcResult result,
            Pattern expectedPattern,
            String expectedDescription) {
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        assertNotNull(redirectedUrl,
                "Thiếu header Location chuyển hướng về " + expectedDescription);
        assertTrue(expectedPattern.matcher(redirectedUrl).matches(),
                "Đường dẫn chuyển hướng không khớp " + expectedDescription
                        + ", thực tế: " + redirectedUrl);
    }

    private String getUtf8Content(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private boolean containsInputWithName(String html, String inputName) {
        return findInputTagByName(html, inputName) != null;
    }

    private boolean hasRequiredAttribute(String html, String inputName) {
        String inputTag = findInputTagByName(html, inputName);
        if (inputTag == null) {
            return false;
        }
        return REQUIRED_ATTR_PATTERN.matcher(inputTag).find();
    }

    private String findInputTagByName(String html, String inputName) {
        Pattern namePattern = Pattern.compile(
                "(?<![a-zA-Z0-9_-])name\\s*=\\s*(?:\"" + Pattern.quote(inputName)
                        + "\"|'" + Pattern.quote(inputName) + "')",
                Pattern.CASE_INSENSITIVE);
        Matcher matcher = INPUT_TAG_PATTERN.matcher(html);
        while (matcher.find()) {
            String tag = matcher.group();
            if (namePattern.matcher(tag).find()) {
                return tag;
            }
        }
        return null;
    }
}
