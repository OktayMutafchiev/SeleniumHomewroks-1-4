package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


public class RequestDetailPage extends BasePage {

    private static final By ATTACHMENT = By.xpath("//img[@alt='pothole.png']");

    public RequestDetailPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isAttachmentDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(ATTACHMENT)
        ).isDisplayed();
    }
}
