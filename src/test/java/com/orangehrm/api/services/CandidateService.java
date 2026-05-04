package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import com.orangehrm.api.models.request.CandidateRequest;
import com.orangehrm.api.models.request.DeleteCandidateRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

public class CandidateService {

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

    public int getTotalCandidateCount() {
        return listCandidates().jsonPath().getInt("meta.total");
    }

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

    public Response deleteCandidate(int id) {
        return deleteCandidates(List.of(id));
    }

    // أضيفيها في نهاية CandidateService.java

public Response addCandidateWithoutBody() {
    return given()
            .spec(ApiClient.INSTANCE.getSpec())
            .contentType(ContentType.JSON)
            .when()
            .post(ApiConfig.CANDIDATES_ENDPOINT)
            .then()
            .extract()
            .response();
}

public Response addCandidateWithInvalidData(CandidateRequest candidate) {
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

public Response deleteWithInvalidId(int invalidId) {
    return deleteCandidate(invalidId);
}

public Response deleteWithEmptyList() {
    DeleteCandidateRequest body = DeleteCandidateRequest.builder()
            .ids(List.of())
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

}
