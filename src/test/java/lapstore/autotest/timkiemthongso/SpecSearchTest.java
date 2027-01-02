package lapstore.autotest.timkiemthongso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import lapstore.autotest.common.BaseUiTest;
import lapstore.autotest.common.Bug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** feature/tim-kiem-thong-so (dựa trên dữ liệu mẫu SP-001..SP-008) */
public class SpecSearchTest extends BaseUiTest {

    private static final String APPLY = ".form-actions button[type=submit]";

    private void search() {
        asStaff();
        open("/products/search");
    }

    private void apply() {
        submit($(APPLY));
    }

    /** Đổi loại: form tự submit qua onchange. */
    private void category(String label) {
        WebElement old = driver.findElement(By.tagName("html"));
        select("select[name=category]", label);
        waitForReload(driver, old);
    }

    private List<String> codes() {
        return all("table.data-table tbody td:first-child .mono").stream().map(WebElement::getText).toList();
    }

    private void assertHas(String... expected) {
        for (String c : expected) {
            assertTrue(codes().contains(c), "Thiếu " + c + " trong " + codes());
        }
    }

    private void assertNot(String... unexpected) {
        for (String c : unexpected) {
            assertFalse(codes().contains(c), "Không được có " + c + " trong " + codes());
        }
    }

    @Test
    @DisplayName("TC48 - Mặc định hiển thị loại RAM")
    void defaultRam() {
        search();
        assertHas("SP-001", "SP-002", "SP-003", "SP-004");
        assertNot("SP-005", "SP-007", "SP-008");
    }

    @Test
    @DisplayName("TC49 - Lọc theo loại Ổ cứng")
    void storage() {
        search();
        category("Ổ cứng");
        assertHas("SP-005", "SP-006");
        assertNot("SP-001");
    }

    @Test
    @DisplayName("TC50 - Lọc theo loại Chuột và Bàn phím")
    void mouseKeyboard() {
        search();
        category("Chuột");
        assertHas("SP-007");
        category("Bàn phím");
        assertHas("SP-008");
        assertNot("SP-007");
    }

    @Test
    @DisplayName("TC51 - Lọc theo hãng")
    void byManufacturer() {
        search();
        select("select[name=manufacturerId]", "Corsair");
        apply();
        assertHas("SP-003");
        assertNot("SP-001", "SP-002", "SP-004");
    }

    @Test
    @DisplayName("TC52 - Lọc theo một thông số")
    void oneSpec() {
        search();
        select("select[name='spec_Form']", "SO-DIMM");
        apply();
        assertHas("SP-002");
        assertNot("SP-001", "SP-003", "SP-004");
    }

    @Test
    @DisplayName("TC53 - Kết hợp hãng và thông số")
    void combined() {
        search();
        select("select[name=manufacturerId]", "Kingston");
        select("select[name='spec_Độ trễ']", "CL16");
        apply();
        assertHas("SP-001");
        assertNot("SP-002", "SP-003");
    }

    @Test
    @DisplayName("TC54 - Từ khóa theo tên")
    void keywordName() {
        search();
        type("input[name=keyword]", "Vengeance");
        apply();
        assertHas("SP-003");
        assertNot("SP-001");
    }

    @Test
    @DisplayName("TC55 - Từ khóa theo mã, không phân biệt hoa thường, có khoảng trắng thừa")
    void keywordCode() {
        search();
        type("input[name=keyword]", "  sp-004 ");
        apply();
        assertEquals(List.of("SP-004"), codes());
    }

    @Test
    @DisplayName("TC56 - Không có kết quả")
    void noResult() {
        search();
        type("input[name=keyword]", "khongtontai-xyz");
        apply();
        assertTrue(codes().isEmpty());
        assertTrue(pageText().contains("Không tìm thấy sản phẩm"));
    }

    @Test
    @DisplayName("TC57 - Từ khóa ký tự đặc biệt không gây lỗi")
    void specialChars() {
        search();
        type("input[name=keyword]", "<script>alert(1)</script>' OR 1=1 --");
        apply();
        assertFalse(serverError());
        assertTrue(codes().isEmpty());
    }

    @Test
    @DisplayName("TC58 - Nút Đặt lại")
    void reset() {
        search();
        type("input[name=keyword]", "Vengeance");
        apply();
        submit($(".form-actions a.btn-outline"));
        assertHas("SP-001", "SP-003");
        assertEquals("", $("input[name=keyword]").getAttribute("value"));
    }

    @Test
    @DisplayName("TC59 - Hiển thị giá, bảo hành và tồn kho")
    void rowDetails() {
        search();
        String text = row("table", "SP-003").getText();
        assertTrue(text.contains("1.120.000") && text.contains("BH 36 tháng") && text.contains("cái"), text);
    }

    @Test
    @DisplayName("TC60 - Đổi loại không được giữ bộ lọc thông số của loại cũ")
    @Bug(id = "BUG-08", title = "Đổi loại sản phẩm vẫn áp bộ lọc thông số của loại trước",
        preconditions = "Đăng nhập, đang ở trang Tìm kiếm thông số, loại RAM.",
        steps = {"Chọn 'Chuẩn DDR' = DDR4 và bấm Lọc.", "Đổi loại sản phẩm sang Ổ cứng."},
        expected = "Hiển thị các ổ cứng SP-005, SP-006.",
        impact = "Cao: danh sách trống dù còn hàng, nhân viên tư vấn sai cho khách.")
    void staleSpecFilter() {
        search();
        select("select[name='spec_Chuẩn DDR']", "DDR4");
        apply();
        category("Ổ cứng");
        assertTrue(codes().contains("SP-005"), "Đổi sang Ổ cứng nhưng kết quả là " + codes());
    }
}
