package lapstore.autotest.dulieumau;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.autotest.BaseSeleniumAutoTest;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

@Disabled("Nhánh feature/du-lieu-mau chưa có controller UI (/login, /admin/accounts, /inventory, /sales/history); chạy sau khi tích hợp lên develop.")
@DisplayName("Selenium UI Test — feature/du-lieu-mau")
class DuLieuMauSeleniumAutoTest extends BaseSeleniumAutoTest {

    @Test
    @DisplayName("UI-SEED-01: Co san 3 tai khoan mau trong trang Quan ly tai khoan")
    void seededAccountsAppearInAccountPage() {
        loginAs("admin.nam", "123456");
        open("/admin/accounts");

        String pageText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(pageText).contains("admin.nam", "nv.minhanh", "tuan.dm");
    }

    @Test
    @DisplayName("UI-SEED-02: Co san san pham mau va ton kho mau tren giao dien")
    void seededProductsAndInventoryAppear() {
        loginAs("admin.nam", "123456");
        open("/inventory");

        String inventoryText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(inventoryText).contains("SP-001", "SP-005", "SP-008");
    }

    @Test
    @DisplayName("UI-SEED-03: Co san 5 hoa don mau HD0001-HD0005 trong Lich su ban hang")
    void seededFiveInvoicesAppearInHistory() {
        loginAs("admin.nam", "123456");
        open("/sales/history");

        String historyText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(historyText)
            .contains("HD0001", "HD0002", "HD0003", "HD0004", "HD0005")
            .contains("Nguyễn Văn Minh", "Trần Quốc Bảo", "Phạm Thị Lan");
    }
}
