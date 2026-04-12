package com.orangehrm.api.client;

import com.orangehrm.api.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Singleton API client that holds a single, shared {@link RequestSpecification}.
 *
 * <p>Implemented as an enum singleton — thread-safe without any synchronisation overhead.
 *
 * <p>Lifecycle:
 * <ol>
 *   <li>{@link #initialize()} — called once in {@code @BeforeSuite} to set up the base spec.</li>
 *   <li>{@link #applySession(Map, String)} — called after login to inject session cookies
 *       and the {@code X-XSRF-TOKEN} header into the shared spec.</li>
 *   <li>{@link #getSpec()} — returned to every service so they share the same session.</li>
 * </ol>
 *
 * <p><b>Note on Content-Type:</b> The base spec does NOT set {@code Content-Type}; individual
 * service methods override it per call (JSON for REST API calls, form-encoded for login).
 */
public enum ApiClient {

    INSTANCE;

    private RequestSpecification requestSpec;

    /**
     * Builds the base request specification: base URI and request/response logging.
     * Must be called once before any tests run.
     */
    public void initialize() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.BASE_URL)
                .setAccept(ContentType.JSON)
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Enriches the shared spec with the session cookies and XSRF token obtained after login.
     *
     * @param cookies   all cookies from the auth response (key → value)
     * @param xsrfToken value of the {@code XSRF-TOKEN} cookie, sent as the request header
     */
    public void applySession(Map<String, String> cookies, String xsrfToken) {
        requestSpec = new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)
                .addCookies(cookies)
                .addHeader("X-XSRF-TOKEN", xsrfToken)
                .build();
    }

    /**
     * Returns the fully-configured (and session-enriched after login) request specification.
     *
     * @return shared {@link RequestSpecification}
     * @throws IllegalStateException if {@link #initialize()} has not been called yet
     */
    public RequestSpecification getSpec() {
        if (requestSpec == null) {
            throw new IllegalStateException(
                    "ApiClient is not initialised. Call ApiClient.INSTANCE.initialize() in @BeforeSuite.");
        }
        return requestSpec;
    }
}
