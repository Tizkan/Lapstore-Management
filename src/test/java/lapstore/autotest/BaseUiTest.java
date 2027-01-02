package lapstore.autotest;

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
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Lớp cha: mở trình duyệt, đăng nhập và các thao tác dùng chung. Ứng dụng phải đang chạy. */
@Tag("autotest")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(EvidenceExtension.class)
abstract class BaseUiTest {

    static final String BASE = System.getProperty("base.url", "http://localhost:8080");
    static final String PASS = "123456";
    private static final AtomicInteger SEQ = new AtomicInteger();

    WebDriver driver;

    static WebDriver newDriver() {
    boolean isCI = "true".equalsIgnoreCase(System.getenv("CI"));
    boolean headless = Boolean.getBoolean("headless") || isCI;

    if ("edge".equalsIgnoreCase(System.getProperty("browser"))) {
        EdgeOptions o = new EdgeOptions();
        o.addArguments("--window-size=1400,900", "--inprivate");

        if (headless) {
            o.addArguments(
                "--headless=new",
                "--no-sandbox",
                "--disable-dev-shm-usage"
            );
        }
        return new EdgeDriver(o);
    }

    ChromeOptions o = new ChromeOptions();
    o.addArguments("--window-size=1400,900");
    o.setExperimentalOption("prefs", Map.of(
        "credentials_enable_service", false,
        "profile.password_manager_enabled", false,
        "profile.password_manager_leak_detection", false
    ));

    if (headless) {
        o.addArguments(
            "--headless=new",
            "--no-sandbox",
            "--disable-dev-shm-usage"
        );
    }

    return new ChromeDriver(o);
}

    @BeforeAll
    void startBrowser() {
        driver = newDriver();
    }

    @AfterAll
    void stopBrowser() {
        if (driver != null) driver.quit();
    }

    @BeforeEach
    void cleanSession() {
        open("/login");
        driver.manage().deleteAllCookies();
        open("/login");
    }

    // ---------- điều hướng, chờ ----------
    static WebDriverWait waitOn(WebDriver d) {
        return new WebDriverWait(d, Duration.ofSeconds(10));
    }

    void open(String path) {
        driver.get(BASE + path);
    }

    Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    WebElement $(String css) {
        return waitOn(driver).until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css)));
    }

    List<WebElement> all(String css) {
        return driver.findElements(By.cssSelector(css));
    }

    void type(String css, String value) {
        WebElement e = $(css);
        e.clear();
        e.sendKeys(value);
    }

    void select(String css, String visibleText) {
        new Select($(css)).selectByVisibleText(visibleText);
    }

    void scrollTo(WebElement e) {
        js("arguments[0].scrollIntoView({block:'center'});", e);
    }

    /** Click rồi chờ trang mới tải xong. */
    static void submit(WebDriver d, WebElement button) {
        WebElement old = d.findElement(By.tagName("html"));
        ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block:'center'});", button);
        waitOn(d).until(ExpectedConditions.elementToBeClickable(button)).click();
        waitForReload(d, old);
    }

    static void waitForReload(WebDriver d, WebElement oldPage) {
        waitOn(d).until(ExpectedConditions.stalenessOf(oldPage));
        waitOn(d).until(x -> "complete".equals(((JavascriptExecutor) x).executeScript("return document.readyState")));
    }

    void submit(WebElement button) {
        submit(driver, button);
    }

    /** Nút có hộp thoại confirm(): bấm OK rồi chờ tải lại. */
    void confirmClick(WebElement button) {
        WebElement old = driver.findElement(By.tagName("html"));
        scrollTo(button);
        button.click();
        waitOn(driver).until(ExpectedConditions.alertIsPresent()).accept();
        waitForReload(driver, old);
    }

    // ---------- đăng nhập ----------
    static void login(WebDriver d, String user, String password) {
        d.get(BASE + "/login");
        d.findElement(By.id("username")).sendKeys(user);
        d.findElement(By.id("password")).sendKeys(password);
        submit(d, d.findElement(By.cssSelector("button[type=submit]")));
    }

    void login(String user, String password) {
        driver.manage().deleteAllCookies();
        login(driver, user, password);
    }

    void asAdmin() { login("admin.nam", PASS); }

    void asStaff() { login("nv.minhanh", PASS); }

    boolean loggedIn() {
        return !driver.getCurrentUrl().contains("/login");
    }

    // ---------- kiểm tra kết quả ----------
    String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    boolean serverError() {
        String t = pageText();
        return t.contains("Whitelabel Error Page") || t.contains("status=500");
    }

    String successText() {
        return textOf(".alert-success");
    }

    String errorText() {
        return textOf(".alert-error");
    }

    private String textOf(String css) {
        List<WebElement> l = all(css);
        return l.isEmpty() ? "" : l.get(0).getText();
    }

    void assertSuccess(String part) {
        assertTrue(successText().contains(part),
            "Mong đợi thông báo thành công chứa '" + part + "'. Thực tế: success='" + successText()
                + "', error='" + errorText() + "', serverError=" + serverError());
    }

    void assertError(String part) {
        assertTrue(errorText().contains(part),
            "Mong đợi thông báo lỗi chứa '" + part + "'. Thực tế: error='" + errorText()
                + "', success='" + successText() + "', serverError=" + serverError());
    }

    /** true nếu trình duyệt (HTML5 validation) chặn không cho gửi form. */
    boolean invalidInput(String css) {
        return !(Boolean) js("return arguments[0].checkValidity();", $(css));
    }

    /** Gỡ validation phía trình duyệt để kiểm tra validation phía server. */
    void removeClientValidation() {
        js("document.querySelectorAll('form').forEach(f => f.noValidate = true);");
    }

    static String uid() {
        return Long.toString(System.currentTimeMillis() % 10_000_000L) + SEQ.incrementAndGet();
    }

    // ---------- tạo dữ liệu dùng chung (cần đăng nhập Admin) ----------
    WebElement row(String tableCss, String cellText) {
        return waitOn(driver).until(ExpectedConditions.presenceOfElementLocated(By.xpath(
            "//" + tableCss + "//tbody/tr[.//*[normalize-space(text())='" + cellText + "']]")));
    }

    boolean hasRow(String cellText) {
        return !driver.findElements(By.xpath("//tbody/tr[.//*[normalize-space(text())='" + cellText + "']]")).isEmpty();
    }

    void openProductForm() {
        open("/admin/products");
        $(".page-header button.btn-primary").click();
        $("#productModal input[name=code]");
    }

    void fillProduct(String code, String name, String category, String price, String warranty) {
        type("#productModal input[name=code]", code);
        type("#productModal input[name=name]", name);
        select("#catSelect", category);
        select("#productModal select[name=manufacturerId]", "Samsung");
        type("#productModal input[name=sellingPrice]", price);
        type("#productModal input[name=warrantyMonths]", warranty);
    }

    void saveProduct() {
        submit($("#productModal .modal-footer button[type=submit]"));
    }

    /** Tạo sản phẩm riêng cho test (loại Bàn phím) để không làm bẩn dữ liệu mẫu. */
    String createProduct() {
        String code = "AT" + uid();
        openProductForm();
        fillProduct(code, "Auto Test " + code, "Bàn phím", "500000", "12");
        saveProduct();
        assertSuccess(code);
        return code;
    }

    void selectImportProduct(String code) {
        Select s = new Select($("#importProductSelect"));
        s.getOptions().stream().filter(o -> o.getText().startsWith(code + " ")).findFirst()
            .orElseThrow(() -> new AssertionError("Không thấy sản phẩm " + code + " trong phiếu nhập")).click();
    }

    void importStock(String code, String qty, String cost, String note) {
        open("/inventory");
        selectImportProduct(code);
        type("input[name=quantity]", qty);
        type("input[name=unitCost]", cost);
        type("input[name=note]", note);
        submit($("form[action$='/admin/imports'] button[type=submit]"));
    }

    int stockOf(String code) {
        return Integer.parseInt(row("table[@id='stockTable']", code).findElement(By.xpath("./td[3]/span[1]")).getText().trim());
    }
}
