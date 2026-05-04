package com.orangehrm.api.config;

import com.orangehrm.api.utils.EnvUtils;

/**
 * Central configuration — single source of truth for all API constants.
 */
public final class ApiConfig {

    private ApiConfig() {
    }

    // Base URL
    public static final String BASE_URL = EnvUtils.getEnvOrDefault("BASE_URL", "https://opensource-demo.orangehrmlive.com/web/index.php");

    // Credentials
    public static final String USERNAME = EnvUtils.getEnvOrDefault("ORANGEHRM_USERNAME", "Admin");
    public static final String PASSWORD = EnvUtils.getEnvOrDefault("ORANGEHRM_PASSWORD", "admin123");

    // Web/Auth routes
    public static final String AUTH_LOGIN_PAGE = "/auth/login";
    public static final String AUTH_VALIDATE = "/auth/validate";

    // REST API endpoint paths — Recruitment
    public static final String CANDIDATES_ENDPOINT = "/api/v2/recruitment/candidates";
    public static final String VACANCIES_ENDPOINT = "/api/v2/recruitment/vacancies";

    // REST API endpoint paths — PIM (Employee)
    public static final String EMPLOYEES_ENDPOINT = "/api/v2/pim/employees";

    // Query parameters
    public static final int DEFAULT_LIMIT = 50;
    public static final int DEFAULT_OFFSET = 0;

}
