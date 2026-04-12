package com.orangehrm.api.services;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.config.ApiConfig;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

/**
 * Handles session-based authentication against OrangeHRM v5.
 *
 * <p>OrangeHRM v5 is a Vue.js SPA that uses cookie-based auth:
 * <ol>
 *   <li><b>GET the login page</b> → the raw HTML shell contains a {@code <auth-login>}
 *       Vue component tag. The CSRF token is injected into its {@code :token} attribute.</li>
 *   <li><b>POST credentials + token</b> as {@code application/x-www-form-urlencoded}
 *       to {@code /auth/validate}. The initial session cookie (set by the GET) must
 *       also be carried in the POST.</li>
 *   <li>A successful login receives a {@code 302} redirect. The server sets
 *       a new {@code orangehrm} session cookie.</li>
 *   <li>All subsequent API requests carry these cookies + the {@code X-XSRF-TOKEN} header.</li>
 * </ol>
 */
public class AuthService {

    /**
     * Matches the CSRF token embedded in the Vue component tag, e.g.:
     * {@code <auth-login :token="&quot;abc123&quot;">}
     * — the token itself is HTML-entity-encoded inside double quotes.
     */
    private static final Pattern TOKEN_IN_VUE_TAG = Pattern.compile(
            ":token=\"&quot;([^&]+)&quot;\"",
            Pattern.DOTALL
    );

    /** Fallback: plain :token="VALUE" without HTML entities */
    private static final Pattern TOKEN_PLAIN = Pattern.compile(
            ":token=\"([^\"]+)\"",
            Pattern.DOTALL
    );

    /**
     * Performs a full OrangeHRM web-session login and stores the resulting cookies
     * and CSRF value in {@link ApiClient} for use by all subsequent API requests.
     *
     * @throws IllegalStateException if the CSRF token cannot be extracted or login fails
     */
    public void login() {

        // ── Step 1: GET the login page shell to collect the initial session cookie
        //            and the CSRF token embedded in the Vue component HTML ─────────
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

        // ── Step 2: POST form credentials to the validate endpoint ───────────────
        Response authResponse = given()
                .spec(ApiClient.INSTANCE.getSpec())
                .contentType("application/x-www-form-urlencoded")
                .cookies(initialCookies)
                .formParam("_token",   csrfToken)
                .formParam("username", ApiConfig.USERNAME)
                .formParam("password", ApiConfig.PASSWORD)
                .redirects().follow(false)   // stop at the 302 so we capture its Set-Cookie
                .when()
                .post(ApiConfig.AUTH_VALIDATE)
                .then()
                .extract()
                .response();

        int status = authResponse.statusCode();
        System.out.println("[AUTH] POST /auth/validate → HTTP " + status);

        // A valid login returns 302 (redirect to dashboard); reject anything else
        if (status < 300 || status >= 400) {
            throw new IllegalStateException(
                    "Login failed — expected HTTP 302 redirect but got " + status +
                    "\nBody: " + authResponse.getBody().asString().substring(0, Math.min(500, authResponse.getBody().asString().length())));
        }

        // ── Step 3: Merge cookies from both responses ────────────────────────────
        Map<String, String> sessionCookies = new HashMap<>(authResponse.cookies());
        // Keep any cookies from the initial GET that weren't overwritten by the POST
        initialCookies.forEach(sessionCookies::putIfAbsent);

        // The XSRF-TOKEN may come from either the GET or POST response
        String xsrfToken = sessionCookies.getOrDefault("XSRF-TOKEN", csrfToken);
        System.out.println("[AUTH] Final session cookies: " + sessionCookies.keySet());
        System.out.println("[AUTH] XSRF-TOKEN to use as header: " + xsrfToken);

        ApiClient.INSTANCE.applySession(sessionCookies, xsrfToken);
    }

    /**
     * Extracts the CSRF {@code _token} value from the OrangeHRM login page HTML.
     *
     * <p>OrangeHRM v5 injects the token into the Vue component tag as either:
     * <pre>{@code <auth-login :token="&quot;ACTUAL_TOKEN&quot;">}</pre>
     * or (less common):
     * <pre>{@code <auth-login :token="ACTUAL_TOKEN">}</pre>
     *
     * @param html raw HTML body of the login page
     * @return the CSRF token string
     * @throws IllegalStateException if the token cannot be found using any known pattern
     */
    private String extractCsrfToken(String html) {
        // Primary: HTML-entity-encoded pattern
        Matcher m1 = TOKEN_IN_VUE_TAG.matcher(html);
        if (m1.find()) {
            return m1.group(1).trim();
        }

        // Fallback A: plain :token attribute without &quot; wrapping
        Matcher m2 = TOKEN_PLAIN.matcher(html);
        if (m2.find()) {
            String candidate = m2.group(1).trim();
            // Skip very short tokens that are likely just CSS classes
            if (candidate.length() > 10) {
                return candidate;
            }
        }

        // Fallback B: classic hidden input (older OrangeHRM versions)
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
