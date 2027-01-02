package lapstore.autotest.dangnhap;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.autotest.BaseSeleniumAutoTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

@DisplayName("Selenium UI Test — feature/dang-nhap-phan-quyen (UC001)")
class DangNhapSeleniumAutoTest extends BaseSeleniumAutoTest {

    @Test
    @DisplayName("UI-AUTH-01: Nut dien nhanh demo-chip va nut an/hien mat khau (togglePassword) hoat dong")
    void demoChipAndTogglePasswordWork() {
        open("/login");

        waitClickable(By.xpath("//button[contains(@class,'demo-chip') and contains(.,'admin.nam')]")).click();
        pause();
        assertThat(driver.findElement(By.id("username")).getAttribute("value")).isEqualTo("admin.nam");
        assertThat(driver.findElement(By.id("password")).getAttribute("value")).isEqualTo("123456");

        WebElement passwordInput = driver.findElement(By.id("password"));
        assertThat(passwordInput.getAttribute("type")).isEqualTo("password");

        waitClickable(By.cssSelector("button.input-icon-right-btn")).click();
        pause();
        assertThat(passwordInput.getAttribute("type")).isEqualTo("text");

        waitClickable(By.cssSelector("button.input-icon-right-btn")).click();
        pause();
        assertThat(passwordInput.getAttribute("type")).isEqualTo("password");
    }

    @Test
    @DisplayName("UI-AUTH-02: Dang nhap thanh cong voi ADMIN va dang xuat sach phien")
    void adminLoginAndLogoutSucceed() {
        loginAs("admin.nam", "123456");
        assertThat(driver.getCurrentUrl()).contains("/products/search");

        logout();
        assertThat(waitVisible(By.cssSelector(".alert-success")).getText())
            .contains("Bạn đã đăng xuất khỏi hệ thống.");
    }

    @Test
    @DisplayName("UI-AUTH-03: Dang nhap that bai khi sai mat khau")
    void wrongPasswordShowsErrorAlert() {
        open("/login");
        waitVisible(By.id("username")).sendKeys("admin.nam");
        waitVisible(By.id("password")).sendKeys("sai_mat_khau");
        pause();
        waitClickable(By.cssSelector("button[type='submit']")).click();

        assertThat(driver.getCurrentUrl()).contains("/login?error");
        assertThat(waitVisible(By.cssSelector(".alert-error")).getText())
            .contains("Tên đăng nhập hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.");
    }

    @Test
    @DisplayName("UI-AUTH-04: Chan dang nhap voi tai khoan bi khoa (tuan.dm)")
    void lockedAccountCannotLogin() {
        open("/login");
        waitVisible(By.id("username")).sendKeys("tuan.dm");
        waitVisible(By.id("password")).sendKeys("123456");
        pause();
        waitClickable(By.cssSelector("button[type='submit']")).click();

        assertThat(driver.getCurrentUrl()).contains("/login?error");
        assertThat(waitVisible(By.cssSelector(".alert-error")).getText())
            .contains("Tên đăng nhập hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.");
    }

    @Test
    @DisplayName("UI-AUTH-05: Phan quyen chan SALES_STAFF truy cap /admin/reports (403)")
    void salesStaffIsBlockedFromAdminReports() {
        loginAs("nv.minhanh", "123456");
        open("/admin/reports");

        String bodyText = driver.findElement(By.tagName("body")).getText();
        assertThat(bodyText).containsAnyOf("403", "không có quyền", "Không có quyền");
    }
}
