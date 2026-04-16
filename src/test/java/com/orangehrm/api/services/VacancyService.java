package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;


public class VacancyService {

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
