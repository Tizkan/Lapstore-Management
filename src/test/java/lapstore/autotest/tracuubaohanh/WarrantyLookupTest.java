package lapstore.autotest.tracuubaohanh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lapstore.autotest.common.BaseUiTest;
import lapstore.autotest.common.Bug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** feature/tra-cuu-bao-hanh (dựa trên hóa đơn mẫu HD0001..HD0005) */
public class WarrantyLookupTest extends BaseUiTest {

    private void lookup(String query) {
        asStaff();
        open("/warranties");
        type("input[name=q]", query);
        submit($(".card-body button[type=submit]"));
    }

    private List<String> invoices() {
        return all("table.data-table tbody td.mono:first-child").stream().map(WebElement::getText).toList();
    }

    private String cell(String invoice, int column) {
        return row("table", invoice).findElement(By.xpath("./td[" + column + "]")).getText();
    }

    private void assertExactly(String... expected) {
        assertEquals(List.of(expected).stream().sorted().toList(), invoices().stream().sorted().toList());
    }

    private void assertContainsAll(String... expected) {
        assertTrue(invoices().containsAll(List.of(expected)), "Kết quả: " + invoices());
    }

    @Test
    @DisplayName("TC73 - Không nhập từ khóa hiển thị tất cả")
    void listAll() {
        lookup("");
        assertContainsAll("HD0001", "HD0002", "HD0003", "HD0004", "HD0005");
    }

    @Test
    @DisplayName("TC74 - Tra theo mã hóa đơn")
    void byInvoice() {
        lookup("HD0001");
        assertExactly("HD0001");
    }

    @Test
    @DisplayName("TC75 - Mã hóa đơn chữ thường, có khoảng trắng thừa")
    void byInvoiceLower() {
        lookup("  hd0002  ");
        assertExactly("HD0002");
    }

    @Test
    @DisplayName("TC76 - Tra theo tên khách hàng")
    void byCustomer() {
        lookup("Phạm Thị Lan");
        assertContainsAll("HD0003");
        assertFalse(invoices().contains("HD0001"));
    }

    @Test
    @DisplayName("TC77 - Tra theo số điện thoại")
    void byPhone() {
        lookup("0987654321");
        assertContainsAll("HD0002", "HD0005");
        assertFalse(invoices().contains("HD0001"));
    }

    @Test
    @DisplayName("TC78 - Tra theo mã sản phẩm")
    void byProductCode() {
        lookup("SP-008");
        assertContainsAll("HD0003", "HD0004");
        assertFalse(invoices().contains("HD0001"));
    }

    @Test
    @DisplayName("TC79 - Tra theo tên sản phẩm")
    void byProductName() {
        lookup("Logitech G304");
        assertContainsAll("HD0005");
    }

    @Test
    @DisplayName("TC80 - Trạng thái còn bảo hành")
    void valid() {
        lookup("HD0001");
        assertEquals("Còn bảo hành", cell("HD0001", 6));
    }

    @Test
    @DisplayName("TC81 - Trạng thái hết bảo hành")
    void expired() {
        lookup("HD0004");
        assertEquals("Hết bảo hành", cell("HD0004", 6));
    }

    @Test
    @DisplayName("TC82 - Hạn bảo hành = ngày bán + số tháng")
    void expiryDate() {
        lookup("HD0001");
        var f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate sold = LocalDate.parse(cell("HD0001", 4), f);
        assertEquals(sold.plusMonths(36).format(f), cell("HD0001", 5));
    }

    @Test
    @DisplayName("TC83 - Không tìm thấy")
    void notFound() {
        lookup("HD9999");
        assertTrue(invoices().isEmpty());
        assertTrue(pageText().contains("Không tìm thấy bản ghi bảo hành"));
    }

    @Test
    @DisplayName("TC84 - Nút Đặt lại")
    void reset() {
        lookup("HD0001");
        submit($(".card-body a.btn-outline"));
        assertContainsAll("HD0001", "HD0005");
    }

    @Test
    @DisplayName("TC85 - Chuỗi SQL injection không trả dữ liệu")
    void injection() {
        lookup("' OR '1'='1");
        assertFalse(serverError());
        assertTrue(invoices().isEmpty());
    }

    @Test
    @DisplayName("TC86 - Ký tự % được tìm theo nghĩa đen")
    @Bug(id = "BUG-12", title = "Nhập '%' hoặc '_' trả về toàn bộ bản ghi bảo hành",
        preconditions = "Đăng nhập, mở Tra cứu bảo hành.",
        steps = {"Nhập % vào ô tìm kiếm.", "Bấm Tra cứu."},
        expected = "Không có kết quả vì không dữ liệu nào chứa ký tự %.",
        impact = "Thấp: kết quả sai, liệt kê thông tin mọi khách hàng.")
    void wildcard() {
        lookup("%");
        assertTrue(invoices().isEmpty(), "Trả về " + invoices().size() + " bản ghi: " + invoices());
    }
}
