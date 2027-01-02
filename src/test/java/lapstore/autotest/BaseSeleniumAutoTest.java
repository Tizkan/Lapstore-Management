package lapstore.autotest;

import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestInstance;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@Tag("autotest")
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.datasource.url=jdbc:h2:mem:lapstore_selenium_auto;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseSeleniumAutoTest {

    @LocalServerPort
    protected int port;

    protected WebDriver driver;
    protected WebDriverWait wait;

    private final long slowMoMs = Long.getLong("selenium.slowMoMs", 300L);

    @BeforeAll
    void initBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1366,900");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-notifications");
        options.setExperimentalOption("prefs", Map.of(
            "credentials_enable_service", false,
            "profile.password_manager_enabled", false,
            "profile.password_manager_leak_detection", false
        ));
        boolean headless = Boolean.parseBoolean(System.getProperty("selenium.headless", "false"))
                || "true".equalsIgnoreCase(System.getenv("CI"));
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
        }
        this.driver = new ChromeDriver(options);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @BeforeEach
    void resetSession() {
        driver.manage().deleteAllCookies();
    }

    @AfterAll
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected String url(String path) {
        return "http://localhost:" + port + path;
    }

    protected void open(String path) {
        driver.get(url(path));
        pause();
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void loginAs(String username, String password) {
        open("/login");
        WebElement userInput = waitVisible(By.id("username"));
        userInput.clear();
        userInput.sendKeys(username);
        WebElement passInput = waitVisible(By.id("password"));
        passInput.clear();
        passInput.sendKeys(password);
        pause();
        waitClickable(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/products/search"));
        pause();
    }

    protected void logout() {
        WebElement logoutBtn = waitClickable(By.cssSelector("button.btn-logout"));
        logoutBtn.submit();
        wait.until(ExpectedConditions.urlContains("/login?logout"));
        pause();
    }

    protected void pause() {
        if (slowMoMs <= 0) {
            return;
        }
        try {
            Thread.sleep(slowMoMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
