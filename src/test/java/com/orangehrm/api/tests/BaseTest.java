package com.orangehrm.api.tests;

import com.orangehrm.api.client.ApiClient;
import com.orangehrm.api.services.AuthService;
import org.testng.annotations.BeforeSuite;


public abstract class BaseTest {

    private final AuthService authService = new AuthService();


    @BeforeSuite(alwaysRun = true)
    public void suiteSetUp() {
        ApiClient.INSTANCE.initialize();
        authService.login();
    }
}
