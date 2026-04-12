package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import com.orangehrm.api.models.request.CandidateRequest;
import com.orangehrm.api.models.request.DeleteCandidateRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * Service layer for all Candidate CRUD operations.
 *
 * <p>Each method maps one-to-one to an API endpoint, keeping test classes clean
 * and free of HTTP-level concerns (Single Responsibility Principle).
 */
public class CandidateService {

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Sends a POST request to create a new candidate.
     *
     * @param candidate fully-built {@link CandidateRequest} payload
     * @return the full API response (caller asserts status code and extracts data)
     */
    public Response addCandidate(CandidateRequest candidate) {
        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .body(candidate)
                .when()
                .post(ApiConfig.CANDIDATES_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Retrieves the paginated list of candidates.
     *
     * @return the full API response
     */
    public Response listCandidates() {
        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .queryParam("limit", ApiConfig.DEFAULT_LIMIT)
                .queryParam("offset", ApiConfig.DEFAULT_OFFSET)
                .when()
                .get(ApiConfig.CANDIDATES_ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .response();
    }

    /**
     * Returns the total candidate count reported by the API.
     *
     * @return integer count from {@code meta.total}
     */
    public int getTotalCandidateCount() {
        return listCandidates().jsonPath().getInt("meta.total");
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    /**
     * Sends a DELETE request to remove one or more candidates by their IDs.
     *
     * <p>OrangeHRM supports bulk deletion via a JSON body: {@code {"ids": [1, 2, 3]}}.
     *
     * @param ids list of candidate IDs to delete
     * @return the full API response
     */
    public Response deleteCandidates(List<Integer> ids) {
        DeleteCandidateRequest body = DeleteCandidateRequest.builder()
                .ids(ids)
                .build();

        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .delete(ApiConfig.CANDIDATES_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    /**
     * Convenience overload for deleting a single candidate by ID.
     *
     * @param id the candidate ID to delete
     * @return the full API response
     */
    public Response deleteCandidate(int id) {
        return deleteCandidates(List.of(id));
    }
}
