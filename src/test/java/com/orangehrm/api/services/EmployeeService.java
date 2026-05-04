package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import com.orangehrm.api.models.request.DeleteCandidateRequest;
import com.orangehrm.api.models.request.EmployeeRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

public class EmployeeService {

    public Response listEmployees() {
        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .queryParam("limit", ApiConfig.DEFAULT_LIMIT)
                .queryParam("offset", ApiConfig.DEFAULT_OFFSET)
                .when()
                .get(ApiConfig.EMPLOYEES_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    public int getTotalEmployeeCount() {
        return listEmployees().jsonPath().getInt("meta.total");
    }

    public Response addEmployee(EmployeeRequest employee) {
        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .body(employee)
                .when()
                .post(ApiConfig.EMPLOYEES_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    public Response getEmployeeById(int empNumber) {
        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .when()
                .get(ApiConfig.EMPLOYEES_ENDPOINT + "/" + empNumber)
                .then()
                .extract()
                .response();
    }


    public Response deleteEmployees(List<Integer> ids) {
        DeleteCandidateRequest body = DeleteCandidateRequest.builder()
                .ids(ids)
                .build();

        return given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .delete(ApiConfig.EMPLOYEES_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    public Response deleteEmployee(int empNumber) {
        return deleteEmployees(List.of(empNumber));
    }
}
