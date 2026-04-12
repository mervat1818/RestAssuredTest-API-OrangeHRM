package com.orangehrm.api.tests;

import com.orangehrm.api.models.request.CandidateRequest;
import com.orangehrm.api.services.CandidateService;
import com.orangehrm.api.services.VacancyService;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end API tests for the OrangeHRM Recruitment — Candidate resource.
 *
 * <p><b>Test 1:</b> {@code addCandidate_shouldReturn200_andPersistRecord}
 * <br>   POST a new candidate → assert HTTP 200 → capture the created ID.
 *
 * <p><b>Test 2:</b> {@code deleteCandidate_shouldReturn200_andRemoveRecord}
 * <br>   DELETE the candidate created in Test 1 by ID → assert HTTP 200
 * <br>   → verify the total count decreased by 1.
 *
 * <p>Test 2 depends on Test 1 via TestNG {@code dependsOnMethods} so the ID
 * is guaranteed to be available when the delete runs.
 */
public class CandidateApiTest extends BaseTest {

    private final CandidateService candidateService = new CandidateService();
    private final VacancyService   vacancyService   = new VacancyService();

    /** Shared state: ID of the candidate created by Test 1, consumed by Test 2. */
    private int createdCandidateId;

    /** Snapshot of the count before Test 1 runs — used to assert count after deletion. */
    private int initialCandidateCount;

    // ── Pre-test setup ────────────────────────────────────────────────────────

    @BeforeClass(alwaysRun = true)
    public void captureInitialCount() {
        initialCandidateCount = candidateService.getTotalCandidateCount();
        System.out.printf("[SETUP] Initial candidate count: %d%n", initialCandidateCount);
    }

    // ── Test 1: Add Candidate ─────────────────────────────────────────────────

    /**
     * Verifies that a POST to /api/v2/recruitment/candidates:
     * <ul>
     *   <li>Returns HTTP 200</li>
     *   <li>Returns a non-null ID in the response body</li>
     *   <li>Returns the submitted first name / last name in the response body</li>
     *   <li>Increases the total candidate count by 1</li>
     * </ul>
     */
    @Test(description = "POST /recruitment/candidates — create new candidate and verify persistence")
    public void addCandidate_shouldReturn200_andPersistRecord() {

        // ── Arrange ──────────────────────────────────────────────────────────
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

        System.out.printf("[TEST-1] Adding candidate — email: %s, vacancyId: %d%n",
                uniqueEmail, vacancyId);

        // ── Act ───────────────────────────────────────────────────────────────
        Response response = candidateService.addCandidate(payload);

        System.out.println("[TEST-1] Response body: " + response.asPrettyString());

        // ── Assert ────────────────────────────────────────────────────────────
        assertThat(response.statusCode())
                .as("POST /recruitment/candidates should return HTTP 200")
                .isEqualTo(200);

        Integer candidateId = response.jsonPath().get("data.id");
        assertThat(candidateId)
                .as("Response should contain a non-null candidate ID")
                .isNotNull()
                .isPositive();

        String returnedFirstName = response.jsonPath().getString("data.firstName");
        assertThat(returnedFirstName)
                .as("Returned firstName should match submitted value")
                .isEqualTo("Restassured");

        String returnedLastName = response.jsonPath().getString("data.lastName");
        assertThat(returnedLastName)
                .as("Returned lastName should match submitted value")
                .isEqualTo("Automation");

        // Verify count increased
        int countAfterAdd = candidateService.getTotalCandidateCount();
        assertThat(countAfterAdd)
                .as("Total candidate count should increase by 1 after creation")
                .isEqualTo(initialCandidateCount + 1);

        // Store for Test 2
        createdCandidateId = candidateId;
        System.out.printf("[TEST-1] ✅ Candidate created — ID: %d%n", createdCandidateId);
    }

    // ── Test 2: Delete Candidate ──────────────────────────────────────────────

    /**
     * Verifies that a DELETE to /api/v2/recruitment/candidates (with body {@code {"ids":[id]}}):
     * <ul>
     *   <li>Returns HTTP 200</li>
     *   <li>Reduces the total candidate count back to the initial value</li>
     * </ul>
     *
     * <p>Depends on {@code addCandidate_shouldReturn200_andPersistRecord} to guarantee
     * the {@code createdCandidateId} field is populated before this test runs.
     */
    @Test(
        description = "DELETE /recruitment/candidates — delete candidate by ID and verify removal",
        dependsOnMethods = "addCandidate_shouldReturn200_andPersistRecord"
    )
    public void deleteCandidate_shouldReturn200_andRemoveRecord() {

        System.out.printf("[TEST-2] Deleting candidate with ID: %d%n", createdCandidateId);

        // ── Act ───────────────────────────────────────────────────────────────
        Response response = candidateService.deleteCandidate(createdCandidateId);

        System.out.println("[TEST-2] Response body: " + response.asPrettyString());

        // ── Assert ────────────────────────────────────────────────────────────
        assertThat(response.statusCode())
                .as("DELETE /recruitment/candidates should return HTTP 200")
                .isEqualTo(200);

        // Verify candidate no longer counted
        int countAfterDelete = candidateService.getTotalCandidateCount();
        assertThat(countAfterDelete)
                .as("Total candidate count should return to initial value after deletion")
                .isEqualTo(initialCandidateCount);

        System.out.printf("[TEST-2] ✅ Candidate ID %d successfully deleted.%n",
                createdCandidateId);
    }
}
