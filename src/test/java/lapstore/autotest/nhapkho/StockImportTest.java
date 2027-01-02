package lapstore.autotest.nhapkho;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lapstore.autotest.common.BaseUiTest;
import lapstore.autotest.common.Bug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.Select;

/** feature/nhap-kho */
public class StockImportTest extends BaseUiTest {

    private static final String SAVE = "form[action$='/admin/imports'] button[type=submit]";

    @Test
    @DisplayName("TC61 - Nhập kho hợp lệ làm tăng tồn")
    void importIncreasesStock() {
        asAdmin();
        String code = createProduct();
        importStock(code, "7", "100000", "TC61");
        assertSuccess("Đã lưu phiếu nhập");
        assertEquals(7, stockOf(code));
        importStock(code, "3", "100000", "TC61b");
        assertEquals(10, stockOf(code), "Tồn kho không cộng dồn");
    }

    @Test
    @DisplayName("TC62 - Phiếu nhập xuất hiện trong lịch sử")
    void history() {
        asAdmin();
        String code = createProduct();
        String note = "Lo-" + uid();
        importStock(code, "4", "250000", note);
        open("/inventory?tab=import");
        String text = row("table", note).getText();
        assertTrue(text.contains("PN") && text.contains(code) && text.contains("SL: 4")
            && text.contains("250.000") && text.contains("Nguyễn Hoàng Nam"), text);
    }

    @Test
    @DisplayName("TC63 - Cảnh báo tồn thay đổi khi đạt ngưỡng")
    void lowStockBadge() {
        asAdmin();
        String code = createProduct();
        open("/inventory");
        assertTrue(row("table[@id='stockTable']", code).getText().contains("Sắp hết hàng"));
        importStock(code, "5", "100000", "TC63");
        assertTrue(row("table[@id='stockTable']", code).getText().contains("Đủ hàng"));
    }

    @Test
    @DisplayName("TC64 - Trình duyệt chặn số lượng 0 và giá âm")
    void clientValidation() {
        asAdmin();
        open("/inventory");
        type("input[name=quantity]", "0");
        type("input[name=unitCost]", "-1000");
        assertTrue(invalidInput("input[name=quantity]"));
        assertTrue(invalidInput("input[name=unitCost]"));
    }

    @Test
    @DisplayName("TC65 - Server từ chối số lượng 0")
    void zeroQuantity() {
        asAdmin();
        open("/inventory");
        type("input[name=quantity]", "0");
        removeClientValidation();
        submit($(SAVE));
        assertError("số nguyên dương");
    }

    @Test
    @DisplayName("TC66 - Server từ chối giá nhập âm")
    void negativeCost() {
        asAdmin();
        open("/inventory");
        type("input[name=unitCost]", "-1000");
        removeClientValidation();
        submit($(SAVE));
        assertError("Giá nhập không được âm");
    }

    @Test
    @DisplayName("TC67 - Bấm dòng tồn kho tự chọn sản phẩm")
    void clickRowSelects() {
        asAdmin();
        open("/inventory");
        var r = row("table[@id='stockTable']", "SP-006");
        scrollTo(r);
        r.click();
        String chosen = new Select($("#importProductSelect")).getFirstSelectedOption().getText();
        assertTrue(chosen.startsWith("SP-006"), chosen);
    }

    @Test
    @DisplayName("TC68 - Lọc nhanh tồn kho")
    void stockFilter() {
        asAdmin();
        open("/inventory");
        type("#stockFilter", "SP-008");
        assertTrue(row("table[@id='stockTable']", "SP-008").isDisplayed());
        assertFalse(row("table[@id='stockTable']", "SP-001").isDisplayed());
    }

    @Test
    @DisplayName("TC69 - Nhân viên không có form và lịch sử nhập")
    void staffCannotImport() {
        asStaff();
        open("/inventory");
        assertTrue(all("form[action$='/admin/imports']").isEmpty());
        open("/inventory?tab=import");
        assertFalse(pageText().contains("PN0001"), "Nhân viên xem được lịch sử phiếu nhập");
    }

    @Test
    @DisplayName("TC70 - Số lượng cực lớn không được làm tồn kho âm")
    @Bug(id = "BUG-09", title = "Nhập số lượng rất lớn làm tồn kho thành số âm (tràn số)",
        preconditions = "Đăng nhập Admin, có sản phẩm đang tồn 1 cái.",
        steps = {"Mở Tồn kho.", "Chọn sản phẩm, nhập số lượng 2147483647.", "Bấm Lưu phiếu nhập."},
        expected = "Từ chối số lượng vượt giới hạn, tồn kho giữ nguyên.",
        impact = "Nghiêm trọng: sai dữ liệu tồn kho, ảnh hưởng bán hàng.")
    void overflow() {
        asAdmin();
        String code = createProduct();
        importStock(code, "1", "1000", "TC70");
        importStock(code, "2147483647", "1000", "TC70-max");
        int stock = stockOf(code);
        assertTrue(stock >= 0, "Tồn kho bị âm: " + stock);
    }

    @Test
    @DisplayName("TC71 - Ghi chú 256 ký tự")
    @Bug(id = "BUG-10", title = "Ghi chú phiếu nhập quá 255 ký tự gây lỗi 500",
        preconditions = "Đăng nhập Admin.",
        steps = {"Mở Tồn kho.", "Nhập ghi chú 256 ký tự.", "Bấm Lưu phiếu nhập."},
        expected = "Hiển thị thông báo lỗi hoặc giới hạn 255 ký tự.",
        impact = "Trung bình: không lưu được phiếu và hiện trang lỗi.")
    void longNote() {
        asAdmin();
        String code = createProduct();
        importStock(code, "1", "1000", "g".repeat(256));
        assertFalse(serverError(), "Hiện trang lỗi 500 (Whitelabel Error Page)");
    }

    @Test
    @DisplayName("TC72 - Không được nhập hàng cho sản phẩm đã ẩn")
    @Bug(id = "BUG-11", title = "Server vẫn nhận phiếu nhập cho sản phẩm đã ẩn",
        preconditions = "Đăng nhập Admin; form nhập đang mở từ trước khi sản phẩm bị ẩn.",
        steps = {"Mở form nhập hàng.", "Ở tab khác, ẩn sản phẩm.", "Quay lại tab đầu, chọn sản phẩm đó và lưu."},
        expected = "Server từ chối vì sản phẩm đã ngừng kinh doanh.",
        impact = "Trung bình: phát sinh tồn kho cho hàng ngừng bán.")
    void importHiddenProduct() {
        asAdmin();
        String code = createProduct();
        open("/inventory");
        selectImportProduct(code);
        String firstTab = driver.getWindowHandle();
        driver.switchTo().newWindow(WindowType.TAB);
        open("/admin/products");
        submit(row("table", code).findElement(By.cssSelector("a.action-edit")));
        select("#productModal select[name=active]", "Đã ẩn");
        saveProduct();
        driver.close();
        driver.switchTo().window(firstTab);
        submit($(SAVE));
        assertTrue(successText().isEmpty(), "Vẫn nhập được: " + successText());
    }
}
