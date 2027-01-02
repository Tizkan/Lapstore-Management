package lapstore.autotest.quanlysanpham;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import lapstore.autotest.common.BaseUiTest;
import lapstore.autotest.common.Bug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

/** feature/quan-ly-san-pham */
public class ProductManagementTest extends BaseUiTest {

    private static final String PRICE = "#productModal input[name=sellingPrice]";
    private static final String MONTHS = "#productModal input[name=warrantyMonths]";

    private void edit(String code) {
        open("/admin/products");
        submit(row("table", code).findElement(By.cssSelector("a.action-edit")));
        $("#productModal input[name=name]");
    }

    private void delete(String code) {
        open("/admin/products");
        confirmClick(row("table", code).findElement(By.cssSelector("form button")));
    }

    @Test
    @DisplayName("TC31 - Hiển thị danh sách sản phẩm")
    void list() {
        asAdmin();
        open("/admin/products");
        for (int i = 1; i <= 8; i++) {
            assertTrue(hasRow("SP-00" + i), "Thiếu SP-00" + i);
        }
    }

    @Test
    @DisplayName("TC32 - Thêm sản phẩm kèm thông số, tồn kho khởi tạo 0")
    void createWithSpecs() {
        asAdmin();
        String code = "AT" + uid();
        openProductForm();
        fillProduct(code, "Bàn phím " + code, "Bàn phím", "500000", "12");
        var values = all("#specContainer input[name=specValues]");
        values.get(0).sendKeys("65%");
        values.get(1).sendKeys("Red");
        saveProduct();
        assertSuccess(code);
        String text = row("table", code).getText();
        assertTrue(text.contains("Layout: 65%") && text.contains("Switch: Red"), "Thiếu thông số: " + text);
        open("/inventory");
        assertEquals(0, stockOf(code));
    }

    @Test
    @DisplayName("TC33 - Mã sản phẩm tự chuyển chữ hoa")
    void uppercaseCode() {
        asAdmin();
        String code = "at" + uid();
        openProductForm();
        fillProduct(code, "Chữ hoa", "Bàn phím", "500000", "12");
        saveProduct();
        assertTrue(hasRow(code.toUpperCase()));
    }

    @Test
    @DisplayName("TC34 - Trùng mã sản phẩm")
    void duplicateCode() {
        asAdmin();
        openProductForm();
        fillProduct("sp-001", "Trùng mã", "RAM", "500000", "12");
        saveProduct();
        assertError("đã tồn tại");
    }

    @Test
    @DisplayName("TC35 - Mẫu thông số đổi theo loại")
    void specTemplate() {
        asAdmin();
        openProductForm();
        select("#catSelect", "Chuột");
        var keys = all("#specContainer input[name=specKeys]").stream().map(e -> e.getAttribute("value")).toList();
        assertEquals(List.of("DPI", "Kết nối", "Trọng lượng"), keys);
    }

    @Test
    @DisplayName("TC36 - Trình duyệt chặn giá và bảo hành không hợp lệ")
    void clientValidation() {
        asAdmin();
        openProductForm();
        type(PRICE, "0");
        type(MONTHS, "0");
        assertTrue(invalidInput(PRICE));
        assertTrue(invalidInput(MONTHS));
    }

    @Test
    @DisplayName("TC37 - Server từ chối giá bằng 0")
    void serverPrice() {
        asAdmin();
        openProductForm();
        fillProduct("AT" + uid(), "Giá 0", "Bàn phím", "0", "12");
        removeClientValidation();
        saveProduct();
        assertError("Giá bán phải lớn hơn 0");
    }

    @Test
    @DisplayName("TC38 - Server từ chối bảo hành âm")
    void serverWarranty() {
        asAdmin();
        openProductForm();
        fillProduct("AT" + uid(), "BH âm", "Bàn phím", "500000", "-1");
        removeClientValidation();
        saveProduct();
        assertError("Thời hạn bảo hành");
    }

    @Test
    @DisplayName("TC39 - Tên sản phẩm toàn khoảng trắng")
    void blankName() {
        asAdmin();
        openProductForm();
        fillProduct("AT" + uid(), "   ", "Bàn phím", "500000", "12");
        saveProduct();
        assertError("Tên sản phẩm không được để trống");
    }

    @Test
    @DisplayName("TC40 - Sửa tên và giá bán")
    void update() {
        asAdmin();
        String code = createProduct();
        edit(code);
        type("#productModal input[name=name]", "Tên mới " + code);
        type(PRICE, "750000");
        saveProduct();
        assertSuccess("cập nhật sản phẩm");
        String text = row("table", code).getText();
        assertTrue(text.contains("Tên mới " + code) && text.contains("750.000"), text);
    }

    @Test
    @DisplayName("TC41 - Ẩn sản phẩm thì không còn trong tìm kiếm")
    void hide() {
        asAdmin();
        String code = createProduct();
        edit(code);
        select("#productModal select[name=active]", "Đã ẩn");
        saveProduct();
        assertTrue(row("table", code).getText().contains("Đã ẩn"));
        open("/products/search?category=KEYBOARD&keyword=" + code);
        assertFalse(hasRow(code), "Sản phẩm ẩn vẫn hiện ở tìm kiếm");
    }

    @Test
    @DisplayName("TC42 - Xóa sản phẩm chưa phát sinh giao dịch")
    void deleteUnused() {
        asAdmin();
        String code = createProduct();
        delete(code);
        assertSuccess("Đã xóa");
        assertFalse(hasRow(code));
    }

    @Test
    @DisplayName("TC43 - Xóa sản phẩm đã nhập kho thì chuyển sang Ẩn")
    void deleteTraded() {
        asAdmin();
        String code = createProduct();
        importStock(code, "2", "100000", "TC43");
        delete(code);
        assertSuccess("Ẩn");
        assertTrue(row("table", code).getText().contains("Đã ẩn"));
    }

    @Test
    @DisplayName("TC44 - Lọc nhanh trong danh sách")
    void quickFilter() {
        asAdmin();
        open("/admin/products");
        type("#prodFilter", "SP-007");
        assertTrue(row("table", "SP-007").isDisplayed());
        assertFalse(row("table", "SP-001").isDisplayed());
    }

    @Test
    @DisplayName("TC45 - Nhân viên không vào được quản lý sản phẩm")
    void staffForbidden() {
        asStaff();
        open("/admin/products");
        assertTrue(pageText().contains("403"));
    }

    @Test
    @DisplayName("TC46 - Một thông số có dấu phẩy phải giữ nguyên")
    @Bug(id = "BUG-06", title = "Thông số duy nhất chứa dấu phẩy bị cắt mất phần sau",
        preconditions = "Đăng nhập Admin.",
        steps = {"Thêm sản phẩm, chỉ để 1 dòng thông số.", "Nhập giá trị 'USB-C, Bluetooth'.", "Lưu sản phẩm."},
        expected = "Danh sách hiển thị đúng 'Kết nối: USB-C, Bluetooth'.",
        impact = "Trung bình: mất dữ liệu thông số mà không có cảnh báo.")
    void commaInSingleSpec() {
        asAdmin();
        String code = "AT" + uid();
        openProductForm();
        fillProduct(code, "Dấu phẩy", "Bàn phím", "500000", "12");
        js("const c=document.getElementById('specContainer'); c.innerHTML=''; addSpecRow('Kết nối','');");
        type("#specContainer input[name=specValues]", "USB-C, Bluetooth");
        saveProduct();
        String text = row("table", code).getText();
        assertTrue(text.contains("Kết nối: USB-C, Bluetooth"),
            "Thông số lưu bị sai, dòng hiển thị: " + text.replace('\n', ' '));
    }

    @Test
    @DisplayName("TC47 - Tên sản phẩm 151 ký tự")
    @Bug(id = "BUG-07", title = "Tên sản phẩm quá 150 ký tự gây lỗi 500",
        preconditions = "Đăng nhập Admin.",
        steps = {"Mở form Thêm sản phẩm.", "Nhập tên 151 ký tự, các trường khác hợp lệ.", "Bấm Lưu sản phẩm."},
        expected = "Hiển thị thông báo lỗi hoặc ô nhập giới hạn 150 ký tự.",
        impact = "Trung bình: người dùng thấy trang lỗi, mất dữ liệu đã nhập.")
    void longName() {
        asAdmin();
        openProductForm();
        fillProduct("AT" + uid(), "n".repeat(151), "Bàn phím", "500000", "12");
        saveProduct();
        assertFalse(serverError(), "Hiện trang lỗi 500 (Whitelabel Error Page)");
    }
}
