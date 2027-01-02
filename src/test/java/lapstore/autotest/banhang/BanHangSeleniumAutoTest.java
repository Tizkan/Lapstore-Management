package lapstore.autotest.banhang;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.autotest.BaseSeleniumAutoTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

@DisplayName("Selenium UI Test — feature/ban-hang-hoa-don (UC005)")
class BanHangSeleniumAutoTest extends BaseSeleniumAutoTest {

    @Test
    @DisplayName("UI-SALE-01: Them san pham, tang/giam stepper (+/-) va xoa dong cap nhat tong tien")
    void cartAddStepAndRemoveUpdatesTotal() {
        loginAs("nv.minhanh", "123456");
        open("/sales/new");

        assertThat(waitVisible(By.id("liveStockBadge")).getText()).contains("Tồn kho còn:");
        assertThat(driver.findElement(By.id("itemCountBadge")).getText()).isEqualTo("0 sản phẩm");

        waitClickable(By.cssSelector("button[onclick='addLineItem()']")).click();
        pause();
        assertThat(driver.findElement(By.id("itemCountBadge")).getText()).isEqualTo("1 sản phẩm");
        assertThat(driver.findElement(By.id("grandTotal")).getText()).isNotEqualTo("0 VNĐ");

        waitClickable(By.cssSelector(".qty-stepper button:last-child")).click();
        pause();
        assertThat(driver.findElement(By.id("itemCountBadge")).getText()).isEqualTo("2 sản phẩm");

        waitClickable(By.cssSelector("button.action-danger")).click();
        pause();
        assertThat(driver.findElement(By.id("itemCountBadge")).getText()).isEqualTo("0 sản phẩm");
        assertThat(driver.findElement(By.id("grandTotal")).getText()).isEqualTo("0 VNĐ");
    }

    @Test
    @DisplayName("UI-SALE-02: Chan xac nhan lap hoa don khi gio hang rong")
    void emptyCartShowsWarningAndBlocksSubmit() {
        loginAs("nv.minhanh", "123456");
        open("/sales/new");

        waitVisible(By.name("customerName")).sendKeys("Khách Hàng Test");
        waitVisible(By.name("customerPhone")).sendKeys("0911223344");
        pause();
        waitClickable(By.cssSelector("#invoiceForm button[type='submit']")).click();
        pause();

        WebElement warn = waitVisible(By.id("stockWarn"));
        assertThat(warn.getText()).contains("Hóa đơn chưa có sản phẩm nào");
        assertThat(driver.getCurrentUrl()).contains("/sales/new");
    }

    @Test
    @DisplayName("UI-SALE-03: Lap hoa don thanh cong va kiem tra xuat hien trong Lich su ban hang")
    void createInvoiceSuccessAndAppearsInHistory() {
        loginAs("nv.minhanh", "123456");
        open("/sales/new");

        waitVisible(By.name("customerName")).sendKeys("Lê Hoàng Selenium");
        waitVisible(By.name("customerPhone")).sendKeys("0919887766");
        waitClickable(By.cssSelector("button[onclick='addLineItem()']")).click();
        pause();
        waitClickable(By.cssSelector("#invoiceForm button[type='submit']")).click();
        pause();

        open("/sales/history");
        String historyText = waitVisible(By.cssSelector("table.data-table")).getText();
        assertThat(historyText).contains("Lê Hoàng Selenium", "0919887766");
    }
}
