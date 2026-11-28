package tests;

import base.BaseTest;
import components.Header;
import data.AdditionalDetailsFromData;
import data.BasicInfoFromData;
import data.ContactInformationFromData;
import data.LocationDetailsFromData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import pages.MyRequestsPage;
import pages.RequestDetailPage;
import pages.newRequestPage.*;

public class RequestDetailTests extends BaseTest {
    private LoginPage loginPage;
    private Header header;
    private NewRequestBasicInfoPage newRequestBasicInfoPage;
    private NewRequestAdditionalDetailsPage newRequestAdditionalDetailsPage;
    private NewRequestContactInformationPage newRequestContactInformationPage;
    private NewRequestLocationDetailsPage newRequestLocationDetailsPage;
    private NewRequestReviewAndSubmitPage newRequestReviewAndSubmitPage;
    private MyRequestsPage myRequestsPage;
    private RequestDetailPage requestDetailPage;

    private static final String EMAIL = "john@example.com";
    private static final String PASSWORD = "password123";

    @BeforeEach
    void setupTest() {

        loginPage = new LoginPage(driver, wait, BASE_URL).open();
        header = new Header(driver, wait);
        newRequestBasicInfoPage = new NewRequestBasicInfoPage(driver, wait);
        newRequestAdditionalDetailsPage = new NewRequestAdditionalDetailsPage(driver, wait);
        newRequestLocationDetailsPage = new NewRequestLocationDetailsPage(driver, wait);
        newRequestContactInformationPage = new NewRequestContactInformationPage(driver, wait);
        newRequestReviewAndSubmitPage = new NewRequestReviewAndSubmitPage(driver, wait);

        myRequestsPage = new MyRequestsPage(driver, wait);

        loginPage.login(EMAIL, PASSWORD);
    }

    @Test
    void createHighPriorityRequestAndCheckID() {

        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                "Issue Title2",
                "This is a high priority request for something happened on the road",
                "11/28/2026",
                "Roads & Infrastructure",
                "High",
                true);

        var locationData = new LocationDetailsFromData(
                "Main Street 1",
                "Sofia",
                "1000",
                "Near city center"
        );

        ContactInformationFromData contactInfoData = new ContactInformationFromData(
                "EMAIL",
                "john@example.com",
                "088123",
                "123123"
        );

        AdditionalDetailsFromData additionalDetailsFromData = new AdditionalDetailsFromData(
                true
        );

        newRequestBasicInfoPage.fillForm(basicInfo);
        newRequestBasicInfoPage.submitForm();

        newRequestLocationDetailsPage.fillForm(locationData);
        newRequestLocationDetailsPage.submitForm();

        newRequestContactInformationPage.fillForm(contactInfoData);
        newRequestContactInformationPage.submitForm();

        newRequestAdditionalDetailsPage.fillForm(additionalDetailsFromData);
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        header.openMyRequests();
        requestDetailPage = myRequestsPage.openLatestRequest();

        Assertions.assertAll(
                () -> Assertions.assertEquals(
                        basicInfo.title(),
                        requestDetailPage.getRequestTitle(),
                        "Request title is incorrect."
                ),
                () -> Assertions.assertEquals(
                        "HIGH",
                        requestDetailPage.getRequestPriority(),
                        "Priority should be HIGH."
                ),
                () -> Assertions.assertEquals(
                        "SUBMITTED",
                        requestDetailPage.getRequestStatus(),
                        "Status should be SUBMITTED."
                ),
                () -> Assertions.assertTrue(
                        requestDetailPage.getRequestId().matches("REQ-\\d{4}-\\d{6}"),
                        "Request ID has invalid format: " + requestDetailPage.getRequestId()));
    }
    @Test
    void addNewCommentInCreatedRequest() {
        header.openMyRequests();

        requestDetailPage = myRequestsPage.openLatestRequest();

        String comment = "This is a test comment which has to have more than 10 words.";

        requestDetailPage.addComment(comment);

        // Презареждаме страницата
        driver.navigate().refresh();

        // Проверяваме дали коментарът е запазен
        Assertions.assertTrue(
                requestDetailPage.isCommentDisplayed(comment),
                "The comment was not saved after page refresh."
        );
    }

}
