package lapstore.autotest.quanlytaikhoan;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lapstore.autotest.common.BaseUiTest;
import lapstore.autotest.common.Bug;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** feature/quan-ly-tai-khoan */
public class AccountManagementTest extends BaseUiTest {

    private static final String SAVE = "#accountModal .modal-footer button[type=submit]";

    private void openForm() {
        open("/admin/accounts");
        $(".page-header button.btn-primary").click();
        $("#accountModal input[name=username]");
    }

    private void fill(String fullName, String username, String password, String role) {
        type("#accountModal input[name=fullName]", fullName);
        type("#accountModal input[name=username]", username);
        type("#accountModal input[name=password]", password);
        select("#accountModal select[name=role]",
            role.equals("ADMIN") ? "ADMIN (Admin)" : "SALES_STAFF (Nhân viên bán hàng)");
    }

    /** Admin tạo tài khoản mới, trả về username. */
    private String create(String role) {
        String u = "at" + uid();
        asAdmin();
        openForm();
        fill("Người Dùng Test", u, PASS, role);
        submit($(SAVE));
        assertSuccess(u);
        return u;
    }

    private void edit(String username) {
        open("/admin/accounts");
        submit(row("table", username).findElement(By.cssSelector("a.action-edit")));
        $("#accountModal input[name=fullName]");
    }

    private void toggleLock(String username) {
        open("/admin/accounts");
        confirmClick(row("table", username).findElement(By.cssSelector("form button")));
    }

    @Test
    @DisplayName("TC01 - Hiển thị danh sách tài khoản")
    void listAccounts() {
        asAdmin();
        open("/admin/accounts");
        assertTrue(hasRow("admin.nam") && hasRow("nv.minhanh") && hasRow("tuan.dm"), "Thiếu tài khoản mẫu");
    }

    @Test
    @DisplayName("TC02 - Tạo tài khoản hợp lệ")
    void createValid() {
        String u = create("SALES_STAFF");
        assertTrue(row("table", u).getText().contains("Hoạt động"), "Tài khoản mới không ở trạng thái Hoạt động");
    }

    @Test
    @DisplayName("TC03 - Tài khoản mới đăng nhập được")
    void newAccountCanLogin() {
        String u = create("SALES_STAFF");
        login(u, PASS);
        assertTrue(loggedIn(), "Tài khoản mới không đăng nhập được");
    }

    @Test
    @DisplayName("TC04 - Username trùng (khác hoa thường)")
    void duplicateUsername() {
        asAdmin();
        openForm();
        fill("Trùng", "ADMIN.NAM", PASS, "SALES_STAFF");
        submit($(SAVE));
        assertError("đã tồn tại");
    }

    @Test
    @DisplayName("TC05 - Bỏ trống trường bắt buộc")
    void requiredFields() {
        asAdmin();
        openForm();
        assertTrue(invalidInput("#accountModal input[name=fullName]"));
        assertTrue(invalidInput("#accountModal input[name=username]"));
        assertTrue(invalidInput("#accountModal input[name=password]"));
    }

    @Test
    @DisplayName("TC06 - Mật khẩu 5 ký tự, server từ chối")
    void shortPassword() {
        asAdmin();
        openForm();
        fill("Test", "at" + uid(), "12345", "SALES_STAFF");
        removeClientValidation();
        submit($(SAVE));
        assertError("ít nhất 6 ký tự");
    }

    @Test
    @DisplayName("TC07 - Họ tên chỉ có khoảng trắng")
    void blankFullName() {
        asAdmin();
        openForm();
        fill("    ", "at" + uid(), PASS, "SALES_STAFF");
        submit($(SAVE));
        assertError("Họ tên không được để trống");
    }

    @Test
    @DisplayName("TC08 - Sửa họ tên và vai trò")
    void updateAccount() {
        String u = create("SALES_STAFF");
        edit(u);
        type("#accountModal input[name=fullName]", "Đã Đổi Tên");
        select("#accountModal select[name=role]", "ADMIN (Admin)");
        submit($(SAVE));
        assertSuccess("Đã cập nhật");
        String text = row("table", u).getText();
        assertTrue(text.contains("Đã Đổi Tên") && text.contains("ADMIN"), "Dữ liệu chưa cập nhật: " + text);
    }

    @Test
    @DisplayName("TC09 - Đổi mật khẩu")
    void changePassword() {
        String u = create("SALES_STAFF");
        edit(u);
        type("#accountModal input[name=newPassword]", "abcdef1");
        submit($(SAVE));
        assertSuccess("Đã cập nhật");
        login(u, PASS);
        assertFalse(loggedIn(), "Mật khẩu cũ vẫn dùng được");
        login(u, "abcdef1");
        assertTrue(loggedIn(), "Mật khẩu mới không dùng được");
    }

    @Test
    @DisplayName("TC10 - Khóa rồi mở khóa tài khoản")
    void lockAndUnlock() {
        String u = create("SALES_STAFF");
        toggleLock(u);
        assertSuccess(u);
        login(u, PASS);
        assertFalse(loggedIn(), "Tài khoản bị khóa vẫn đăng nhập được");
        asAdmin();
        toggleLock(u);
        login(u, PASS);
        assertTrue(loggedIn(), "Mở khóa xong vẫn không đăng nhập được");
    }

    @Test
    @DisplayName("TC11 - Không được tự khóa mình")
    void cannotLockSelf() {
        asAdmin();
        toggleLock("admin.nam");
        assertError("Không thể tự khóa");
    }

    @Test
    @DisplayName("TC12 - Nhân viên không vào được quản lý tài khoản")
    void staffForbidden() {
        asStaff();
        open("/admin/accounts");
        assertTrue(pageText().contains("403"), "Nhân viên truy cập được trang Admin");
    }

    @Test
    @DisplayName("TC13 - Chưa đăng nhập bị chuyển về trang đăng nhập")
    void anonymousRedirected() {
        open("/admin/accounts");
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    @DisplayName("TC14 - Khóa tài khoản đang đăng nhập phải chặn phiên")
    @Bug(id = "BUG-01", title = "Tài khoản bị khóa vẫn dùng tiếp được phiên đang đăng nhập",
        preconditions = "Có tài khoản nhân viên đang đăng nhập ở trình duyệt thứ hai.",
        steps = {"Nhân viên đăng nhập.", "Admin khóa tài khoản đó.", "Nhân viên mở trang Tồn kho."},
        expected = "Phiên bị hủy, chuyển về trang đăng nhập.",
        impact = "Cao: người bị khóa vẫn xem dữ liệu và bán hàng cho đến khi tự đăng xuất.")
    void lockedSessionMustEnd() {
        String u = create("SALES_STAFF");
        WebDriver staff = newDriver();
        try {
            login(staff, u, PASS);
            toggleLock(u);
            staff.get(baseUrl() + "/inventory");
            assertTrue(staff.getCurrentUrl().contains("/login"),
                "Tài khoản đã khóa vẫn mở được " + staff.getCurrentUrl());
        } finally {
            staff.quit();
        }
    }

    @Test
    @DisplayName("TC15 - Admin không được tự hạ quyền của mình")
    @Bug(id = "BUG-02", title = "Admin tự đổi vai trò của mình thành SALES_STAFF",
        preconditions = "Đăng nhập bằng một tài khoản Admin.",
        steps = {"Mở Quản lý tài khoản.", "Bấm Sửa ở chính tài khoản đang dùng.", "Chọn SALES_STAFF và lưu."},
        expected = "Hệ thống từ chối, tương tự quy tắc không được tự khóa.",
        impact = "Cao: có thể làm hệ thống không còn Admin nào.")
    void cannotDemoteSelf() {
        String u = create("ADMIN");
        login(u, PASS);
        edit(u);
        select("#accountModal select[name=role]", "SALES_STAFF (Nhân viên bán hàng)");
        submit($(SAVE));
        assertTrue(successText().isEmpty(), "Hệ thống cho phép tự hạ quyền: '" + successText() + "'");
    }

    @Test
    @DisplayName("TC16 - Username dài hơn 50 ký tự")
    @Bug(id = "BUG-03", title = "Username quá 50 ký tự gây lỗi 500",
        preconditions = "Đăng nhập Admin.",
        steps = {"Mở form Tạo tài khoản.", "Nhập username hơn 50 ký tự, các trường khác hợp lệ.", "Bấm Tạo tài khoản."},
        expected = "Hiển thị thông báo lỗi hoặc ô nhập giới hạn 50 ký tự.",
        impact = "Trung bình: người dùng thấy trang lỗi hệ thống.")
    void longUsername() {
        asAdmin();
        openForm();
        fill("Test", "u".repeat(30) + uid() + "x".repeat(21), PASS, "SALES_STAFF");
        submit($(SAVE));
        assertFalse(serverError(), "Hiện trang lỗi 500 (Whitelabel Error Page)");
    }
}
