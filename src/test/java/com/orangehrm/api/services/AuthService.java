package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

public class AuthService {

    private static final Pattern TOKEN_IN_VUE_TAG = Pattern.compile(
            ":token=\"&quot;([^&]+)&quot;\"",
            Pattern.DOTALL
    );

    private static final Pattern TOKEN_PLAIN = Pattern.compile(
            ":token=\"([^\"]+)\"",
            Pattern.DOTALL
    );

    public void login() {

        Response loginPage = given()
                .spec(ApiClient.INSTANCE.getSpec())
                .redirects().follow(true)
                .when()
                .get(ApiConfig.AUTH_LOGIN_PAGE)
                .then()
                .extract()
                .response();

        String pageHtml    = loginPage.getBody().asString();
        Map<String, String> initialCookies = new HashMap<>(loginPage.cookies());

        String csrfToken = extractCsrfToken(pageHtml);
        System.out.println("[AUTH] Extracted CSRF _token: " + csrfToken);
        System.out.println("[AUTH] Cookies after GET login page: " + initialCookies.keySet());

        Response authResponse = given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType("application/x-www-form-urlencoded")
                .cookies(initialCookies)
                .formParam("_token",   csrfToken)
                .formParam("username", ApiConfig.USERNAME)
                .formParam("password", ApiConfig.PASSWORD)
                .redirects().follow(false)  
                .when()
                .post(ApiConfig.AUTH_VALIDATE)
                .then()
                .extract()
                .response();

        int status = authResponse.statusCode();
        System.out.println("[AUTH] POST /auth/validate → HTTP " + status);

        if (status < 300 || status >= 400) {
            throw new IllegalStateException(
                    "Login failed — expected HTTP 302 redirect but got " + status +
                    "\nBody: " + authResponse.getBody().asString().substring(0, Math.min(500, authResponse.getBody().asString().length())));
        }

        Map<String, String> sessionCookies = new HashMap<>(authResponse.cookies());
        initialCookies.forEach(sessionCookies::putIfAbsent);
        String xsrfToken = sessionCookies.getOrDefault("XSRF-TOKEN", csrfToken);
        System.out.println("[AUTH] Final session cookies: " + sessionCookies.keySet());
        System.out.println("[AUTH] XSRF-TOKEN to use as header: " + xsrfToken);

        ApiClient.INSTANCE.applySession(sessionCookies, xsrfToken);
    }

    private String extractCsrfToken(String html) {
        Matcher m1 = TOKEN_IN_VUE_TAG.matcher(html);
        if (m1.find()) {
            return m1.group(1).trim();
        }

        Matcher m2 = TOKEN_PLAIN.matcher(html);
        if (m2.find()) {
            String candidate = m2.group(1).trim();
            if (candidate.length() > 10) {
                return candidate;
            }
        }

        Pattern hiddenInput = Pattern.compile(
                "name=[\"']_token[\"'][^>]+value=[\"']([^\"']+)[\"']|value=[\"']([^\"']+)[\"'][^>]+name=[\"']_token[\"']");
        Matcher m3 = hiddenInput.matcher(html);
        if (m3.find()) {
            return (m3.group(1) != null ? m3.group(1) : m3.group(2)).trim();
        }

        throw new IllegalStateException(
                "Could not extract CSRF _token from OrangeHRM login page HTML. " +
                "The page structure may have changed. Raw HTML snippet:\n" +
                html.substring(0, Math.min(2000, html.length())));
    }
}
