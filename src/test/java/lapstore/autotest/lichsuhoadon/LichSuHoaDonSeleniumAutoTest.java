package lapstore.autotest.lichsuhoadon;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.autotest.BaseSeleniumAutoTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

@DisplayName("Selenium UI Test — feature/lich-su-hoa-don (UC010)")
class LichSuHoaDonSeleniumAutoTest extends BaseSeleniumAutoTest {

    @Test
    @DisplayName("UI-HIST-01: Tim kiem hoa don theo ma HD0001 va dat lai bo loc")
    void searchInvoiceByCodeAndResetFilter() {
        loginAs("admin.nam", "123456");
        open("/sales/history");

        WebElement kw = waitVisible(By.name("keyword"));
        kw.clear();
        kw.sendKeys("HD0001");
        pause();
        waitClickable(By.cssSelector("button[type='submit'].btn-primary")).click();
        pause();

        String tableText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(tableText).contains("HD0001").doesNotContain("HD0002");

        waitClickable(By.cssSelector("a.btn-outline")).click();
        pause();
        String resetTableText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(resetTableText).contains("HD0001", "HD0002", "HD0003");
    }

    @Test
    @DisplayName("UI-HIST-02: Bao loi khi loc Tu ngay lon hon Den ngay")
    void invalidDateRangeShowsErrorAlert() {
        loginAs("admin.nam", "123456");
        open("/sales/history?fromDate=2026-12-31&toDate=2026-12-01");

        assertThat(waitVisible(By.cssSelector(".alert-error")).getText())
            .contains("Ngày bắt đầu không được sau ngày kết thúc.");
    }

    @Test
    @DisplayName("UI-HIST-03: Mo trang Chi tiet hoa don (che do chi doc)")
    void openInvoiceDetailPage() {
        loginAs("admin.nam", "123456");
        open("/sales/history");

        waitClickable(By.cssSelector("a.action-btn.action-edit")).click();
        pause();

        assertThat(driver.getCurrentUrl()).contains("/sales/history/");
        assertThat(waitVisible(By.cssSelector("main.page-content")).getText()).contains("HD");
    }
}
