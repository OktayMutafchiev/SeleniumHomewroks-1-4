package base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Map;

public abstract class BaseTest {
    protected static final String BASE_URL = "http://localhost:5173";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @RegisterExtension
    protected final AfterTestExecutionCallback screenshotExtension = context -> {
        if (context.getExecutionException().isPresent()) {
            takeScreenshot(context.getRequiredTestMethod().getName());
        }
    };

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        //options.addArguments("--headless");
        options.addArguments("--disable-notifications");
        // Disable password manager leak detection to avoid popups during tests!
        options.setExperimentalOption("prefs", Map.of("profile.password_manager_leak_detection", false));



        // Wide enough for the desktop header (narrow windows show the mobile drawer instead).
        options.addArguments("--window-size=1400,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void takeScreenshot(String testName) {

        if (driver == null) {
            return;
        }

        File srcFile = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.FILE);

        Path destFile = Path.of(
                "target",
                "screenshots",
                testName + ".png"
        );

        try {
            Files.createDirectories(destFile.getParent());

            Files.copy(
                    srcFile.toPath(),
                    destFile,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
