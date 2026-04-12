package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Service for vacancy-related API operations.
 *
 * <p>Provides helper methods consumed by tests to obtain dynamic vacancy data,
 * avoiding hardcoded IDs that break when the demo environment is reset.
 */
public class VacancyService {

    /**
     * Retrieves the ID of the first available vacancy from the API.
     *
     * <p>The endpoint returns a paginated list; we take item index 0.
     *
     * @return the integer ID of the first vacancy
     * @throws AssertionError        if the response is not HTTP 200
     * @throws IllegalStateException if no vacancies exist in the system
     */
    public int getFirstVacancyId() {
        Response response = given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .queryParam("limit", ApiConfig.DEFAULT_LIMIT)
                .queryParam("offset", ApiConfig.DEFAULT_OFFSET)
                .when()
                .get(ApiConfig.VACANCIES_ENDPOINT)
                .then()
                .statusCode(200)
                .extract()
                .response();

        int total = response.jsonPath().getInt("meta.total");

        if (total == 0) {
            throw new IllegalStateException(
                    "No vacancies found in OrangeHRM. Create at least one vacancy before running candidate tests.");
        }

        return response.jsonPath().getInt("data[0].id");
    }
}
