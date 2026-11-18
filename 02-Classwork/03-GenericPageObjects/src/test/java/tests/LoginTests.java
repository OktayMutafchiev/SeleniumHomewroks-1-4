package tests;

import base.BaseTest;
import components.Header;
import data.LoginFromData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.LoginPage;

import java.time.Duration;

public class LoginTests extends BaseTest {
    private static final String CITIZEN_EMAIL = "john@example.com";
    private static final String PASSWORD = "password123";

    private LoginPage loginPage;
    private Header header;

    @BeforeEach
    void openLoginPage() {
        loginPage = new LoginPage(driver, wait, BASE_URL).open();
        header = new Header(driver, wait);
    }

    @Test
    void sessionCanBeRestoredInSecondBrowser() {
        var loginData = new LoginFromData(CITIZEN_EMAIL, PASSWORD);
        loginPage.fillForm(loginData);
        loginPage.submitForm();

        wait.until(ExpectedConditions.urlContains("/dashboard"));

        //Read the accessToken and user from localStorage:
        JavascriptExecutor js = (JavascriptExecutor) driver;

        String accessToken = (String) js.executeScript(
                "return localStorage.getItem('accessToken');"
        );

        String user = (String) js.executeScript(
                "return localStorage.getItem('user');"
        );

        //Validate that the accessToken and user are not null or empty:
        Assertions.assertNotNull(accessToken);
        Assertions.assertFalse(accessToken.isBlank());

        Assertions.assertNotNull(user);
        Assertions.assertFalse(user.isBlank());

        //Open a second browser:
        WebDriver secondDriver = new ChromeDriver();

        try {
            secondDriver.get(BASE_URL);

            //Write the values into the second browsers localStorage:
            JavascriptExecutor secondJs =
                    (JavascriptExecutor) secondDriver;

            secondJs.executeScript(
                    "localStorage.setItem('accessToken', arguments[0]);",
                    accessToken
            );

            secondJs.executeScript(
                    "localStorage.setItem('user', arguments[0]);",
                    user
            );

            //Refresh the page to restore the session:
            secondDriver.navigate().refresh();

            //Wait until the dashboard is displayed:
            WebDriverWait secondWait =
                    new WebDriverWait(secondDriver, Duration.ofSeconds(10));

            secondWait.until(
                    ExpectedConditions.urlContains("/dashboard")
            );

            //Verify that the login page is not displayed:
            Assertions.assertFalse(
                    secondDriver.getCurrentUrl().contains("/login"),
                    "Login page is displayed instead of restored session"
            );
        } finally {
            secondDriver.quit();
        }

    }

    @Test
    void citizenLogsInSuccessfully() {
        var loginData = new LoginFromData(CITIZEN_EMAIL, PASSWORD);
        loginPage.fillForm(loginData);
        loginPage.submitForm();

        wait.until(ExpectedConditions.urlContains("/dashboard"));
        Assertions.assertTrue(header.isDisplayed(), "Header is not displayed after login");
        Assertions.assertEquals("CITIZEN", header.getUserRole(), "Wrong role in the user menu");

        header.logout();
        Assertions.assertTrue(loginPage.isLoginButtonDisplayed(), "Login page is not shown after logout");
    }

    @Test
    void wrongPasswordShowsError() {
        var loginData = new LoginFromData(CITIZEN_EMAIL, "wrongPassword");
        loginPage.fillForm(loginData);
        loginPage.submitForm();

        Assertions.assertFalse(loginPage.getErrorMessage().isBlank(), "Error message is empty");
        Assertions.assertTrue(driver.getCurrentUrl().contains("/login"), "User left the login page");
    }
}
