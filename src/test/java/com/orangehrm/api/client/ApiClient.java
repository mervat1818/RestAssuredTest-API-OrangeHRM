package com.orangehrm.api.client;

import com.orangehrm.api.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

public enum ApiClient {

    INSTANCE;

    private RequestSpecification requestSpec;

    public void initialize() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.BASE_URL)
                .setAccept(ContentType.JSON)
                .log(LogDetail.ALL)
                .build();
    }

    public void applySession(Map<String, String> cookies, String xsrfToken) {
        requestSpec = new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)
                .addCookies(cookies)
                .addHeader("X-XSRF-TOKEN", xsrfToken)
                .build();
    }

    public RequestSpecification getSpec() {
        if (requestSpec == null) {
            throw new IllegalStateException(
                    "ApiClient is not initialised. Call ApiClient.INSTANCE.initialize() in @BeforeSuite.");
        }
        return requestSpec;
    }
}
