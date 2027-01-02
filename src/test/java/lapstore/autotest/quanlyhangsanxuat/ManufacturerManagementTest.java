package lapstore.autotest.quanlyhangsanxuat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lapstore.autotest.common.BaseUiTest;
import lapstore.autotest.common.Bug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

/** feature/quan-ly-hang-san-xuat */
public class ManufacturerManagementTest extends BaseUiTest {

    private static final String PAGE = "/admin/manufacturers";
    private static final String SAVE = ".form-actions button[type=submit]";

    private void add(String name, String description) {
        open(PAGE);
        type("input[name=name]", name);
        type("input[name=description]", description);
        submit($(SAVE));
    }

    private String create() {
        String n = "Hang" + uid();
        add(n, "Mô tả " + n);
        assertSuccess(n);
        return n;
    }

    private void edit(String name) {
        open(PAGE);
        submit(row("table", name).findElement(By.cssSelector("a.action-edit")));
    }

    private void delete(String name) {
        open(PAGE);
        confirmClick(row("table", name).findElement(By.cssSelector("form button")));
    }

    @Test
    @DisplayName("TC17 - Hiển thị danh sách hãng")
    void list() {
        asAdmin();
        open(PAGE);
        for (String n : new String[] {"Corsair", "Keychron", "Kingston", "Logitech", "Samsung"}) {
            assertTrue(hasRow(n), "Thiếu hãng " + n);
        }
    }

    @Test
    @DisplayName("TC18 - Thêm hãng hợp lệ")
    void createValid() {
        asAdmin();
        String n = create();
        assertTrue(row("table", n).getText().contains("Mô tả " + n));
    }

    @Test
    @DisplayName("TC19 - Bỏ trống tên hãng")
    void emptyName() {
        asAdmin();
        open(PAGE);
        assertTrue(invalidInput("input[name=name]"));
    }

    @Test
    @DisplayName("TC20 - Tên hãng toàn khoảng trắng")
    void blankName() {
        asAdmin();
        add("     ", "x");
        assertError("không được để trống");
    }

    @Test
    @DisplayName("TC21 - Tên hãng trùng (khác hoa thường)")
    void duplicateName() {
        asAdmin();
        add("kINGSTON", "x");
        assertError("đã tồn tại");
    }

    @Test
    @DisplayName("TC22 - Tự cắt khoảng trắng đầu cuối")
    void trimName() {
        asAdmin();
        String n = "Trim" + uid();
        add("   " + n + "   ", "");
        assertSuccess("'" + n + "'");
        assertTrue(hasRow(n));
    }

    @Test
    @DisplayName("TC23 - Sửa tên và mô tả")
    void update() {
        asAdmin();
        String n = create();
        edit(n);
        type("input[name=name]", n + "-moi");
        type("input[name=description]", "Mô tả mới");
        submit($(SAVE));
        assertSuccess("Đã cập nhật");
        assertTrue(row("table", n + "-moi").getText().contains("Mô tả mới"));
    }

    @Test
    @DisplayName("TC24 - Sửa thành tên hãng khác đã có")
    void updateToDuplicate() {
        asAdmin();
        String n = create();
        edit(n);
        type("input[name=name]", "Samsung");
        submit($(SAVE));
        assertError("đã tồn tại");
        assertTrue(hasRow(n), "Tên cũ bị mất");
    }

    @Test
    @DisplayName("TC25 - Hủy khi đang sửa")
    void cancelEdit() {
        asAdmin();
        String n = create();
        edit(n);
        type("input[name=name]", "khong-luu");
        submit($(".form-actions a.btn-outline"));
        assertTrue(hasRow(n) && !hasRow("khong-luu"));
    }

    @Test
    @DisplayName("TC26 - Xóa hãng chưa có sản phẩm")
    void deleteUnused() {
        asAdmin();
        String n = create();
        delete(n);
        assertSuccess("Đã xóa");
        assertFalse(hasRow(n));
    }

    @Test
    @DisplayName("TC27 - Chặn xóa hãng đang có sản phẩm")
    void deleteUsed() {
        asAdmin();
        delete("Kingston");
        assertError("Không thể xóa");
        assertTrue(hasRow("Kingston"));
    }

    @Test
    @DisplayName("TC28 - Nhân viên không vào được quản lý hãng")
    void staffForbidden() {
        asStaff();
        open(PAGE);
        assertTrue(pageText().contains("403"));
    }

    @Test
    @DisplayName("TC29 - Tên hãng dài hơn 100 ký tự")
    @Bug(id = "BUG-04", title = "Tên hãng quá 100 ký tự gây lỗi 500",
        preconditions = "Đăng nhập Admin.",
        steps = {"Mở Quản lý hãng.", "Nhập tên hãng hơn 100 ký tự.", "Bấm Thêm hãng."},
        expected = "Hiển thị thông báo lỗi hoặc ô nhập giới hạn 100 ký tự.",
        impact = "Trung bình: người dùng thấy trang lỗi hệ thống.")
    void longName() {
        asAdmin();
        add(uid() + "h".repeat(101), "x");
        assertFalse(serverError(), "Hiện trang lỗi 500 (Whitelabel Error Page)");
    }

    @Test
    @DisplayName("TC30 - Sửa hãng với ID không tồn tại")
    @Bug(id = "BUG-05", title = "Mở URL sửa với ID không tồn tại gây lỗi 500",
        preconditions = "Đăng nhập Admin.",
        steps = {"Truy cập /admin/manufacturers?editId=999999."},
        expected = "Thông báo 'Không tìm thấy hãng sản xuất' hoặc trang 404.",
        impact = "Thấp: chỉ xảy ra khi nhập URL tay hoặc bản ghi vừa bị xóa.")
    void unknownEditId() {
        asAdmin();
        open(PAGE + "?editId=999999");
        assertFalse(serverError(), "Hiện trang lỗi 500 (Whitelabel Error Page)");
    }
}
