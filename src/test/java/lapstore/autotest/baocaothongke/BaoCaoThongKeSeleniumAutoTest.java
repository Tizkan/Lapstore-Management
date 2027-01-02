package lapstore.autotest.baocaothongke;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import lapstore.autotest.BaseSeleniumAutoTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

@DisplayName("Selenium UI Test — feature/bao-cao-thong-ke (UC008)")
class BaoCaoThongKeSeleniumAutoTest extends BaseSeleniumAutoTest {

    @Test
    @DisplayName("UI-RPT-01: Hien thi 3 the KPI va 2 bang ban chay tren tab Doanh thu")
    void revenueTabDisplaysKpisAndTables() {
        loginAs("admin.nam", "123456");
        open("/admin/reports");

        List<WebElement> kpiCards = driver.findElements(By.cssSelector(".kpi-card"));
        assertThat(kpiCards).hasSize(3);
        String pageText = waitVisible(By.cssSelector("main.page-content")).getText();
        assertThat(pageText)
            .contains("Tổng doanh thu", "Số hóa đơn đã lập", "Tổng sản phẩm đã bán")
            .contains("Sản phẩm bán chạy", "Bán chạy theo hãng");
    }

    @Test
    @DisplayName("UI-RPT-02: Bao loi khi loc bao cao doanh thu co Tu ngay lon hon Den ngay")
    void invalidDateRangeOnRevenueReportShowsError() {
        loginAs("admin.nam", "123456");
        open("/admin/reports?type=revenue&fromDate=2026-12-31&toDate=2026-12-01");

        assertThat(waitVisible(By.cssSelector(".alert-error")).getText())
            .contains("Ngày bắt đầu không được sau ngày kết thúc.");
    }

    @Test
    @DisplayName("UI-RPT-03: Chuyen sang tab Hang ton kho hien tai va kiem tra bang ton kho")
    void switchToInventoryReportTab() {
        loginAs("admin.nam", "123456");
        open("/admin/reports");

        waitClickable(By.cssSelector("a.tab-link[href*='type=inventory']")).click();
        pause();

        assertThat(driver.getCurrentUrl()).contains("type=inventory");
        String tableText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(tableText).contains("SP-001").containsAnyOf("Đủ hàng", "Sắp hết hàng");
    }
}
