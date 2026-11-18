package tests;

import base.BasePage;
import base.BaseTest;
import components.Header;
import data.AdditionalDetailsFromData;
import data.BasicInfoFromData;
import data.ContactInformationFromData;
import data.LocationDetailsFromData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.devtools.NetworkInterceptor;
import org.openqa.selenium.remote.http.Contents;
import org.openqa.selenium.remote.http.HttpMethod;
import org.openqa.selenium.remote.http.HttpResponse;
import org.openqa.selenium.remote.http.Route;
import pages.LoginPage;
import pages.MyRequestsPage;
import pages.RequestDetailPage;
import pages.newRequestPage.*;

public class NewRequestTests extends BaseTest {

    private LoginPage loginPage;
    private Header header;
    private NewRequestBasicInfoPage newRequestBasicInfoPage;
    private NewRequestAdditionalDetailsPage newRequestAdditionalDetailsPage;
    private NewRequestContactInformationPage newRequestContactInformationPage;
    private NewRequestLocationDetailsPage newRequestLocationDetailsPage;
    private NewRequestReviewAndSubmitPage newRequestReviewAndSubmitPage;
    private MyRequestsPage myRequestsPage;
    private BasePage takeScreenshot;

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
    void createHighPriorityRequest() {

        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                "Issue Title",
                "This is a high priority request for something happened on the road",
                "11/10/2026",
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

        ///  Assertions for the scenario with setup „Service Request Creation Fails“
//        Assertions.assertFalse(newRequestPage.isRequestErrorMessageDisplayed(),"Unable to create service request at this time");

        header.openMyRequests();

        ///  Assertions and for the scenario with setup „Critical Requests Set to Low Priority“
        Assertions.assertAll(() -> Assertions.assertEquals(basicInfo.title(), myRequestsPage.getLatestRequestTitle(), "Latest request title is incorrect."),
                () -> Assertions.assertEquals("Submitted", myRequestsPage.getLatestRequestStatus(), "Status is incorrect."),
                () -> Assertions.assertEquals(basicInfo.priority(), myRequestsPage.getLatestRequestPriority(), "Priority is incorrect."));
    }

    @Test
    void wizardDispalysErrorWhenUsingNetworkInterceptor() {

        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                "Title of the request which should fail because of the NetworkInterceptor",
                "This is a high priority request for something happened on the road",
                "11/15/2026",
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

        String currentUrl = driver.getCurrentUrl();

        try (NetworkInterceptor interceptor = new NetworkInterceptor(
                driver,
                Route.matching(req ->
                        req.getMethod() == HttpMethod.POST
                                && req.getUri().contains("/api/v1/requests")
                ).to(() -> req -> new HttpResponse()
                        .setStatus(500)
                        .addHeader("Content-Type", "application/json")
                        .setContent(Contents.utf8String(
                                "{\"message\":\"Internal Server Error\"}"
                        ))
                )
        )) {

            newRequestReviewAndSubmitPage.submitRequest();

            //Check the error message if it's displayed:
            Assertions.assertTrue(
                    newRequestReviewAndSubmitPage.isRequestErrorMessageDisplayed(),
                    "Error message is not displayed"
            );

            //Check if user is on the same page:
            Assertions.assertEquals(
                    currentUrl,
                    driver.getCurrentUrl(),
                    "Wizard redirected to another page after server error"
            );
        }
    }

    @Test
    void createRequestWithUploadedFile() {

        header.openNewRequest();

        var basicInfo = new BasicInfoFromData(
                "Issue Title - Pothole picture attached",
                "This is a high priority request for something happened on the road",
                "11/15/2026",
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
        newRequestAdditionalDetailsPage.fileUpload();
        newRequestAdditionalDetailsPage.submitForm();

        newRequestReviewAndSubmitPage.submitRequest();

        header.openMyRequests();

        ///Assert that the latest request title is correct and matches the title from the basicInfo object
        Assertions.assertEquals(
                basicInfo.title(),
                myRequestsPage.getLatestRequestTitle(),
                "Latest request title is incorrect."
        );

        RequestDetailPage requestDetailPage = myRequestsPage.openLatestRequest();

        //Assert that the attachment is displayed on the request detail page
        Assertions.assertTrue(requestDetailPage.isAttachmentDisplayed(), "Attachment pothole.png was not found.");
    }
}