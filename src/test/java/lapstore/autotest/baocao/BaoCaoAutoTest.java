package lapstore.autotest.baocao;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lapstore.entity.Customer;
import lapstore.entity.InventoryItem;
import lapstore.entity.Invoice;
import lapstore.entity.Product;
import lapstore.entity.UserAccount;
import lapstore.repository.CustomerRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử tự động chức năng Báo cáo - Thống kê (UC008),
 * ánh xạ từ sheet "Báo cáo - Thống kê" trong Lapstore_Manual_Test_Cases.xlsx.
 *
 * <p>Chạy bằng Maven profile autotest: {@code mvn test -Pautotest}</p>
 */
@Tag("autotest")
@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
public class BaoCaoAutoTest {

    private static final String LOGIN_URL = "/login";
    private static final String PRODUCTS_SEARCH_URL = "/products/search";
    private static final String REPORTS_URL = "/admin/reports";
    private static final String INVENTORY_REPORT_URL = "/admin/reports?type=inventory";

    private static final String USERNAME_PARAM = "username";
    private static final String PASSWORD_PARAM = "password";
    private static final String FROM_DATE_PARAM = "fromDate";
    private static final String TO_DATE_PARAM = "toDate";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_SALES_STAFF = "SALES_STAFF";

    private static final String ADMIN_USERNAME = "admin.nam";
    private static final String STAFF_USERNAME = "nv.minhanh";
    private static final String DEFAULT_PASSWORD = "123456";

    private static final String REVENUE_TAB_LABEL = "Doanh thu & Bán chạy";
    private static final String INVENTORY_TAB_LABEL = "Hàng tồn kho hiện tại";
    private static final String TOP_PRODUCTS_HEADING = "Sản phẩm bán chạy";
    private static final String TOP_BRANDS_HEADING = "Bán chạy theo hãng";
    private static final String REPORT_MENU_LABEL = "Thống kê";

    private static final String EMPTY_SALES_MESSAGE =
            "Chưa có dữ liệu bán hàng trong khoảng thời gian này.";
    private static final String INVALID_DATE_RANGE_MESSAGE =
            "Ngày bắt đầu không được sau ngày kết thúc.";
    private static final String LOW_STOCK_LABEL = "Sắp hết hàng";
    private static final String IN_STOCK_LABEL = "Đủ hàng";

    private static final List<String> INVENTORY_COLUMNS = List.of(
            "Mã SP", "Tên", "Loại", "Hãng", "Tồn kho", "Ngưỡng", "Trạng thái");
    private static final List<String> SEEDED_PRODUCT_CODES = List.of(
            "SP-001", "SP-002", "SP-003", "SP-004", "SP-005", "SP-006", "SP-007", "SP-008");
    private static final List<String> LOW_STOCK_PRODUCT_CODES = List.of(
            "SP-002", "SP-005", "SP-007");
    private static final List<String> SUFFICIENT_STOCK_PRODUCT_CODES = List.of(
            "SP-001", "SP-003", "SP-004", "SP-006", "SP-008");

    private static final Pattern LOGIN_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/login(?:\\?.*)?$");
    private static final Pattern PRODUCTS_SEARCH_REDIRECT_PATTERN =
            Pattern.compile("^(?:https?://[^/]+)?/products/search(?:\\?.*)?$");

    private static final Pattern INPUT_TAG_PATTERN =
            Pattern.compile("<input(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern REQUIRED_ATTR_PATTERN =
            Pattern.compile("(?:^|\\s)required(?:\\s*=|(?=[\\s/>])|$)",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern VALUE_ATTR_PATTERN =
            Pattern.compile("(?<![a-zA-Z0-9_-])value\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')",
                    Pattern.CASE_INSENSITIVE);
    private static final Pattern TABLE_ROW_PATTERN =
            Pattern.compile("<tr(?![a-zA-Z0-9_-])(?:\"[^\"]*\"|'[^']*'|[^'\">])*>(.*?)</tr>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern SCRIPT_OR_STYLE_PATTERN =
            Pattern.compile("<(script|style)(?![a-zA-Z0-9_-])[^>]*>.*?</\\1>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");
    private static final Pattern MULTI_WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern PROGRESS_WIDTH_50_PATTERN = Pattern.compile(
            "(?:width\\s*:\\s*50(?:\\.0+)?\\s*%|aria-valuenow\\s*=\\s*[\"']50(?:\\.0+)?[\"'])",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern RED_WARNING_STYLE_PATTERN = Pattern.compile(
            "(?:text-danger|bg-danger|border-danger|table-danger|badge-danger|text-red|badge-red"
                    + "|color\\s*:\\s*(?:red|#dc3545|#d9534f|#c82333))",
            Pattern.CASE_INSENSITIVE);

    private final MockMvc mockMvc;
    private final ProductRepository productRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final UserAccountRepository userAccountRepository;

    public BaoCaoAutoTest(
            MockMvc mockMvc,
            ProductRepository productRepository,
            InventoryItemRepository inventoryItemRepository,
            InvoiceRepository invoiceRepository,
            CustomerRepository customerRepository,
            UserAccountRepository userAccountRepository) {
        this.mockMvc = mockMvc;
        this.productRepository = productRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.userAccountRepository = userAccountRepository;
    }

    @Test
    @DisplayName("TC_001 - [UC008] Mở trang thống kê mặc định (tab Doanh thu & Bán chạy, 30 ngày gần nhất)")
    public void shouldOpenDefaultReportPageWithLast30DaysRange() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        MvcResult result = mockMvc.perform(get(REPORTS_URL).session(adminSession))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(result);
        String text = normalizeText(html);

        assertTrue(text.contains(REVENUE_TAB_LABEL),
                "Thiếu tab mặc định: " + REVENUE_TAB_LABEL);

        LocalDate today = LocalDate.now();
        LocalDate expectedFromDate = today.minusDays(30);

        assertEquals(expectedFromDate.toString(), extractInputValue(html, FROM_DATE_PARAM),
                "Giá trị mặc định fromDate phải là hôm nay - 30 ngày");
        assertEquals(today.toString(), extractInputValue(html, TO_DATE_PARAM),
                "Giá trị mặc định toDate phải là hôm nay");
    }

    @Test
    @DisplayName("TC_002 - [UC008] Kiểm tra 3 chỉ số tổng hợp mặc định (HD0001–HD0003)")
    public void shouldDisplayDefaultSummaryMetrics() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String text = getReportText(adminSession, REPORTS_URL);

        assertTrue(containsAmountVnd(text, "5.400.000"),
                "Tổng doanh thu mặc định phải là 5.400.000 VNĐ");
        assertTrue(containsMetric(text, "3", "hóa đơn"),
                "Số hóa đơn mặc định phải là 3");
        assertTrue(containsMetric(text, "4", "sản phẩm"),
                "Số sản phẩm đã bán mặc định phải là 4");
    }

    @Test
    @DisplayName("TC_003 - [UC008] Thứ tự sản phẩm bán chạy theo số lượng rồi doanh thu")
    public void shouldOrderTopProductsByQuantityThenRevenue() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String html = getReportHtml(adminSession, REPORTS_URL);
        String sectionHtml = extractSectionBetween(html, TOP_PRODUCTS_HEADING, TOP_BRANDS_HEADING);
        String sectionText = normalizeText(sectionHtml);

        assertInOrder(sectionText, List.of("SP-001", "SP-008", "SP-005"),
                "Bảng Sản phẩm bán chạy phải sắp theo thứ tự SP-001, SP-008, SP-005");

        String sp001Row = findNormalizedRowContaining(sectionHtml, "SP-001");
        String sp008Row = findNormalizedRowContaining(sectionHtml, "SP-008");
        String sp005Row = findNormalizedRowContaining(sectionHtml, "SP-005");

        assertTrue(containsStandaloneNumber(sp001Row, "2"),
                "SP-001 phải có số lượng bán là 2");
        assertTrue(containsStandaloneNumber(sp008Row, "1") && sp008Row.contains("2.150.000"),
                "SP-008 phải có số lượng 1 và doanh thu 2.150.000");
        assertTrue(containsStandaloneNumber(sp005Row, "1") && sp005Row.contains("1.350.000"),
                "SP-005 phải có số lượng 1 và doanh thu 1.350.000");
    }

    @Test
    @DisplayName("TC_004 - [UC008] Thống kê bán chạy theo hãng")
    public void shouldDisplayTopBrandsStatistics() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String html = getReportHtml(adminSession, REPORTS_URL);
        String sectionHtml = extractSectionAfter(html, TOP_BRANDS_HEADING);
        String sectionText = normalizeText(sectionHtml);

        assertInOrder(sectionText, List.of("Kingston", "Keychron", "Samsung"),
                "Bảng Bán chạy theo hãng phải sắp theo Kingston, Keychron, Samsung");

        String kingstonRow = findNormalizedRowContaining(sectionHtml, "Kingston");
        String keychronRow = findNormalizedRowContaining(sectionHtml, "Keychron");
        String samsungRow = findNormalizedRowContaining(sectionHtml, "Samsung");

        assertTrue(containsStandaloneNumber(kingstonRow, "2") && kingstonRow.contains("1.900.000"),
                "Kingston phải có số lượng 2 và doanh thu 1.900.000");
        assertTrue(containsStandaloneNumber(keychronRow, "1") && keychronRow.contains("2.150.000"),
                "Keychron phải có số lượng 1 và doanh thu 2.150.000");
        assertTrue(containsStandaloneNumber(samsungRow, "1") && samsungRow.contains("1.350.000"),
                "Samsung phải có số lượng 1 và doanh thu 1.350.000");
    }

    @Test
    @DisplayName("TC_005 - [UC008] Lọc khoảng 3 năm bao gồm cả hóa đơn cũ (HD0001–HD0005)")
    public void shouldIncludeHistoricalInvoicesForThreeYearRange() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();
        LocalDate today = LocalDate.now();
        LocalDate threeYearsAgo = today.minusYears(3);

        MvcResult result = mockMvc.perform(get(REPORTS_URL)
                        .session(adminSession)
                        .param(FROM_DATE_PARAM, threeYearsAgo.toString())
                        .param(TO_DATE_PARAM, today.toString()))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(result);
        String text = normalizeText(html);

        assertTrue(containsAmountVnd(text, "8.340.000"),
                "Tổng doanh thu 3 năm phải là 8.340.000 VNĐ");
        assertTrue(containsMetric(text, "5", "hóa đơn"),
                "Số hóa đơn 3 năm phải là 5");
        assertTrue(containsMetric(text, "6", "sản phẩm"),
                "Số sản phẩm đã bán 3 năm phải là 6");

        String topProductsHtml = extractSectionBetween(html, TOP_PRODUCTS_HEADING, TOP_BRANDS_HEADING);
        String topProductsText = normalizeText(topProductsHtml);
        assertInOrder(topProductsText, List.of("SP-008", "SP-001"),
                "Trong 3 năm, SP-008 phải đứng đầu bảng Sản phẩm bán chạy");

        String sp008Row = findNormalizedRowContaining(topProductsHtml, "SP-008");
        assertTrue(containsStandaloneNumber(sp008Row, "2") && sp008Row.contains("4.300.000"),
                "SP-008 trong 3 năm phải có số lượng 2 và doanh thu 4.300.000");
    }

    @Test
    @DisplayName("TC_006 - [UC008] Lọc đúng một ngày (hôm nay - 1, chỉ tính HD0003)")
    public void shouldFilterSingleDayInclusively() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();
        LocalDate yesterday = LocalDate.now().minusDays(1);

        MvcResult result = mockMvc.perform(get(REPORTS_URL)
                        .session(adminSession)
                        .param(FROM_DATE_PARAM, yesterday.toString())
                        .param(TO_DATE_PARAM, yesterday.toString()))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(result);
        String text = normalizeText(html);

        assertTrue(containsAmountVnd(text, "2.150.000"),
                "Lọc ngày hôm qua chỉ tính HD0003: doanh thu 2.150.000 VNĐ");
        assertTrue(containsMetric(text, "1", "hóa đơn"),
                "Lọc ngày hôm qua phải có đúng 1 hóa đơn");
        assertTrue(containsMetric(text, "1", "sản phẩm"),
                "Lọc ngày hôm qua phải có đúng 1 sản phẩm đã bán");

        String topProductsText = normalizeText(
                extractSectionBetween(html, TOP_PRODUCTS_HEADING, TOP_BRANDS_HEADING));
        assertTrue(topProductsText.contains("SP-008"),
                "Lọc ngày hôm qua phải hiển thị SP-008 (HD0003)");
        assertFalse(topProductsText.contains("SP-001") || topProductsText.contains("SP-005"),
                "Lọc ngày hôm qua không được tính SP-001 hoặc SP-005");
    }

    @Test
    @DisplayName("TC_007 - [UC008] Khoảng thời gian không có hóa đơn (01/01/2000 → 31/01/2000)")
    public void shouldShowZerosAndEmptyMessageWhenNoInvoicesExist() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        MvcResult result = mockMvc.perform(get(REPORTS_URL)
                        .session(adminSession)
                        .param(FROM_DATE_PARAM, "2000-01-01")
                        .param(TO_DATE_PARAM, "2000-01-31"))
                .andExpect(status().isOk())
                .andReturn();

        String text = normalizeText(getUtf8Content(result));

        assertTrue(text.contains(EMPTY_SALES_MESSAGE),
                "Phải hiển thị thông báo rỗng: " + EMPTY_SALES_MESSAGE);
        assertTrue(containsAmountVnd(text, "0"),
                "Tổng doanh thu phải bằng 0 VNĐ");
        assertTrue(containsMetric(text, "0", "hóa đơn"),
                "Số hóa đơn phải bằng 0");
        assertTrue(containsMetric(text, "0", "sản phẩm"),
                "Số sản phẩm đã bán phải bằng 0");
    }

    @Test
    @DisplayName("TC_008 - [UC008] Báo lỗi khi Từ ngày sau Đến ngày và không hiển thị số liệu")
    public void shouldRejectWhenFromDateIsAfterToDate() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();
        LocalDate today = LocalDate.now();
        LocalDate fiveDaysAgo = today.minusDays(5);

        MvcResult result = mockMvc.perform(get(REPORTS_URL)
                        .session(adminSession)
                        .param(FROM_DATE_PARAM, today.toString())
                        .param(TO_DATE_PARAM, fiveDaysAgo.toString()))
                .andExpect(status().isOk())
                .andReturn();

        String text = normalizeText(getUtf8Content(result));

        assertTrue(text.contains(INVALID_DATE_RANGE_MESSAGE),
                "Phải báo lỗi: " + INVALID_DATE_RANGE_MESSAGE);
        assertFalse(text.contains("5.400.000") || text.contains("SP-001"),
                "Không được hiển thị số liệu thống kê khi khoảng ngày không hợp lệ");
    }

    @Test
    @DisplayName("TC_009 - [UC008] Form lọc có thuộc tính required cho ô ngày")
    public void shouldRequireDateInputsOnFilterForm() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String html = getReportHtml(adminSession, REPORTS_URL);

        assertTrue(hasRequiredAttribute(html, FROM_DATE_PARAM),
                "Ô fromDate cần thuộc tính required ở phía trình duyệt");
        assertTrue(hasRequiredAttribute(html, TO_DATE_PARAM),
                "Ô toDate cần thuộc tính required ở phía trình duyệt");
    }

    @Test
    @DisplayName("TC_010 - [UC008] URL chỉ có toDate tự lấy fromDate = toDate - 30 ngày")
    public void shouldDefaultFromDateToThirtyDaysBeforeToDate() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        MvcResult result = mockMvc.perform(get(REPORTS_URL)
                        .session(adminSession)
                        .param(TO_DATE_PARAM, "2026-06-30"))
                .andExpect(status().isOk())
                .andReturn();

        String html = getUtf8Content(result);

        assertEquals("2026-05-31", extractInputValue(html, FROM_DATE_PARAM),
                "Khi chỉ truyền toDate=2026-06-30, fromDate phải tự lấy 2026-05-31");
        assertEquals("2026-06-30", extractInputValue(html, TO_DATE_PARAM),
                "Giá trị toDate phải giữ nguyên 2026-06-30");
    }

    @Test
    @DisplayName("TC_011 - [UC008] URL có ngày sai định dạng trả lỗi 400 và không lộ stacktrace")
    public void shouldReturnBadRequestWithoutStacktraceForInvalidDateFormat() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        MvcResult result = mockMvc.perform(get(REPORTS_URL)
                        .session(adminSession)
                        .param(FROM_DATE_PARAM, "abc"))
                .andExpect(status().isBadRequest())
                .andReturn();

        String body = getUtf8Content(result);
        assertFalse(body.contains("at lapstore.")
                        || body.contains("at org.springframework.")
                        || body.contains("MethodArgumentTypeMismatchException")
                        || body.contains("DateTimeParseException"),
                "Phản hồi lỗi 400 không được lộ stacktrace nội bộ");
    }

    @Test
    @Transactional
    @DisplayName("TC_012 - [UC008] Hóa đơn mới được cộng ngay vào báo cáo")
    public void shouldReflectNewInvoiceImmediatelyInReport() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        sellProduct("SP-001", 1, "HD-TEST-012", "Lê An", "0901000001");

        String text = getReportText(adminSession, REPORTS_URL);
        assertTrue(containsAmountVnd(text, "6.350.000"),
                "Tổng doanh thu sau khi bán thêm SP-001 x1 phải là 6.350.000 VNĐ");
        assertTrue(containsMetric(text, "4", "hóa đơn"),
                "Số hóa đơn phải tăng lên 4");
        assertTrue(containsMetric(text, "5", "sản phẩm"),
                "Số sản phẩm đã bán phải tăng lên 5");
    }

    @Test
    @Transactional
    @DisplayName("TC_013 - [UC008] Đổi giá bán sản phẩm không làm thay đổi doanh thu cũ")
    public void shouldPreserveHistoricalRevenueWhenProductPriceChanges() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        Product sp001 = productRepository.findByCodeIgnoreCase("SP-001")
                .orElseThrow(() -> new AssertionError("Không tìm thấy sản phẩm SP-001"));
        sp001.setSellingPrice(new BigDecimal("1000000"));
        productRepository.saveAndFlush(sp001);

        String text = getReportText(adminSession, REPORTS_URL);
        assertTrue(containsAmountVnd(text, "5.400.000"),
                "Doanh thu hóa đơn cũ phải giữ nguyên 5.400.000 VNĐ");
    }

    @Test
    @DisplayName("TC_014 - [UC008] Tab Hàng tồn kho hiện tại hiển thị 8 sản phẩm đủ cột theo mã")
    public void shouldDisplayInventoryTabWithEightSortedProductsAndColumns() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String html = getReportHtml(adminSession, INVENTORY_REPORT_URL);
        String text = normalizeText(html);

        assertTrue(text.contains(INVENTORY_TAB_LABEL),
                "Thiếu tab: " + INVENTORY_TAB_LABEL);
        for (String column : INVENTORY_COLUMNS) {
            assertTrue(text.contains(column),
                    "Bảng tồn kho thiếu cột: " + column);
        }
        assertInOrder(text, SEEDED_PRODUCT_CODES,
                "Tab tồn kho phải hiển thị 8 sản phẩm SP-001..SP-008 theo thứ tự mã tăng dần");
    }

    @Test
    @DisplayName("TC_015 - [UC008] Cảnh báo Sắp hết hàng (tồn < ngưỡng) đúng sản phẩm và màu đỏ")
    public void shouldHighlightLowStockItemsCorrectly() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String html = getReportHtml(adminSession, INVENTORY_REPORT_URL);

        for (String code : LOW_STOCK_PRODUCT_CODES) {
            String rowHtml = findRawRowContaining(html, code);
            String rowText = normalizeText(rowHtml);
            assertTrue(rowText.contains(LOW_STOCK_LABEL),
                    code + " phải hiển thị trạng thái: " + LOW_STOCK_LABEL);
            assertTrue(RED_WARNING_STYLE_PATTERN.matcher(rowHtml).find(),
                    code + " cần kiểu cảnh báo màu đỏ (ví dụ text-danger/bg-danger)");
        }

        for (String code : SUFFICIENT_STOCK_PRODUCT_CODES) {
            String rowText = findNormalizedRowContaining(html, code);
            assertTrue(rowText.contains(IN_STOCK_LABEL),
                    code + " phải hiển thị trạng thái: " + IN_STOCK_LABEL);
            assertFalse(rowText.contains(LOW_STOCK_LABEL),
                    code + " không được cảnh báo " + LOW_STOCK_LABEL);
        }

        assertTrue(containsStandaloneNumber(findNormalizedRowContaining(html, "SP-001"), "12"),
                "SP-001 phải có tồn kho ban đầu 12");
        assertTrue(containsStandaloneNumber(findNormalizedRowContaining(html, "SP-002"), "3"),
                "SP-002 phải có tồn kho ban đầu 3");
        assertTrue(containsStandaloneNumber(findNormalizedRowContaining(html, "SP-005"), "4"),
                "SP-005 phải có tồn kho ban đầu 4");
        assertTrue(containsStandaloneNumber(findNormalizedRowContaining(html, "SP-007"), "2"),
                "SP-007 phải có tồn kho ban đầu 2");
    }

    @Test
    @Transactional
    @DisplayName("TC_016 - [UC008] Tồn kho bằng đúng ngưỡng (SP-001 tồn 5, ngưỡng 5) hiện Đủ hàng")
    public void shouldTreatStockEqualToThresholdAsSufficient() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        sellProduct("SP-001", 7, "HD-TEST-016", "Lê An", "0901000001");

        String html = getReportHtml(adminSession, INVENTORY_REPORT_URL);
        String sp001Row = findNormalizedRowContaining(html, "SP-001");

        assertTrue(containsStandaloneNumber(sp001Row, "5"),
                "Tồn kho SP-001 sau khi bán 7 phải còn 5");
        assertTrue(sp001Row.contains(IN_STOCK_LABEL),
                "Khi tồn kho bằng ngưỡng (5 == 5), SP-001 phải hiển thị " + IN_STOCK_LABEL);
    }

    @Test
    @DisplayName("TC_017 - [UC008] Thanh biểu đồ tỷ lệ theo số lượng / tổng đã bán (SP-001 = 50%, Kingston = 50%)")
    public void shouldRenderProportionalProgressBarsAtFiftyPercent() throws Exception {
        MockHttpSession adminSession = loginAsAdmin();

        String html = getReportHtml(adminSession, REPORTS_URL);
        String topProductsHtml = extractSectionBetween(html, TOP_PRODUCTS_HEADING, TOP_BRANDS_HEADING);
        String topBrandsHtml = extractSectionAfter(html, TOP_BRANDS_HEADING);

        String sp001RowHtml = findRawRowContaining(topProductsHtml, "SP-001");
        String kingstonRowHtml = findRawRowContaining(topBrandsHtml, "Kingston");

        assertTrue(PROGRESS_WIDTH_50_PATTERN.matcher(sp001RowHtml).find(),
                "Thanh biểu đồ SP-001 phải có tỷ lệ 50% (2/4 sản phẩm)");
        assertTrue(PROGRESS_WIDTH_50_PATTERN.matcher(kingstonRowHtml).find(),
                "Thanh biểu đồ Kingston phải có tỷ lệ 50% (2/4 sản phẩm)");
    }

    @Test
    @DisplayName("TC_018 - [UC008] Nhân viên bán hàng không thấy menu Thống kê và bị chặn 403")
    public void shouldHideReportMenuAndForbidSalesStaff() throws Exception {
        MockHttpSession staffSession = loginExpectSuccess(
                STAFF_USERNAME, DEFAULT_PASSWORD, STAFF_USERNAME, ROLE_SALES_STAFF);

        MvcResult homePage = mockMvc.perform(get(PRODUCTS_SEARCH_URL).session(staffSession))
                .andExpect(status().isOk())
                .andReturn();
        String homeHtml = getUtf8Content(homePage);
        String homeText = normalizeText(homeHtml);

        assertFalse(homeHtml.contains(REPORTS_URL) || homeText.contains(REPORT_MENU_LABEL),
                "Nhân viên bán hàng không được thấy menu Thống kê hoặc đường dẫn " + REPORTS_URL);

        MvcResult forbiddenResult = mockMvc.perform(get(REPORTS_URL).session(staffSession))
                .andExpect(status().isForbidden())
                .andReturn();

        assertFalse(getUtf8Content(forbiddenResult).contains("5.400.000"),
                "Trang 403 không được lộ số liệu doanh thu");
    }

    @Test
    @DisplayName("TC_019 - [UC008] Chưa đăng nhập truy cập /admin/reports bị chuyển về /login")
    public void shouldRedirectUnauthenticatedUserToLogin() throws Exception {
        MvcResult result = mockMvc.perform(get(REPORTS_URL))
                .andExpect(status().is3xxRedirection())
                .andExpect(unauthenticated())
                .andReturn();

        assertRedirectedTo(result, LOGIN_REDIRECT_PATTERN, LOGIN_URL);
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

        assertRedirectedTo(result, PRODUCTS_SEARCH_REDIRECT_PATTERN, PRODUCTS_SEARCH_URL);

        HttpSession session = result.getRequest().getSession(false);
        assertNotNull(session, "Phải tạo HttpSession sau khi đăng nhập thành công");
        return assertInstanceOf(MockHttpSession.class, session,
                "HttpSession trong MockMvc phải là MockHttpSession");
    }

    private String getReportHtml(MockHttpSession session, String url) throws Exception {
        MvcResult result = mockMvc.perform(get(url).session(session))
                .andExpect(status().isOk())
                .andReturn();
        return getUtf8Content(result);
    }

    private String getReportText(MockHttpSession session, String url) throws Exception {
        return normalizeText(getReportHtml(session, url));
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

    private void assertInOrder(String text, List<String> expectedTokens, String message) {
        int previousIndex = -1;
        for (String token : expectedTokens) {
            int currentIndex = text.indexOf(token, previousIndex + 1);
            assertTrue(currentIndex > previousIndex,
                    message + " (không thấy đúng thứ tự phần tử: " + token + ")");
            previousIndex = currentIndex;
        }
    }

    private boolean containsAmountVnd(String text, String formattedAmount) {
        String pattern = "(?<![0-9.,])" + Pattern.quote(formattedAmount) + "(?![0-9.,])\\s*(?:VNĐ|VND|đ)";
        return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(text).find();
    }

    private boolean containsMetric(String text, String expectedCount, String keyword) {
        String quotedCount = Pattern.quote(expectedCount);
        String quotedKeyword = Pattern.quote(keyword);
        String regex = "(?<![0-9.,])" + quotedCount + "(?![0-9.,])\\s+(?:[\\p{L}]+\\s+){0,2}"
                + quotedKeyword
                + "|"
                + quotedKeyword + "\\s*(?:[\\p{L}:]+\\s+){0,3}(?<![0-9.,])"
                + quotedCount + "(?![0-9.,])";
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text).find();
    }

    private boolean containsStandaloneNumber(String text, String number) {
        String regex = "(?<![0-9.,])" + Pattern.quote(number) + "(?![0-9.,])";
        return Pattern.compile(regex).matcher(text).find();
    }

    private String extractSectionBetween(String html, String startHeading, String endHeading) {
        int startIndex = html.toLowerCase(Locale.ROOT)
                .indexOf(startHeading.toLowerCase(Locale.ROOT));
        assertTrue(startIndex >= 0, "Không tìm thấy tiêu đề mục: " + startHeading);

        int endIndex = html.toLowerCase(Locale.ROOT)
                .indexOf(endHeading.toLowerCase(Locale.ROOT), startIndex + startHeading.length());
        if (endIndex < 0) {
            return html.substring(startIndex);
        }
        return html.substring(startIndex, endIndex);
    }

    private String extractSectionAfter(String html, String startHeading) {
        int startIndex = html.toLowerCase(Locale.ROOT)
                .indexOf(startHeading.toLowerCase(Locale.ROOT));
        assertTrue(startIndex >= 0, "Không tìm thấy tiêu đề mục: " + startHeading);
        return html.substring(startIndex);
    }

    private String findRawRowContaining(String htmlSection, String marker) {
        Matcher matcher = TABLE_ROW_PATTERN.matcher(htmlSection);
        while (matcher.find()) {
            String rowHtml = matcher.group(0);
            if (normalizeText(rowHtml).contains(marker)) {
                return rowHtml;
            }
        }
        throw new AssertionError("Không tìm thấy dòng <tr> chứa: " + marker);
    }

    private String findNormalizedRowContaining(String htmlSection, String marker) {
        return normalizeText(findRawRowContaining(htmlSection, marker));
    }

    private String extractInputValue(String html, String inputName) {
        String inputTag = findInputTagByName(html, inputName);
        assertNotNull(inputTag, "Không tìm thấy thẻ <input> có name=" + inputName);
        Matcher valueMatcher = VALUE_ATTR_PATTERN.matcher(inputTag);
        if (!valueMatcher.find()) {
            return "";
        }
        return valueMatcher.group(1) != null ? valueMatcher.group(1) : valueMatcher.group(2);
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

    private void sellProduct(
            String productCode,
            int quantity,
            String invoiceCode,
            String customerName,
            String customerPhone) {
        Product product = productRepository.findByCodeIgnoreCase(productCode)
                .orElseThrow(() -> new AssertionError("Không tìm thấy sản phẩm " + productCode));
        InventoryItem inventory = inventoryItemRepository.findByProductId(product.getId())
                .orElseThrow(() -> new AssertionError("Không tìm thấy tồn kho cho sản phẩm " + productCode));
        inventory.decrease(quantity);
        inventoryItemRepository.saveAndFlush(inventory);

        Customer customer = customerRepository.findFirstByPhone(customerPhone)
                .orElseGet(() -> customerRepository.saveAndFlush(new Customer(customerName, customerPhone)));
        UserAccount seller = userAccountRepository.findByUsernameIgnoreCase(ADMIN_USERNAME)
                .orElseThrow(() -> new AssertionError("Không tìm thấy tài khoản " + ADMIN_USERNAME));

        Invoice invoice = new Invoice(invoiceCode, LocalDateTime.now(), customer, seller);
        invoice.addItem(product, quantity);
        invoiceRepository.saveAndFlush(invoice);
    }

    private String getUtf8Content(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
