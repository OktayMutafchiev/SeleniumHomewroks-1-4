package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RequestDetailPage extends BasePage {
    private static final By TITLE = By.cssSelector("h5.MuiTypography-h5");
    private static final By REQUEST_ID = By.xpath("//p[starts-with(normalize-space(.), 'Request ID:')]");
    private static final By PRIORITY = By.xpath("//span[contains(@class,'MuiChip-label') and normalize-space()='HIGH']");
    private static final By STATUS = By.xpath("//span[contains(@class,'MuiChip-label') and normalize-space()='SUBMITTED']");
    private static final By COMMENTS = By.cssSelector("ul[data-testid='cs-comments-list'] p[data-testid^='cs-comment-content-']");
    private static final By COMMENTS_INPUT_FIELD = By.xpath("//textarea[@name='content']");
    private static final By ADD_COMMENT_BUTTON = By.xpath("//button[@data-testid='cs-request-comment-button']");
    private static final By SUBMIT_COMMENT_BUTTON = By.xpath("//button[@data-testid='cs-comment-submit']");
    private static final By ATTACHMENT = By.xpath("//img[@alt='pothole.png']");

    public RequestDetailPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public void addComment(String comment) {
        click(ADD_COMMENT_BUTTON);
        wait.until(ExpectedConditions.visibilityOfElementLocated(COMMENTS_INPUT_FIELD)).sendKeys(comment);
        click(SUBMIT_COMMENT_BUTTON);
    }

    public String getRequestId() {
        String text = wait.until(
                ExpectedConditions.visibilityOfElementLocated(REQUEST_ID)
        ).getText();

        return text.replace("Request ID:", "").trim();
    }

    public String getRequestTitle() {
        return driver.findElement(TITLE).getText().trim();
    }

    public String getRequestPriority() {
        return driver.findElement(PRIORITY).getText().trim();
    }

    public String getRequestStatus() {
        return driver.findElement(STATUS).getText().trim();
    }

    public boolean checkRequestIdFormat() {
        return getRequestId().matches("REQ-\\d{4}-\\d{6}");
    }

    public boolean isCommentDisplayed(String comment) {
        return wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(COMMENTS)
        ).stream().anyMatch(element ->
                element.getText().trim().equals(comment)
        );
    }

    public boolean isAttachmentDisplayed() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(ATTACHMENT)
        ).isDisplayed();
    }
}
