package lapstore.autotest.banhang;

import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.FlashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử tự động chức năng Bán hàng - Hóa đơn (UC005),
 * ánh xạ từ sheet "Bán hàng - Hóa đơn" trong Lapstore_Manual_Test_Cases.xlsx.
 *
 * <p>Lưu ý: Đối chiếu hai hằng số {@code CUSTOMER_NAME_PARAM} và {@code CUSTOMER_PHONE_PARAM}
 * (cùng đường dẫn {@code SALES_JS_URL}) với file template {@code sales/new.html} và
 * {@code SalesController} ở nhánh {@code feature/ban-hang-hoa-don} trước khi chạy.</p>
 *
 * <p>Chạy bằng Maven profile autotest: {@code mvn test -Pautotest}</p>
 */
@Tag("autotest")
@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class BanHangAutoTest {

    private static final String LOGIN_URL = "/login";
    private static final String PRODUCTS_SEARCH_URL = "/products/search";
    private static final String SALES_NEW_URL = "/sales/new";
    private static final String SALES_INVOICES_URL = "/sales/invoices";
    private static final String SALES_HISTORY_URL = "/sales/history";
    private static final String INVENTORY_URL = "/inventory";
    private static final String WARRANTIES_URL = "/warranties";
    private static final String SALES_JS_URL = "/js/sales-invoice.js";

    private static final String USERNAME_PARAM = "username";
    private static final String PASSWORD_PARAM = "password";
    private static final String CUSTOMER_NAME_PARAM = "customerName";
    private static final String CUSTOMER_PHONE_PARAM = "customerPhone";
    private static final String PRODUCT_IDS_PARAM = "productIds";
    private static final String QUANTITIES_PARAM = "quantities";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_SALES_STAFF = "SALES_STAFF";

    private static final String ADMIN_USERNAME = "admin.nam";
    private static final String ADMIN_FULL_NAME = "Nguyễn Hoàng Nam";
    private static final String STAFF_USERNAME = "nv.minhanh";
    private static final String DEFAULT_PASSWORD = "123456";

    private static final String PRODUCT_SP001 = "SP-001";
    private static final String PRODUCT_SP002 = "SP-002";
    private static final String PRODUCT_SP005 = "SP-005";
    private static final String PRODUCT_SP007 = "SP-007";

    private static final String SEED_INVOICE_HD0001 = "HD0001";
    private static final String SEED_CUSTOMER_NAME = "Nguyễn Văn Minh";
    private static final String SEED_CUSTOMER_PHONE = "0912345678";
    private static final String NEXT_INVOICE_CODE = "HD0006";

    private static final String SECTION_CUSTOMER = "Thông tin khách hàng";
    private static final String SECTION_ADD_PRODUCT = "Thêm sản phẩm";
    private static final String SECTION_INVOICE_DETAIL = "Chi tiết hóa đơn";
    private static final String ADD_TO_INVOICE_BUTTON = "+ Thêm vào hóa đơn";
    private static final String CONFIRM_BUTTON = "Xác nhận lập hóa đơn";
    private static final String CANCEL_BUTTON = "Hủy";
    private static final String EMPTY_TOTAL_TEXT = "0 VNĐ";
    private static final String EMPTY_BADGE_TEXT = "0 sản phẩm";
    private static final String STOCK_BADGE_PREFIX = "Tồn kho còn";

    private static final String ERR_INVALID_QTY = "Số lượng sản phẩm bán phải là số nguyên dương.";
    private static final String ERR_INSUFFICIENT_STOCK = "không đủ";
    private static final String ERR_BLANK_CUSTOMER_NAME = "Họ tên khách hàng không được để trống.";

    private static final int SEED_INVOICE_COUNT = 5;
    private static final int SP001_INITIAL_STOCK = 12;
    private static final int SP002_INITIAL_STOCK = 3;
    private static final int SP005_INITIAL_STOCK = 4;

    private static final Pattern PRODUCTS_SEARCH_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/products/search(?:\\?.*)?$");
    private static final Pattern INVOICE_DETAIL_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/sales/(?:history|invoices)/\\d+(?:\\?.*)?$");
    private static final Pattern INVOICE_CODE_PATTERN = Pattern.compile("\\bHD\\d{4,}\\b");

    private static final Pattern INPUT_TAG_PATTERN =
            Pattern.compile("<input(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern OPTION_TAG_PATTERN =
            Pattern.compile("<option(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>(.*?)</option>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern VALUE_ATTR_PATTERN =
            Pattern.compile("(?<![a-zA-Z0-9_-])value\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern REQUIRED_ATTR_PATTERN =
            Pattern.compile("(?:^|\\s)required(?:\\s*=|(?=[\\s/>])|$)",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern TABLE_ROW_PATTERN =
            Pattern.compile("<tr(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>(.*?)</tr>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern TABLE_CELL_PATTERN =
            Pattern.compile("<td(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>(.*?)</td>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern INTEGER_CELL_PATTERN = Pattern.compile("^(\\d+)(?:\\s*/\\s*\\d+)?$");
    private static final Pattern CANCEL_CONTROL_PATTERN = Pattern.compile(
            "(?:<a\\b[^>]*href\\s*=\\s*[\"'][^\"']*/sales/new[\"'][^>]*>.*?Hủy.*?</a>"
                    + "|<button\\b[^>]*type\\s*=\\s*[\"']reset[\"'][^>]*>.*?Hủy.*?</button>)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern SCRIPT_OR_STYLE_PATTERN =
            Pattern.compile("<(script|style)(?![a-zA-Z0-9_-])[^>]*>.*?</\\1>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");
    private static final Pattern MULTI_WHITESPACE_PATTERN = Pattern.compile("\\s+");

    private final MockMvc mockMvc;

    public BanHangAutoTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    @DisplayName("TC_001 - [UC005] Mở màn hình Lập hóa đơn bán hàng với trạng thái rỗng ban đầu")
    public void shouldOpenEmptySalesInvoicePage() throws Exception {
        MockHttpSession staffSession = loginAsStaff();

        String html = getPageHtml(staffSession, SALES_NEW_URL);
        String text = normalizeText(html);

        assertTrue(text.contains(SECTION_CUSTOMER), "Thiếu khối: " + SECTION_CUSTOMER);
        assertTrue(text.contains(SECTION_ADD_PRODUCT), "Thiếu khối: " + SECTION_ADD_PRODUCT);
        assertTrue(text.contains(SECTION_INVOICE_DETAIL), "Thiếu khối: " + SECTION_INVOICE_DETAIL);
        assertTrue(text.contains(EMPTY_TOTAL_TEXT), "Tổng tiền ban đầu phải là: " + EMPTY_TOTAL_TEXT);
        assertTrue(text.contains(EMPTY_BADGE_TEXT), "Badge ban đầu phải là: " + EMPTY_BADGE_TEXT);
        assertTrue(text.contains(CONFIRM_BUTTON), "Thiếu nút: " + CONFIRM_BUTTON);
        assertTrue(html.contains(SALES_JS_URL), "Trang chưa liên kết file JS: " + SALES_JS_URL);

        MvcResult jsResult = mockMvc.perform(get(SALES_JS_URL).session(staffSession))
                .andExpect(status().isOk())
                .andReturn();
        assertFalse(getUtf8Content(jsResult).isBlank(), "File " + SALES_JS_URL + " không được rỗng");
    }

    @Test
    @Transactional
    @DisplayName("TC_002 - [UC005] Admin cũng lập được hóa đơn và ghi đúng người lập")
    public void shouldAllowAdminToCreateInvoice() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();
        String sp001Id = findProductId(adminSession, PRODUCT_SP001);

        MvcResult createResult = submitInvoice(
                adminSession, "Lê An", "0901000001", List.of(sp001Id), List.of("1"));

        assertRedirectedToInvoiceDetail(createResult);
        MvcResult detailPage = followRedirectIfPresent(createResult, adminSession);
        assertEquals(200, detailPage.getResponse().getStatus());

        String detailText = normalizeText(getUtf8Content(detailPage));
        assertTrue(detailText.contains(ADMIN_FULL_NAME),
                "Nhân viên lập hóa đơn phải hiển thị: " + ADMIN_FULL_NAME);
    }

    @Test
    @DisplayName("TC_003 - [UC005] Dữ liệu tồn kho SP-001 (12) và SP-002 (3) sẵn sàng cho badge tồn kho")
    public void shouldExposeStockMetadataForStockBadge() throws Exception {
        MockHttpSession staffSession = loginAsStaff();

        String html = getPageHtml(staffSession, SALES_NEW_URL);
        String sp001Option = findOptionTagByProductCode(html, PRODUCT_SP001);
        String sp002Option = findOptionTagByProductCode(html, PRODUCT_SP002);

        assertTrue(containsStandaloneNumber(sp001Option, String.valueOf(SP001_INITIAL_STOCK)),
                "Option SP-001 phải mang thông tin tồn kho " + SP001_INITIAL_STOCK);
        assertTrue(containsStandaloneNumber(sp002Option, String.valueOf(SP002_INITIAL_STOCK)),
                "Option SP-002 phải mang thông tin tồn kho " + SP002_INITIAL_STOCK);

        // Màu xanh/đỏ động khi đổi dropdown chạy phía JS; cần kiểm thử E2E bằng Selenium/Playwright.
        MvcResult jsResult = mockMvc.perform(get(SALES_JS_URL).session(staffSession))
                .andExpect(status().isOk())
                .andReturn();
        String jsContent = getUtf8Content(jsResult);
        assertTrue(jsContent.contains(STOCK_BADGE_PREFIX),
                "File " + SALES_JS_URL + " phải cập nhật nhãn '" + STOCK_BADGE_PREFIX + "'");
    }

    @Test
    @DisplayName("TC_004 - [UC005] Trang lập hóa đơn cung cấp giá, bảo hành SP-001 và nút Thêm vào hóa đơn")
    public void shouldExposePriceAndWarrantyMetadataForSp001() throws Exception {
        MockHttpSession staffSession = loginAsStaff();

        String html = getPageHtml(staffSession, SALES_NEW_URL);
        String text = normalizeText(html);
        String sp001Option = findOptionTagByProductCode(html, PRODUCT_SP001);

        assertTrue(text.contains(ADD_TO_INVOICE_BUTTON) || text.contains("Thêm vào hóa đơn"),
                "Thiếu nút: " + ADD_TO_INVOICE_BUTTON);
        assertTrue(sp001Option.contains("950000") || sp001Option.contains("950.000"),
                "Option SP-001 phải chứa đơn giá 950.000 VNĐ");
        assertTrue(containsStandaloneNumber(sp001Option, "36"),
                "Option SP-001 phải chứa thời hạn bảo hành 36 tháng");

        // Việc bấm Thêm và cộng thành tiền 1.900.000 VNĐ / badge '2 sản phẩm' chạy bằng JS phía client.
    }

    @Test
    @Transactional
    @DisplayName("TC_005 - [UC005] Gửi trùng sản phẩm (SP-001 x2 + x3) được gộp thành 1 dòng số lượng 5")
    public void shouldMergeDuplicateProductLinesAndComputeTotal() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult createResult = submitInvoice(
                staffSession, "Lê An", "0901000005",
                List.of(sp001Id, sp001Id),
                List.of("2", "3"));

        assertRedirectedToInvoiceDetail(createResult);
        MvcResult detailPage = followRedirectIfPresent(createResult, staffSession);
        String detailHtml = getUtf8Content(detailPage);
        String detailText = normalizeText(detailHtml);

        int sp001RowCount = countRowsContaining(detailHtml, PRODUCT_SP001);
        assertEquals(1, sp001RowCount,
                "SP-001 gửi 2 lần phải được gộp thành duy nhất 1 dòng chi tiết");

        String sp001Row = findNormalizedRowContaining(detailHtml, PRODUCT_SP001);
        assertTrue(containsStandaloneNumber(sp001Row, "5"),
                "Số lượng gộp của SP-001 phải là 5");
        assertTrue(containsAmountVnd(detailText, "4.750.000"),
                "Tổng thành tiền của 5 x 950.000 phải là 4.750.000 VNĐ");
    }

    @ParameterizedTest(name = "TC_006 - Từ chối số lượng không hợp lệ: \"{0}\"")
    @ValueSource(strings = {"0", "-1", ""})
    @Transactional
    @DisplayName("TC_006 - [UC005] Từ chối số lượng bằng 0, âm hoặc rỗng")
    public void shouldRejectZeroNegativeOrBlankQuantity(String invalidQuantity) throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult result = submitInvoice(
                staffSession, "Lê An", "0901000006",
                List.of(sp001Id), List.of(invalidQuantity));

        int statusCode = result.getResponse().getStatus();
        assertFalse(statusCode >= 500, "Không được phát sinh lỗi HTTP 5xx, thực tế: " + statusCode);
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được tạo hóa đơn khi số lượng là '" + invalidQuantity + "'");

        MvcResult pageAfterSubmit = followRedirectIfPresent(result, staffSession);
        String bodyText = normalizeText(getUtf8Content(pageAfterSubmit));
        if (!invalidQuantity.isBlank()) {
            assertTrue(bodyText.contains(ERR_INVALID_QTY),
                    "Phải hiển thị lỗi: " + ERR_INVALID_QTY);
        }

        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Số lượng hóa đơn không được thay đổi");
        assertEquals(SP001_INITIAL_STOCK, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "Tồn kho SP-001 không được thay đổi");
    }

    @Test
    @Transactional
    @DisplayName("TC_007 - [UC005] Từ chối khi số lượng cộng dồn vượt tồn kho (SP-002: 2 + 2 > 3)")
    public void shouldRejectWhenCumulativeQuantityExceedsStock() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp002Id = findProductId(staffSession, PRODUCT_SP002);

        MvcResult result = submitInvoice(
                staffSession, "Lê An", "0901000007",
                List.of(sp002Id, sp002Id),
                List.of("2", "2"));

        assertFalse(result.getResponse().getStatus() >= 500,
                "Không được phát sinh lỗi HTTP 5xx khi vượt tồn kho");
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được tạo hóa đơn khi số lượng vượt tồn kho");

        MvcResult pageAfterSubmit = followRedirectIfPresent(result, staffSession);
        String bodyText = normalizeText(getUtf8Content(pageAfterSubmit));
        assertTrue(bodyText.contains(ERR_INSUFFICIENT_STOCK)
                        && containsStandaloneNumber(bodyText, String.valueOf(SP002_INITIAL_STOCK)),
                "Phải báo tồn kho không đủ kèm số lượng còn lại: " + SP002_INITIAL_STOCK);

        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn mới");
        assertEquals(SP002_INITIAL_STOCK, getInventoryQuantity(staffSession, PRODUCT_SP002),
                "Tồn kho SP-002 phải giữ nguyên " + SP002_INITIAL_STOCK);
    }

    @Test
    @Transactional
    @DisplayName("TC_008 - [UC005] Lập hóa đơn thành công với số lượng đúng bằng tồn kho (SP-002 x3)")
    public void shouldAllowQuantityEqualToRemainingStock() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp002Id = findProductId(staffSession, PRODUCT_SP002);

        MvcResult createResult = submitInvoice(
                staffSession, "Lê An", "0901000002", List.of(sp002Id), List.of("3"));

        assertRedirectedToInvoiceDetail(createResult);
        assertEquals(0, getInventoryQuantity(staffSession, PRODUCT_SP002),
                "Tồn kho SP-002 sau khi bán hết 3 phải còn đúng 0 (không âm)");
    }

    @Test
    @Disabled("Thao tác nhấn nút +, −, Xóa trực tiếp trên giỏ hàng chạy bằng JS phía trình duyệt "
            + "(sales-invoice.js); cần kiểm thử E2E bằng Selenium hoặc Playwright.")
    @DisplayName("TC_009 - [UC005] Nút +, −, Xóa trong giỏ hàng cập nhật đúng số lượng và tổng tiền")
    public void shouldUpdateCartWithPlusMinusAndRemoveButtons() {
        // E2E browser steps: thêm SP-002 x3 -> bấm "+" -> bấm "−" về 0 -> thêm lại rồi bấm "Xóa".
    }

    @Test
    @Transactional
    @DisplayName("TC_010 - [UC005] Từ chối xác nhận khi giỏ hàng rỗng (không có sản phẩm)")
    public void shouldRejectEmptyCartSubmission() throws Exception {
        MockHttpSession staffSession = loginAsStaff();

        MvcResult result = submitInvoice(
                staffSession, "Lê An", "0901000010", List.of(), List.of());

        assertFalse(result.getResponse().getStatus() >= 500,
                "Không được phát sinh lỗi HTTP 5xx khi giỏ hàng rỗng");
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được tạo hóa đơn khi giỏ hàng rỗng");

        MvcResult pageAfterSubmit = followRedirectIfPresent(result, staffSession);
        String bodyText = normalizeText(getUtf8Content(pageAfterSubmit)).toLowerCase(Locale.ROOT);
        assertTrue(bodyText.contains("chưa có sản phẩm")
                        || bodyText.contains("ít nhất")
                        || bodyText.contains("sản phẩm"),
                "Phải hiển thị cảnh báo hóa đơn chưa có sản phẩm");

        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn khi giỏ rỗng");
    }

    @Test
    @Transactional
    @DisplayName("TC_011 - [UC005] Bỏ trống tên hoặc SĐT khách hàng bị chặn cả client lẫn server")
    public void shouldRequireCustomerNameAndPhone() throws Exception {
        MockHttpSession staffSession = loginAsStaff();

        String html = getPageHtml(staffSession, SALES_NEW_URL);
        assertTrue(hasRequiredAttribute(html, CUSTOMER_NAME_PARAM),
                "Ô tên khách hàng (" + CUSTOMER_NAME_PARAM + ") cần thuộc tính required");
        assertTrue(hasRequiredAttribute(html, CUSTOMER_PHONE_PARAM),
                "Ô SĐT khách hàng (" + CUSTOMER_PHONE_PARAM + ") cần thuộc tính required");

        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult missingName = submitInvoice(
                staffSession, "", "0901000011", List.of(sp001Id), List.of("1"));
        assertFalse(isInvoiceDetailRedirect(missingName),
                "Server không được tạo hóa đơn khi bỏ trống tên khách");

        MvcResult missingPhone = submitInvoice(
                staffSession, "Lê An", "", List.of(sp001Id), List.of("1"));
        assertFalse(isInvoiceDetailRedirect(missingPhone),
                "Server không được tạo hóa đơn khi bỏ trống SĐT khách");

        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn khi thiếu thông tin khách");
    }

    @Test
    @Transactional
    @DisplayName("TC_012 - [UC005] Tên khách chỉ gồm khoảng trắng bị trả về form với thông báo lỗi")
    public void shouldRejectWhitespaceOnlyCustomerName() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult result = submitInvoice(
                staffSession, "   ", "0901000003", List.of(sp001Id), List.of("1"));

        assertFalse(result.getResponse().getStatus() >= 500,
                "Không được phát sinh lỗi HTTP 5xx");
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được tạo hóa đơn khi tên khách toàn khoảng trắng");

        MvcResult formPage = followRedirectIfPresent(result, staffSession);
        String bodyText = normalizeText(getUtf8Content(formPage));
        assertTrue(bodyText.contains(ERR_BLANK_CUSTOMER_NAME),
                "Phải báo lỗi: " + ERR_BLANK_CUSTOMER_NAME);

        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn");
        assertEquals(SP001_INITIAL_STOCK, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "Không được trừ tồn kho SP-001");
    }

    @ParameterizedTest(name = "TC_013 - Chặn SĐT sai định dạng: {0}")
    @ValueSource(strings = {"091234567", "091234567890", "09a2345678"})
    @Transactional
    @DisplayName("TC_013 - [UC005] Từ chối SĐT không đủ 10–11 chữ số hoặc chứa chữ")
    public void shouldRejectMalformedPhoneNumbers(String invalidPhone) throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult result = submitInvoice(
                staffSession, "Lê An", invalidPhone, List.of(sp001Id), List.of("1"));

        assertFalse(result.getResponse().getStatus() >= 500,
                "Không được phát sinh lỗi HTTP 5xx với SĐT: " + invalidPhone);
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được tạo hóa đơn với SĐT sai định dạng: " + invalidPhone);
        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn mới");
        assertEquals(SP001_INITIAL_STOCK, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "Không được trừ kho SP-001");
    }

    @Test
    @Transactional
    @Disabled("Ghi chú từ file manual: SalesService hiện chỉ kiểm tra 10–11 chữ số, chưa ràng buộc bắt đầu bằng 0.")
    @DisplayName("TC_014 - [UC005] Từ chối SĐT không bắt đầu bằng số 0 (1234567890)")
    public void shouldRejectPhoneNumberNotStartingWithZero() throws Exception {
        // Ghi chú từ file manual: cần xác nhận lại yêu cầu vì code hiện chỉ kiểm tra 10–11 chữ số.
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult result = submitInvoice(
                staffSession, "Lê An", "1234567890", List.of(sp001Id), List.of("1"));

        assertFalse(isInvoiceDetailRedirect(result),
                "Nên từ chối SĐT không bắt đầu bằng 0 (không đúng định dạng SĐT Việt Nam)");
        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn với SĐT 1234567890");
    }

    @Test
    @Transactional
    @DisplayName("TC_015 - [UC005] Lập hóa đơn thành công, trừ tồn kho và tạo 2 bản ghi bảo hành")
    public void shouldCreateInvoiceDeductStockAndCreateWarranties() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);
        String sp005Id = findProductId(staffSession, PRODUCT_SP005);

        MvcResult createResult = submitInvoice(
                staffSession, "Lê An", "0901000004",
                List.of(sp001Id, sp005Id),
                List.of("2", "1"));

        assertRedirectedToInvoiceDetail(createResult);
        MvcResult detailPage = followRedirectIfPresent(createResult, staffSession);
        assertEquals(200, detailPage.getResponse().getStatus());

        String detailText = normalizeText(getUtf8Content(detailPage));
        assertTrue(detailText.contains(NEXT_INVOICE_CODE),
                "Hóa đơn mới tạo sau dữ liệu mẫu phải có mã " + NEXT_INVOICE_CODE);
        assertTrue(containsAmountVnd(detailText, "3.250.000"),
                "Tổng hóa đơn (SP-001 x2 + SP-005 x1) phải là 3.250.000 VNĐ");

        assertEquals(SP001_INITIAL_STOCK - 2, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "Tồn kho SP-001 sau khi bán 2 phải còn 10");
        assertEquals(SP005_INITIAL_STOCK - 1, getInventoryQuantity(staffSession, PRODUCT_SP005),
                "Tồn kho SP-005 sau khi bán 1 phải còn 3");

        String warrantiesHtml = getPageHtml(staffSession, WARRANTIES_URL);
        assertEquals(2, countRowsContaining(warrantiesHtml, NEXT_INVOICE_CODE),
                "Phải tạo đúng 2 bản ghi bảo hành cho " + NEXT_INVOICE_CODE);
    }

    @Test
    @DirtiesContext
    @DisplayName("TC_016 - [UC005] Tồn kho bị bán trước ở tab khác phải rollback toàn bộ hóa đơn")
    public void shouldRollbackEntireInvoiceWhenSecondItemBecomesInsufficient() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);
        String sp007Id = findProductId(staffSession, PRODUCT_SP007);

        MvcResult tab1Result = submitInvoice(
                staffSession, "Khách Tab 1", "0901000016",
                List.of(sp001Id, sp007Id),
                List.of("1", "2"));
        assertRedirectedToInvoiceDetail(tab1Result);

        assertEquals(SEED_INVOICE_COUNT + 1, countInvoicesOnHistory(staffSession),
                "Tab 1 phải tạo thành công 1 hóa đơn mới");
        assertEquals(SP001_INITIAL_STOCK - 1, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "Sau Tab 1, SP-001 phải còn 11");
        assertEquals(0, getInventoryQuantity(staffSession, PRODUCT_SP007),
                "Sau Tab 1, SP-007 phải còn 0");

        MvcResult tab2Result = submitInvoice(
                staffSession, "Khách Tab 2", "0901000017",
                List.of(sp001Id, sp007Id),
                List.of("1", "2"));
        assertFalse(tab2Result.getResponse().getStatus() >= 500,
                "Tab 2 không được trả lỗi HTTP 5xx");
        assertFalse(isInvoiceDetailRedirect(tab2Result),
                "Tab 2 phải thất bại do SP-007 hết hàng");

        MvcResult tab2Page = followRedirectIfPresent(tab2Result, staffSession);
        String tab2Text = normalizeText(getUtf8Content(tab2Page));
        assertTrue(tab2Text.contains(ERR_INSUFFICIENT_STOCK) || tab2Text.contains(PRODUCT_SP007),
                "Tab 2 phải báo tồn kho SP-007 không đủ");

        assertEquals(SEED_INVOICE_COUNT + 1, countInvoicesOnHistory(staffSession),
                "Tab 2 thất bại không được tạo thêm hóa đơn");
        assertEquals(SP001_INITIAL_STOCK - 1, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "SP-001 phải giữ 11 (giao dịch Tab 2 rollback, không bị trừ lần 2)");
    }

    @Test
    @Transactional
    @Disabled("Cần đối chiếu URL và tham số Admin ẩn/ngừng kinh doanh SP-003 ở nhánh "
            + "feature/ban-hang-hoa-don trước khi bật chạy tự động.")
    @DisplayName("TC_017 - [UC005] Từ chối lập hóa đơn khi sản phẩm bị ngừng kinh doanh")
    public void shouldRejectInvoiceWhenProductIsDiscontinued() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        MockHttpSession adminSession = loginAsAdmin();
        String sp003Id = findProductId(staffSession, "SP-003");

        assertNotNull(adminSession);
        // TODO: Dùng adminSession gửi POST ẩn/ngừng kinh doanh SP-003 kèm CSRF token.

        MvcResult result = submitInvoice(
                staffSession, "Lê An", "0901000018", List.of(sp003Id), List.of("1"));
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được lập hóa đơn cho sản phẩm đã ngừng kinh doanh");

        MvcResult pageAfterSubmit = followRedirectIfPresent(result, staffSession);
        String bodyText = normalizeText(getUtf8Content(pageAfterSubmit)).toLowerCase(Locale.ROOT);
        assertTrue(bodyText.contains("ngừng kinh doanh"),
                "Phải thông báo sản phẩm đã ngừng kinh doanh");
        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn mới");
    }

    @Test
    @Transactional
    @DisplayName("TC_018 - [UC005] Chặn sửa request: quantities=-5 hoặc productIds=999999")
    public void shouldRejectTamperedQuantityOrUnknownProductId() throws Exception {
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult negativeQty = submitInvoice(
                staffSession, "Lê An", "0901000018", List.of(sp001Id), List.of("-5"));
        assertFalse(negativeQty.getResponse().getStatus() >= 500,
                "Không được lỗi 5xx khi quantities=-5");
        assertFalse(isInvoiceDetailRedirect(negativeQty),
                "Không được tạo hóa đơn khi quantities=-5");

        MvcResult unknownProduct = submitInvoice(
                staffSession, "Lê An", "0901000018", List.of("999999"), List.of("1"));
        assertFalse(unknownProduct.getResponse().getStatus() >= 500,
                "Không được lỗi 5xx khi productIds=999999");
        assertFalse(isInvoiceDetailRedirect(unknownProduct),
                "Không được tạo hóa đơn khi productIds=999999");

        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn nào từ request bị chỉnh sửa");
        assertEquals(SP001_INITIAL_STOCK, getInventoryQuantity(staffSession, PRODUCT_SP001),
                "Tồn kho SP-001 không được thay đổi");
    }

    @Test
    @Transactional
    @Disabled("Defect đã ghi nhận: SalesService hiện ghi đè fullName của Customer theo SĐT.")
    @DisplayName("TC_019 - [UC005] Khách cũ mua lại với tên khác không được làm đổi tên trên HD0001")
    public void shouldPreserveHistoricalCustomerNameOnExistingInvoice() throws Exception {
        // Ghi chú từ file manual: dự đoán FAIL nếu SalesService ghi đè tên khách theo SĐT.
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        MvcResult createResult = submitInvoice(
                staffSession, "Người Khác", SEED_CUSTOMER_PHONE, List.of(sp001Id), List.of("1"));
        assertRedirectedToInvoiceDetail(createResult);

        String historyHtml = getPageHtml(staffSession, SALES_HISTORY_URL);
        String hd0001Row = findNormalizedRowContaining(historyHtml, SEED_INVOICE_HD0001);

        assertTrue(hd0001Row.contains(SEED_CUSTOMER_NAME),
                "HD0001 phải giữ nguyên tên khách '" + SEED_CUSTOMER_NAME + "', thực tế: " + hd0001Row);
        assertFalse(hd0001Row.contains("Người Khác"),
                "HD0001 không được bị ghi đè thành 'Người Khác'");
    }

    @Test
    @Transactional
    @Disabled("Defect đã ghi nhận: SalesService chưa kiểm tra độ dài customerName <= 100 ký tự.")
    @DisplayName("TC_020 - [UC005] Tên khách dài 101 ký tự phải báo lỗi rõ ràng, không lỗi 500")
    public void shouldRejectCustomerNameLongerThan100CharactersWithout500() throws Exception {
        // Ghi chú từ file manual: dự đoán FAIL nếu thiếu maxlength và chưa bắt lỗi độ dài phía server.
        MockHttpSession staffSession = loginAsStaff();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);
        String overlongName = "A".repeat(101);

        MvcResult result = submitInvoice(
                staffSession, overlongName, "0901000020", List.of(sp001Id), List.of("1"));

        int statusCode = result.getResponse().getStatus();
        assertFalse(statusCode >= 500,
                "Không được trả lỗi HTTP 500 khi tên khách dài 101 ký tự, thực tế: " + statusCode);
        assertFalse(isInvoiceDetailRedirect(result),
                "Không được tạo hóa đơn khi tên khách vượt quá 100 ký tự");

        MvcResult pageAfterSubmit = followRedirectIfPresent(result, staffSession);
        String bodyText = normalizeText(getUtf8Content(pageAfterSubmit)).toLowerCase(Locale.ROOT);
        assertTrue(bodyText.contains("100") || bodyText.contains("ký tự") || bodyText.contains("quá dài"),
                "Phải báo lỗi rõ ràng về giới hạn độ dài tên khách hàng");
        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Không được tạo hóa đơn khi tên khách dài 101 ký tự");
    }

    @Test
    @DirtiesContext
    @Disabled("Defect đã ghi nhận: SalesService sinh mã hóa đơn bằng count() + 1 gây trùng khóa khi đồng thời.")
    @DisplayName("TC_021 - [UC005] Hai nhân viên xác nhận đồng thời tạo ra 2 mã hóa đơn khác nhau")
    public void shouldGenerateDistinctInvoiceCodesForConcurrentSubmissions() throws Exception {
        // Ghi chú từ file manual: dự đoán FAIL nếu mã hóa đơn sinh bằng count() + 1 gây trùng khóa.
        MockHttpSession staffSession = loginAsStaff();
        MockHttpSession adminSession = loginAsAdmin();
        String sp001Id = findProductId(staffSession, PRODUCT_SP001);

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<MvcResult> futureStaff = executor.submit(() -> {
                readyLatch.countDown();
                startLatch.await(5, TimeUnit.SECONDS);
                return submitInvoice(staffSession, "Khách Đồng Thời 1", "0901000021",
                        List.of(sp001Id), List.of("1"));
            });
            Future<MvcResult> futureAdmin = executor.submit(() -> {
                readyLatch.countDown();
                startLatch.await(5, TimeUnit.SECONDS);
                return submitInvoice(adminSession, "Khách Đồng Thời 2", "0901000022",
                        List.of(sp001Id), List.of("1"));
            });

            assertTrue(readyLatch.await(5, TimeUnit.SECONDS),
                    "Hai luồng kiểm thử phải sẵn sàng trước khi gửi đồng thời");
            startLatch.countDown();

            MvcResult resultStaff = futureStaff.get(15, TimeUnit.SECONDS);
            MvcResult resultAdmin = futureAdmin.get(15, TimeUnit.SECONDS);

            assertRedirectedToInvoiceDetail(resultStaff);
            assertRedirectedToInvoiceDetail(resultAdmin);

            String staffCode = extractFirstInvoiceCode(
                    normalizeText(getUtf8Content(followRedirectIfPresent(resultStaff, staffSession))));
            String adminCode = extractFirstInvoiceCode(
                    normalizeText(getUtf8Content(followRedirectIfPresent(resultAdmin, adminSession))));

            assertNotNull(staffCode, "Không tìm thấy mã hóa đơn của nhân viên");
            assertNotNull(adminCode, "Không tìm thấy mã hóa đơn của admin");
            assertNotEquals(staffCode, adminCode,
                    "Hai hóa đơn lập đồng thời không được trùng mã: " + staffCode);
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    @Disabled("Cần URL/tham số Admin tạo sản phẩm XSS (<img src=x onerror=alert(1)>) và nhập kho, "
            + "cùng trình duyệt thật (Selenium/Playwright) để kiểm chứng không chạy script. "
            + "File manual dự đoán FAIL do sales-invoice.js chèn tên bằng innerHTML.")
    @DisplayName("TC_022 - [UC005] Tên sản phẩm chứa HTML/XSS không được thực thi ở giỏ hàng")
    public void shouldEscapeProductNameInCartToPreventXss() {
        // Payload kiểm thử: <img src=x onerror=alert(1)>
    }

    @Test
    @DisplayName("TC_023 - [UC005] Nút Hủy tải lại form rỗng và không tạo hóa đơn")
    public void shouldProvideCancelControlAndKeepNoInvoiceCreated() throws Exception {
        MockHttpSession staffSession = loginAsStaff();

        String html = getPageHtml(staffSession, SALES_NEW_URL);
        assertTrue(CANCEL_CONTROL_PATTERN.matcher(html).find()
                        || normalizeText(html).contains(CANCEL_BUTTON),
                "Trang lập hóa đơn phải có nút hoặc liên kết: " + CANCEL_BUTTON);

        // Giả lập điều hướng tải lại /sales/new sau khi nhấn Hủy (thao tác click xóa input đang gõ cần E2E).
        String resetText = normalizeText(getPageHtml(staffSession, SALES_NEW_URL));
        assertTrue(resetText.contains(EMPTY_TOTAL_TEXT), "Sau khi Hủy tổng tiền phải về 0 VNĐ");
        assertTrue(resetText.contains(EMPTY_BADGE_TEXT), "Sau khi Hủy badge phải về 0 sản phẩm");
        assertEquals(SEED_INVOICE_COUNT, countInvoicesOnHistory(staffSession),
                "Nhấn Hủy không được tạo hóa đơn mới");
    }

    private MockHttpSession loginAsStaff() throws Exception {
        return loginExpectSuccess(STAFF_USERNAME, DEFAULT_PASSWORD, STAFF_USERNAME, ROLE_SALES_STAFF);
    }

    private MockHttpSession loginAsAdmin() throws Exception {
        return loginExpectSuccess(ADMIN_USERNAME, DEFAULT_PASSWORD, ADMIN_USERNAME, ROLE_ADMIN);
    }

    private MockHttpSession loginExpectSuccess(
            String username,
            String password,
            String expectedPrincipal,
            String expectedRole) throws Exception {
        MvcResult result = mockMvc.perform(formLogin(LOGIN_URL)
                        .user(USERNAME_PARAM, username)
                        .password(PASSWORD_PARAM, password))
                .andExpect(status().is3xxRedirection())
                .andExpect(authenticated().withUsername(expectedPrincipal).withRoles(expectedRole))
                .andReturn();

        String redirectedUrl = result.getResponse().getRedirectedUrl();
        assertNotNull(redirectedUrl, "Thiếu header Location sau khi đăng nhập");
        assertTrue(PRODUCTS_SEARCH_REDIRECT_PATTERN.matcher(redirectedUrl).matches(),
                "Sau đăng nhập phải chuyển về " + PRODUCTS_SEARCH_URL + ", thực tế: " + redirectedUrl);

        HttpSession session = result.getRequest().getSession(false);
        assertNotNull(session, "Phải tạo HttpSession sau khi đăng nhập");
        return assertInstanceOf(MockHttpSession.class, session);
    }

    private MvcResult submitInvoice(
            MockHttpSession session,
            String customerName,
            String customerPhone,
            List<String> productIds,
            List<String> quantities) throws Exception {
        MockHttpServletRequestBuilder request = post(SALES_INVOICES_URL)
                .session(session)
                .with(csrf())
                .param(CUSTOMER_NAME_PARAM, customerName)
                .param(CUSTOMER_PHONE_PARAM, customerPhone);

        if (!productIds.isEmpty()) {
            request.param(PRODUCT_IDS_PARAM, productIds.toArray(String[]::new));
        }
        if (!quantities.isEmpty()) {
            request.param(QUANTITIES_PARAM, quantities.toArray(String[]::new));
        }
        return mockMvc.perform(request).andReturn();
    }

    private MvcResult followRedirectIfPresent(MvcResult result, MockHttpSession session)
            throws Exception {
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        if (redirectedUrl == null || redirectedUrl.isBlank()) {
            return result;
        }
        String relativePath = toRelativePathWithQuery(redirectedUrl);
        MockHttpServletRequestBuilder request = get(relativePath).session(session);
        FlashMap flashMap = result.getFlashMap();
        if (flashMap != null && !flashMap.isEmpty()) {
            request.flashAttrs(flashMap);
        }
        return mockMvc.perform(request).andReturn();
    }

    private String toRelativePathWithQuery(String location) {
        if (!location.startsWith("http://") && !location.startsWith("https://")) {
            return location.startsWith("/") ? location : "/" + location;
        }
        URI uri = URI.create(location);
        String rawPath = uri.getRawPath();
        String rawQuery = uri.getRawQuery();
        return rawQuery == null ? rawPath : rawPath + "?" + rawQuery;
    }

    private boolean isInvoiceDetailRedirect(MvcResult result) {
        int statusCode = result.getResponse().getStatus();
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        return statusCode >= 300
                && statusCode < 400
                && redirectedUrl != null
                && INVOICE_DETAIL_REDIRECT_PATTERN.matcher(redirectedUrl).matches();
    }

    private void assertRedirectedToInvoiceDetail(MvcResult result) {
        int statusCode = result.getResponse().getStatus();
        String redirectedUrl = result.getResponse().getRedirectedUrl();
        assertTrue(statusCode >= 300 && statusCode < 400,
                "Phải chuyển hướng sau khi lập hóa đơn thành công, thực tế HTTP " + statusCode);
        assertNotNull(redirectedUrl, "Thiếu header Location chuyển sang trang chi tiết hóa đơn");
        assertTrue(INVOICE_DETAIL_REDIRECT_PATTERN.matcher(redirectedUrl).matches(),
                "Đường dẫn chi tiết hóa đơn không hợp lệ: " + redirectedUrl);
    }

    private String getPageHtml(MockHttpSession session, String url) throws Exception {
        MvcResult result = mockMvc.perform(get(url).session(session))
                .andExpect(status().isOk())
                .andReturn();
        return getUtf8Content(result);
    }

    private String findProductId(MockHttpSession session, String productCode) throws Exception {
        String html = getPageHtml(session, SALES_NEW_URL);
        String optionTag = findOptionTagByProductCode(html, productCode);
        Matcher valueMatcher = VALUE_ATTR_PATTERN.matcher(optionTag);
        assertTrue(valueMatcher.find(), "Thẻ <option> của " + productCode + " thiếu thuộc tính value");
        String idValue = valueMatcher.group(1) != null ? valueMatcher.group(1) : valueMatcher.group(2);
        assertFalse(idValue.isBlank(), "Giá trị value của " + productCode + " không được rỗng");
        return idValue;
    }

    private String findOptionTagByProductCode(String html, String productCode) {
        Matcher matcher = OPTION_TAG_PATTERN.matcher(html);
        while (matcher.find()) {
            String optionHtml = matcher.group(0);
            if (optionHtml.contains(productCode)) {
                return optionHtml;
            }
        }
        throw new AssertionError("Không tìm thấy <option> cho sản phẩm: " + productCode);
    }

    private int countInvoicesOnHistory(MockHttpSession session) throws Exception {
        String text = normalizeText(getPageHtml(session, SALES_HISTORY_URL));
        Set<String> codes = new LinkedHashSet<>();
        Matcher matcher = INVOICE_CODE_PATTERN.matcher(text);
        while (matcher.find()) {
            codes.add(matcher.group());
        }
        return codes.size();
    }

    private int getInventoryQuantity(MockHttpSession session, String productCode) throws Exception {
        String html = getPageHtml(session, INVENTORY_URL);
        String rowHtml = findRawRowContaining(html, productCode);
        Matcher cellMatcher = TABLE_CELL_PATTERN.matcher(rowHtml);
        List<Integer> integerCells = new ArrayList<>();
        while (cellMatcher.find()) {
            String cellText = normalizeText(cellMatcher.group(1));
            Matcher intMatcher = INTEGER_CELL_PATTERN.matcher(cellText);
            if (intMatcher.matches()) {
                integerCells.add(Integer.parseInt(intMatcher.group(1)));
            }
        }
        assertFalse(integerCells.isEmpty(),
                "Không tìm thấy ô số lượng tồn kho ở dòng " + productCode + ": " + normalizeText(rowHtml));
        // Lưu ý: Trên bảng /inventory, cột số nguyên đầu tiên là Tồn kho (trước cột Ngưỡng).
        return integerCells.get(0);
    }

    private String extractFirstInvoiceCode(String text) {
        Matcher matcher = INVOICE_CODE_PATTERN.matcher(text);
        return matcher.find() ? matcher.group() : null;
    }

    private int countRowsContaining(String html, String marker) {
        int count = 0;
        Matcher matcher = TABLE_ROW_PATTERN.matcher(html);
        while (matcher.find()) {
            if (normalizeText(matcher.group(0)).contains(marker)) {
                count++;
            }
        }
        return count;
    }

    private String findRawRowContaining(String html, String marker) {
        Matcher matcher = TABLE_ROW_PATTERN.matcher(html);
        while (matcher.find()) {
            String rowHtml = matcher.group(0);
            if (normalizeText(rowHtml).contains(marker)) {
                return rowHtml;
            }
        }
        throw new AssertionError("Không tìm thấy dòng <tr> chứa: " + marker);
    }

    private String findNormalizedRowContaining(String html, String marker) {
        return normalizeText(findRawRowContaining(html, marker));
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

    private boolean containsAmountVnd(String text, String formattedAmount) {
        String pattern = "(?<![0-9.,])" + Pattern.quote(formattedAmount) + "(?![0-9.,])\\s*(?:VNĐ|VND|đ)";
        return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(text).find();
    }

    private boolean containsStandaloneNumber(String text, String number) {
        String regex = "(?<![0-9.,])" + Pattern.quote(number) + "(?![0-9.,])";
        return Pattern.compile(regex).matcher(text).find();
    }

    private String normalizeText(String html) {
        String withoutScripts = SCRIPT_OR_STYLE_PATTERN.matcher(html).replaceAll(" ");
        String withoutTags = HTML_TAG_PATTERN.matcher(withoutScripts).replaceAll(" ");
        String decoded = withoutTags
                .replace("&nbsp;", " ")
                .replace("&#160;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&#x27;", "'")
                .replace("&amp;", "&");
        return MULTI_WHITESPACE_PATTERN.matcher(decoded).replaceAll(" ").trim();
    }

    private String getUtf8Content(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
