package com.n26.petstore.client;

import com.n26.petstore.config.ApiConfig;
import com.n26.petstore.model.Pet;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;
import org.aeonbits.owner.ConfigFactory;

import java.util.List;

/**
 * API client for the /pet endpoint of the Petstore API.
 *
 * Design decisions:
 * - Returns raw {@link Response} objects instead of deserialising eagerly.
 *   This allows tests to assert on status codes, headers, and body independently.
 * - A shared {@link RequestSpecification} is built once and reused, centralising
 *   base URI, content-type, and logging config.
 * - {@code @Step} annotations on every method produce step-level Allure entries,
 *   making failure investigation fast without reading log files.
 * - No business logic here — the client is a thin transport layer. Tests own assertions.
 */
@Slf4j
public class PetApiClient {

    private static final ApiConfig CONFIG = ConfigFactory.create(ApiConfig.class);
    private static final String PET_PATH = "/pet";

    private final RequestSpecification requestSpec;

    public PetApiClient() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
            .setBaseUri(CONFIG.baseUri())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON);

        if (CONFIG.logRequests()) {
            builder.log(LogDetail.ALL);
        }

        this.requestSpec = builder.build();
        log.info("PetApiClient initialised — base URI: {}", CONFIG.baseUri());
    }

    // -------------------------------------------------------------------------
    // CRUD Operations
    // -------------------------------------------------------------------------

    /**
     * POST /pet — Creates a new pet.
     *
     * @param pet the pet payload to create
     * @return raw Response for flexible assertion by callers
     */
    @Step("POST /pet — Create pet: {pet.name}")
    public Response createPet(Pet pet) {
        log.info("Creating pet: name={}, status={}", pet.getName(), pet.getStatus());
        return RestAssured
            .given(requestSpec)
            .body(pet)
            .when()
            .post(PET_PATH)
            .then()
            .extract().response();
    }

    /**
     * GET /pet/{petId} — Retrieves a pet by ID.
     *
     * @param petId the ID of the pet to retrieve
     * @return raw Response
     */
    @Step("GET /pet/{petId} — Retrieve pet by ID")
    public Response getPetById(long petId) {
        log.info("Getting pet by ID: {}", petId);
        return RestAssured
            .given(requestSpec)
            .pathParam("petId", petId)
            .when()
            .get(PET_PATH + "/{petId}")
            .then()
            .extract().response();
    }

    /**
     * PUT /pet — Updates an existing pet.
     *
     * @param pet the updated pet payload (must include id)
     * @return raw Response
     */
    @Step("PUT /pet — Update pet: {pet.name}")
    public Response updatePet(Pet pet) {
        log.info("Updating pet: id={}, name={}, status={}", pet.getId(), pet.getName(), pet.getStatus());
        return RestAssured
            .given(requestSpec)
            .body(pet)
            .when()
            .put(PET_PATH)
            .then()
            .extract().response();
    }

    /**
     * DELETE /pet/{petId} — Deletes a pet by ID.
     *
     * @param petId the ID of the pet to delete
     * @return raw Response
     */
    @Step("DELETE /pet/{petId} — Delete pet by ID")
    public Response deletePet(long petId) {
        log.info("Deleting pet by ID: {}", petId);
        return RestAssured
            .given(requestSpec)
            .pathParam("petId", petId)
            .when()
            .delete(PET_PATH + "/{petId}")
            .then()
            .extract().response();
    }

    /**
     * GET /pet/findByStatus — Finds pets by status.
     *
     * @param status one of: available, pending, sold
     * @return raw Response containing an array of matching pets
     */
    @Step("GET /pet/findByStatus — Find pets with status: {status}")
    public Response findByStatus(String status) {
        log.info("Finding pets by status: {}", status);
        return RestAssured
            .given(requestSpec)
            .queryParam("status", status)
            .when()
            .get(PET_PATH + "/findByStatus")
            .then()
            .extract().response();
    }
}
