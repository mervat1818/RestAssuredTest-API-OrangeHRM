// 

package com.orangehrm.api.tests;

import com.orangehrm.api.models.request.CandidateRequest;
import com.orangehrm.api.services.CandidateService;
import com.orangehrm.api.services.VacancyService;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;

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
        Response response = candidateService.deleteCandidate(createdCandidateId);

        // Assert
        assertThat(response.statusCode()).isEqualTo(200);

        int countAfterDelete = candidateService.getTotalCandidateCount();
        assertThat(countAfterDelete).isEqualTo(initialCandidateCount);
    }
}