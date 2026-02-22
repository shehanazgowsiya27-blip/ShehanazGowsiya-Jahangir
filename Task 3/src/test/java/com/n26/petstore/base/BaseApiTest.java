package com.n26.petstore.base;

import com.n26.petstore.client.PetApiClient;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

import lombok.extern.slf4j.Slf4j;

/**
 * Base class for all API test classes.
 *
 * Responsibilities:
 * - Initialises the shared PetApiClient.
 * - Enables optional global request/response logging for debugging.
 * - Logs each test name for clear CI output.
 */
@Slf4j
public abstract class BaseApiTest {

    protected PetApiClient petClient;

    @BeforeAll
    static void configureRestAssured() {
        // Enable globally if DEBUG-level tracing is needed
        // RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @BeforeEach
    void setUpClient(TestInfo testInfo) {
        petClient = new PetApiClient();
        log.info("=== Starting: {} ===", testInfo.getDisplayName());
    }
}
