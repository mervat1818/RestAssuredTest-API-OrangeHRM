// 

package com.orangehrm.api.tests;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import com.orangehrm.api.models.request.CandidateRequest;
import com.orangehrm.api.services.CandidateService;
import com.orangehrm.api.services.VacancyService;
import io.qameta.allure.*;
import io.restassured.response.Response;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.orangehrm.api.models.request.CandidateTestData;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@Epic("Recruitment Module")
@Feature("Candidate Management")
public class CandidateApiTest extends BaseTest {

    private final CandidateService candidateService = new CandidateService();
    private final VacancyService   vacancyService   = new VacancyService();

    private int createdCandidateId;
    private int initialCandidateCount;

    @BeforeClass(alwaysRun = true)
    public void captureInitialCount() {
        initialCandidateCount = candidateService.getTotalCandidateCount();
        System.out.printf("[SETUP] Initial candidate count: %d%n", initialCandidateCount);
    }

    @Test(description = "POST /recruitment/candidates — create new candidate and verify persistence")
    @Story("Add New Candidate")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Test creates a new candidate via API and verifies the response and total count increase.")
    public void addCandidate_shouldReturn200_andPersistRecord() {

        // Arrange 
        int vacancyId = vacancyService.getFirstVacancyId();
        String uniqueEmail = "testapi_" + System.currentTimeMillis() + "@test.com";
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        CandidateRequest payload = CandidateRequest.builder()
                .firstName("Restassured")
                .lastName("Automation")
                .email(uniqueEmail)
                .contactNumber("0123456789")
                .vacancyId(vacancyId)
                .dateOfApplication(today)
                .comment("Created by automated API test suite")
                .consentToKeepData(true)
                .build();

        // Act
        Response response = candidateService.addCandidate(payload);

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.getTime()).as("Response time").isLessThan(5000L);

        Integer candidateId = response.jsonPath().get("data.id");
        assertThat(candidateId).isNotNull().isPositive();

        assertThat(response.jsonPath().getString("data.firstName")).isEqualTo("Restassured");
        assertThat(response.jsonPath().getString("data.lastName")).isEqualTo("Automation");

        int countAfterAdd = candidateService.getTotalCandidateCount();
        assertThat(countAfterAdd).isEqualTo(initialCandidateCount + 1);

        createdCandidateId = candidateId;
    }

    @Test(
        description = "DELETE /recruitment/candidates — delete candidate by ID and verify removal",
        dependsOnMethods = "addCandidate_shouldReturn200_andPersistRecord"
    )
    @Story("Delete Candidate")
    @Severity(SeverityLevel.NORMAL)
    public void deleteCandidate_shouldReturn200_andRemoveRecord() {
        // Act
        int countBeforeDelete = candidateService.getTotalCandidateCount();
        Response response = candidateService.deleteCandidate(createdCandidateId);

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.getTime()).as("Response time").isLessThan(5000L);

        int countAfterDelete = candidateService.getTotalCandidateCount();
        assertThat(countAfterDelete).isEqualTo(countBeforeDelete - 1);
    }

    @Test(description = "GET /recruitment/candidates — list candidates and verify JSON schema")
    @Story("List Candidates")
    @Severity(SeverityLevel.NORMAL)
    public void listCandidates_shouldMatchJsonSchema() {
        given()
            .spec(ApiClient.INSTANCE.getSpec())
            .when()
            .get(ApiConfig.CANDIDATES_ENDPOINT)
        .then()
            .statusCode(200)
            .time(org.hamcrest.Matchers.lessThan(5000L))
            .body(matchesJsonSchemaInClasspath("testdata/candidate-schema.json"));
    }

    @DataProvider(name = "invalidCandidateData")
    public Object[][] invalidCandidateData() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        File jsonFile = new File("src/test/resources/testdata/invalid-candidates.json");
        List<CandidateTestData> dataList = mapper.readValue(jsonFile, new TypeReference<List<CandidateTestData>>() {});
        
        int validVacancyId = vacancyService.getFirstVacancyId();
        
        Object[][] testData = new Object[dataList.size()][2];
        for (int i = 0; i < dataList.size(); i++) {
            CandidateTestData data = dataList.get(i);
            CandidateRequest payload = data.getPayload();
            if (data.isSetValidVacancy()) {
                payload.setVacancyId(validVacancyId);
            }
            if (payload.getEmail() != null && payload.getEmail().contains("@test.com")) {
                payload.setEmail("test_" + System.currentTimeMillis() + "@test.com");
            }
            testData[i][0] = data.getDescription();
            testData[i][1] = payload;
        }
        return testData;
    }

    @Test(dataProvider = "invalidCandidateData", description = "POST Candidate - Negative Validation Scenarios")
    @Story("Negative - Validation")
    @Severity(SeverityLevel.NORMAL)
    public void addCandidate_invalidData_shouldReturnError(String description, CandidateRequest invalidPayload) {
        Response response = candidateService.addCandidateWithInvalidData(invalidPayload);
        assertThat(response.statusCode()).isIn(400, 404, 422);
    }

    @Test(description = "DELETE Candidate - Non-existing ID")
    @Story("Negative - Delete")
    @Severity(SeverityLevel.NORMAL)
    public void deleteCandidate_nonExistingId_shouldReturnError() {

        Response response = candidateService.deleteWithInvalidId(9999999);

        assertThat(response.statusCode()).isIn(404, 400);
    }

    @Test(description = "DELETE Candidate - Empty IDs List")
    @Story("Negative - Validation")
    @Severity(SeverityLevel.NORMAL)
    public void deleteCandidate_emptyList_shouldReturnError() {

        Response response = candidateService.deleteWithEmptyList();

        assertThat(response.statusCode()).isIn(400, 404, 422);
    }

    @Test(description = "POST Candidate - Without Authentication")
    @Story("Security - Authorization")
    @Severity(SeverityLevel.CRITICAL)
    public void addCandidate_withoutAuth_shouldReturn401orRedirect() {

        // نعمل request بدون أي session cookies أو tokens
        Response response = given()
                .spec(new RequestSpecBuilder()
                        .setBaseUri(ApiConfig.BASE_URL)
                        .setContentType(ContentType.JSON)
                        .build())
                .body(CandidateRequest.builder()
                        .firstName("Unauth")
                        .lastName("Test")
                        .email("unauth@test.com")
                        .build())
                .when()
                .post(ApiConfig.CANDIDATES_ENDPOINT)
                .then()
                .extract()
                .response();

        assertThat(response.statusCode()).isIn(401, 302, 403);
    }


}