package lapstore.autotest.common;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Lớp kiểm thử UI cơ sở: tự khởi động ứng dụng Spring Boot (RANDOM_PORT) với H2 tách biệt,
 * mở trình duyệt (tự bật headless trên CI), hỗ trợ đăng nhập và các thao tác dùng chung.
 * Có thể trỏ vào server đang chạy sẵn bằng {@code -Dbase.url=http://localhost:8080}.
 */
@Tag("autotest")
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.datasource.url=jdbc:h2:mem:lapstore_ui_autotest;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(EvidenceExtension.class)
public abstract class BaseUiTest {

    protected static final String PASS = "123456";
    private static final AtomicInteger SEQ = new AtomicInteger();

    @LocalServerPort
    protected int port;

    protected WebDriver driver;

    protected static WebDriver newDriver() {
        boolean headless = Boolean.getBoolean("headless")
            || Boolean.parseBoolean(System.getProperty("selenium.headless", "false"))
            || "true".equalsIgnoreCase(System.getenv("CI"));
        if ("edge".equalsIgnoreCase(System.getProperty("browser"))) {
            EdgeOptions options = new EdgeOptions();
            options.addArguments("--window-size=1400,900", "--inprivate");
            if (headless) {
                options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
            }
            return new EdgeDriver(options);
        }
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900", "--remote-allow-origins=*", "--disable-notifications");
        // Tắt popup "mật khẩu bị lộ" của Chrome vì nó che mất trang
        options.setExperimentalOption("prefs", Map.of(
            "credentials_enable_service", false,
            "profile.password_manager_enabled", false,
            "profile.password_manager_leak_detection", false));
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
        }
        return new ChromeDriver(options);
    }

    @BeforeAll
    void startBrowser() {
        driver = newDriver();
    }

    @AfterAll
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void cleanSession() {
        open("/login");
        driver.manage().deleteAllCookies();
        open("/login");
    }

    protected String baseUrl() {
        String configured = System.getProperty("base.url");
        if (configured != null && !configured.isBlank()) {
            return configured;
        }
        return "http://localhost:" + port;
    }

    // ---------- điều hướng, chờ ----------
    protected static WebDriverWait waitOn(WebDriver d) {
        return new WebDriverWait(d, Duration.ofSeconds(10));
    }

    protected void open(String path) {
        driver.get(baseUrl() + path);
    }

    protected Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    protected WebElement $(String css) {
        return waitOn(driver).until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css)));
    }

    protected List<WebElement> all(String css) {
        return driver.findElements(By.cssSelector(css));
    }

    protected void type(String css, String value) {
        WebElement e = $(css);
        e.clear();
        e.sendKeys(value);
    }

    protected void select(String css, String visibleText) {
        new Select($(css)).selectByVisibleText(visibleText);
    }

    protected void scrollTo(WebElement e) {
        js("arguments[0].scrollIntoView({block:'center'});", e);
    }

    /** Click rồi chờ trang mới tải xong. */
    protected static void submit(WebDriver d, WebElement button) {
        WebElement old = d.findElement(By.tagName("html"));
        ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block:'center'});", button);
        waitOn(d).until(ExpectedConditions.elementToBeClickable(button)).click();
        waitForReload(d, old);
    }

    protected static void waitForReload(WebDriver d, WebElement oldPage) {
        waitOn(d).until(x -> {
            try {
                oldPage.isEnabled();
                return false;
            } catch (StaleElementReferenceException ex) {
                return true;
            } catch (WebDriverException ex) {
                String msg = ex.getMessage();
                if (msg != null && (msg.contains("does not belong to the document")
                        || msg.contains("stale element"))) {
                    return true;
                }
                throw ex;
            }
        });
        waitOn(d).until(x -> "complete".equals(((JavascriptExecutor) x).executeScript("return document.readyState")));
    }

    protected void submit(WebElement button) {
        submit(driver, button);
    }

    /** Nút có hộp thoại confirm(): bấm OK rồi chờ tải lại. */
    protected void confirmClick(WebElement button) {
        WebElement old = driver.findElement(By.tagName("html"));
        scrollTo(button);
        waitOn(driver).until(ExpectedConditions.elementToBeClickable(button)).click();
        waitOn(driver).until(ExpectedConditions.alertIsPresent()).accept();
        waitForReload(driver, old);
    }

    // ---------- đăng nhập ----------
    protected void login(WebDriver d, String user, String password) {
        d.get(baseUrl() + "/login");
        WebElement userInput = waitOn(d).until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
        userInput.clear();
        userInput.sendKeys(user);
        WebElement passInput = d.findElement(By.id("password"));
        passInput.clear();
        passInput.sendKeys(password);
        submit(d, d.findElement(By.cssSelector("button[type=submit]")));
    }

    protected void login(String user, String password) {
        driver.manage().deleteAllCookies();
        login(driver, user, password);
    }

    protected void asAdmin() {
        login("admin.nam", PASS);
    }

    protected void asStaff() {
        login("nv.minhanh", PASS);
    }

    protected boolean loggedIn() {
        return !driver.getCurrentUrl().contains("/login");
    }

    // ---------- kiểm tra kết quả ----------
    protected String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    protected boolean serverError() {
        String t = pageText();
        return t.contains("Whitelabel Error Page") || t.contains("status=500");
    }

    protected String successText() {
        return textOf(".alert-success");
    }

    protected String errorText() {
        return textOf(".alert-error");
    }

    private String textOf(String css) {
        List<WebElement> l = all(css);
        return l.isEmpty() ? "" : l.get(0).getText();
    }

    protected void assertSuccess(String part) {
        assertTrue(successText().contains(part),
            "Mong đợi thông báo thành công chứa '" + part + "'. Thực tế: success='" + successText()
                + "', error='" + errorText() + "', serverError=" + serverError());
    }

    protected void assertError(String part) {
        assertTrue(errorText().contains(part),
            "Mong đợi thông báo lỗi chứa '" + part + "'. Thực tế: error='" + errorText()
                + "', success='" + successText() + "', serverError=" + serverError());
    }

    /** true nếu trình duyệt (HTML5 validation) chặn không cho gửi form. */
    protected boolean invalidInput(String css) {
        return !(Boolean) js("return arguments[0].checkValidity();", $(css));
    }

    /** Gỡ validation phía trình duyệt để kiểm tra validation phía server. */
    protected void removeClientValidation() {
        js("document.querySelectorAll('form').forEach(f => f.noValidate = true);");
    }

    protected static String uid() {
        return Long.toString(System.currentTimeMillis() % 10_000_000L) + SEQ.incrementAndGet();
    }

    // ---------- tạo dữ liệu dùng chung (cần đăng nhập Admin) ----------
    protected WebElement row(String tableCss, String cellText) {
        return waitOn(driver).until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "//" + tableCss + "//tbody/tr[.//*[normalize-space(text())='" + cellText + "']]")));
    }

    protected boolean hasRow(String cellText) {
        return !driver.findElements(By.xpath("//tbody/tr[.//*[normalize-space(text())='" + cellText + "']]")).isEmpty();
    }

    protected void openProductForm() {
        open("/admin/products");
        $(".page-header button.btn-primary").click();
        $("#productModal input[name=code]");
    }

    protected void fillProduct(String code, String name, String category, String price, String warranty) {
        type("#productModal input[name=code]", code);
        type("#productModal input[name=name]", name);
        select("#catSelect", category);
        select("#productModal select[name=manufacturerId]", "Samsung");
        type("#productModal input[name=sellingPrice]", price);
        type("#productModal input[name=warrantyMonths]", warranty);
    }

    protected void saveProduct() {
        submit($("#productModal .modal-footer button[type=submit]"));
    }

    /** Tạo sản phẩm riêng cho test (loại Bàn phím) để không làm bẩn dữ liệu mẫu. */
    protected String createProduct() {
        String code = "AT" + uid();
        openProductForm();
        fillProduct(code, "Auto Test " + code, "Bàn phím", "500000", "12");
        saveProduct();
        assertSuccess(code);
        return code;
    }

    protected void selectImportProduct(String code) {
        Select s = new Select($("#importProductSelect"));
        s.getOptions().stream().filter(o -> o.getText().startsWith(code + " ")).findFirst()
            .orElseThrow(() -> new AssertionError("Không thấy sản phẩm " + code + " trong phiếu nhập")).click();
    }

    protected void importStock(String code, String qty, String cost, String note) {
        open("/inventory");
        selectImportProduct(code);
        type("input[name=quantity]", qty);
        type("input[name=unitCost]", cost);
        type("input[name=note]", note);
        submit($("form[action$='/admin/imports'] button[type=submit]"));
    }

    protected int stockOf(String code) {
        return Integer.parseInt(
            row("table[@id='stockTable']", code).findElement(By.xpath("./td[3]/span[1]")).getText().trim());
    }
}
