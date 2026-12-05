package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class MyRequestsPage extends BasePage {

    //    private static final By FIRST_ROW_TITLE = By.xpath("(//*[@data-field='title'])[2]");
//    private static final By FIRST_ROW_PRIORITY = By.xpath("(//*[@data-field='priority'])[2]");
//    private static final By FIRST_ROW_STATUS = By.xpath("(//*[@data-field='status'])[2]");
    private static final By TABLE_ROWS = By.xpath("//div[@role='row'][@data-rowindex]");
    //public static final String ROWS_LOCATOR_BY_FIELD_NAME = ".//div[@fieldName='%s']";
    public static final String ROWS_LOCATOR_BY_FIELD_NAME = ".//*[@data-field='%s']";

    //    public WebElement getRowByIndex(int index) {
//        List<WebElement> elementsFound = driver.findElements(By.xpath(TABLE_ROWS + "[%s]".formatted(index)));
//        return elementsFound.stream().findFirst().orElseThrow();
//    }
    public WebElement getRowByIndex(int index) {
        By rowLocator = By.xpath(
                "(//div[@role='row'][@data-rowindex])[" + (index + 1) + "]"
        );

        return driver.findElement(rowLocator);
    }

    public WebElement getCellByFieldName(WebElement row, String fieldName) {
        List<WebElement> elementsFound = row.findElements(By.xpath(ROWS_LOCATOR_BY_FIELD_NAME.formatted(fieldName)));
        return elementsFound.stream().findFirst().orElseThrow();
    }

    public WebElement getCellByFieldName(int rowIndex, String fieldName) {
        WebElement row = getRowByIndex(rowIndex);
        return getCellByFieldName(row, fieldName);
    }

    public String getLatestRequestTitle() {
        return getCellByFieldName(0, "title").getText();
    }

    public String getLatestRequestPriority() {
        return getCellByFieldName(0, "priority").getText();
    }

    public String getLatestRequestStatus() {
        return getCellByFieldName(0, "status").getText();
    }

    public RequestDetailPage openLatestRequest() {
        getCellByFieldName(0, "title").click();
        return new RequestDetailPage(driver, wait);
    }

    public MyRequestsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }
}