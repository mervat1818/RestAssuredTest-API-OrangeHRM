package com.orangehrm.api.config;

/**
 * Central configuration — single source of truth for all API constants.
 * Change credentials or base URL here without touching any test class.
 */
public final class ApiConfig {

    private ApiConfig() {
        // Utility class — not instantiable
    }

    // ── Base URL ────────────────────────────────────────────────────────────
    public static final String BASE_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php";

    // ── Credentials ─────────────────────────────────────────────────────────
    public static final String USERNAME = "Admin";
    public static final String PASSWORD = "admin123";

    // ── Web/Auth routes (form-based, relative to BASE_URL) ───────────────────
    public static final String AUTH_LOGIN_PAGE   = "/auth/login";
    public static final String AUTH_VALIDATE     = "/auth/validate";

    // ── REST API endpoint paths (relative to BASE_URL) ───────────────────────
    public static final String CANDIDATES_ENDPOINT = "/api/v2/recruitment/candidates";
    public static final String VACANCIES_ENDPOINT  = "/api/v2/recruitment/vacancies";

    // ── Query parameters ─────────────────────────────────────────────────────
    public static final int DEFAULT_LIMIT  = 50;
    public static final int DEFAULT_OFFSET = 0;
}
