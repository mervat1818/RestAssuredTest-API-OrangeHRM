package com.orangehrm.api.tests;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.services.AuthService;
import org.testng.annotations.BeforeSuite;

/**
 * Base class for all API test classes.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Initialize the shared {@link ApiClient} once per suite.</li>
 *   <li>Authenticate (login) before any test runs.</li>
 * </ul>
 *
 * <p>All concrete test classes extend this class.
 * Keeping setup here avoids duplication across test files (DRY principle).
 */
public abstract class BaseTest {

    private final AuthService authService = new AuthService();

    /**
     * Runs once before the entire test suite.
     * Initialises the Rest Assured request spec and performs login.
     */
    @BeforeSuite(alwaysRun = true)
    public void suiteSetUp() {
        ApiClient.INSTANCE.initialize();
        authService.login();
    }
}
