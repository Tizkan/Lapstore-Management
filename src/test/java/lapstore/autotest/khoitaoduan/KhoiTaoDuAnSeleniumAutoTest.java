package lapstore.autotest.khoitaoduan;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import lapstore.autotest.BaseSeleniumAutoTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

@DisplayName("Selenium UI Test — feature/khoi-tao-du-an")
class KhoiTaoDuAnSeleniumAutoTest extends BaseSeleniumAutoTest {

    @Test
    @DisplayName("UI-INIT-01: Trang /login hien thi dung tieu de, CSS va thanh phan giao dien Lapstore")
    void loginPageLoadsLayoutAndCss() {
        open("/login");

        assertThat(driver.getTitle()).contains("Lapstore");
        assertThat(waitVisible(By.className("login-title")).getText()).contains("Đăng nhập hệ thống");
        List<WebElement> stylesheets = driver.findElements(By.cssSelector("link[rel='stylesheet']"));
        assertThat(stylesheets).isNotEmpty();
        assertThat(stylesheets.get(0).getAttribute("href")).contains("/css/lapstore.css");
    }

    @Test
    @DisplayName("UI-INIT-02: Khung layout chung hien thi du 10 muc Sidebar cho ADMIN")
    void adminSeesFullSidebarAndTopbar() {
        loginAs("admin.nam", "123456");

        List<WebElement> navItems = driver.findElements(By.cssSelector(".sidebar .nav-item"));
        assertThat(navItems).hasSize(10);
        assertThat(waitVisible(By.className("topbar-subtitle")).getText()).contains("Lapstore");
        assertThat(waitVisible(By.className("role-chip")).getText()).isNotBlank();
    }

    @Test
    @DisplayName("UI-INIT-03: Khung layout chung an menu quan tri (/admin/**) cho SALES_STAFF")
    void salesStaffSeesOnlySalesSidebarItems() {
        loginAs("nv.minhanh", "123456");

        List<WebElement> navItems = driver.findElements(By.cssSelector(".sidebar .nav-item"));
        assertThat(navItems).hasSize(5);
        List<String> hrefs = navItems.stream().map(el -> el.getAttribute("href")).toList();
        assertThat(hrefs).noneMatch(href -> href != null && href.contains("/admin/"));
    }

    @Test
    @DisplayName("UI-INIT-04: Chuyen trang qua Sidebar cap nhat dung trang thai activeMenu")
    void sidebarNavigationUpdatesActiveMenu() {
        loginAs("admin.nam", "123456");

        waitClickable(By.cssSelector(".sidebar a[href$='/sales/new']")).click();
        waitVisible(By.id("invoiceForm"));
        pause();
        assertThat(driver.findElement(By.cssSelector(".sidebar a.nav-item.active")).getAttribute("href"))
            .endsWith("/sales/new");

        waitClickable(By.cssSelector(".sidebar a[href$='/sales/history']")).click();
        waitVisible(By.cssSelector("table.data-table"));
        pause();
        assertThat(driver.findElement(By.cssSelector(".sidebar a.nav-item.active")).getAttribute("href"))
            .endsWith("/sales/history");
    }
}
