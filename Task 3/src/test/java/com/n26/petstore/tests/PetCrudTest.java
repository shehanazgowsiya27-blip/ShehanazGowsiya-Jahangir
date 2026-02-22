package com.n26.petstore.tests;

import com.n26.petstore.base.BaseApiTest;
import com.n26.petstore.model.Pet;
import com.n26.petstore.util.TestDataBuilder;
import io.qameta.allure.*;
import io.restassured.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CRUD test suite for the Petstore /pet endpoint.
 *
 * Coverage strategy:
 *  - CREATE  : happy path creation, required fields validation
 *  - READ    : retrieve by ID (found + not found), filter by status
 *  - UPDATE  : full update (PUT), verify mutated fields persisted
 *  - DELETE  : successful deletion, idempotency on re-delete
 *
 * Test ordering (@TestMethodOrder) is used only within lifecycle tests
 * that share state (CREATE → READ → UPDATE → DELETE). Independent tests
 * are fully isolated with their own data via TestDataBuilder.
 */
@Epic("Petstore API")
@Feature("Pet CRUD Operations")
@Slf4j
@DisplayName("Pet CRUD Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PetCrudTest extends BaseApiTest {

    // Shared state for the lifecycle test chain
    private static Pet createdPet;

    // =========================================================================
    // CREATE — POST /pet
    // =========================================================================

    @Test
    @Order(1)
    @Story("Create a Pet")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN a valid pet payload with name, status, category and tags
        WHEN a POST /pet request is made
        THEN the response status is 200
        AND the returned pet matches the sent payload
        """)
    @DisplayName("POST /pet — creates a pet successfully and returns 200")
    void createPet_validPayload_returns200AndMatchesRequest() {
        // Arrange
        Pet petToCreate = TestDataBuilder.aValidPet();

        // Act
        Response response = petClient.createPet(petToCreate);

        // Assert — status
        assertThat(response.statusCode())
            .as("Expected HTTP 200 from POST /pet")
            .isEqualTo(200);

        // Assert — body contracts
        Pet returnedPet = response.as(Pet.class);

        assertThat(returnedPet.getId())
            .as("Returned pet should have a non-null ID")
            .isNotNull();

        assertThat(returnedPet.getName())
            .as("Returned pet name should match the request")
            .isEqualTo(petToCreate.getName());

        assertThat(returnedPet.getStatus())
            .as("Returned pet status should match the request")
            .isEqualTo(petToCreate.getStatus());

        assertThat(returnedPet.getCategory().getName())
            .as("Returned category name should match the request")
            .isEqualTo(petToCreate.getCategory().getName());

        // Capture for downstream lifecycle tests
        createdPet = returnedPet;
        log.info("Pet created with ID: {}", createdPet.getId());
    }

    @Test
    @Story("Create a Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN a pet payload is created for each valid status value
        WHEN a POST /pet is made for each
        THEN all return HTTP 200 with the correct status in the response body
        """)
    @DisplayName("POST /pet — accepts all valid status values (available, pending, sold)")
    void createPet_allValidStatuses_return200() {
        for (Pet.Status status : Pet.Status.values()) {
            Pet pet = TestDataBuilder.aPetWithStatus(status);

            Response response = petClient.createPet(pet);

            assertThat(response.statusCode())
                .as("POST /pet should return 200 for status: " + status.value())
                .isEqualTo(200);

            assertThat(response.as(Pet.class).getStatus())
                .as("Returned status should match requested status: " + status.value())
                .isEqualTo(status.value());
        }
    }

    // =========================================================================
    // READ — GET /pet/{petId}
    // =========================================================================

    @Test
    @Order(2)
    @Story("Read a Pet")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN a pet was created in the previous step (lifecycle test)
        WHEN GET /pet/{id} is called with the created pet's ID
        THEN the response is 200
        AND the returned pet's name and status match the created pet
        """)
    @DisplayName("GET /pet/{id} — retrieves an existing pet by ID")
    void getPetById_existingPet_returns200WithCorrectData() {
        Assumptions.assumeTrue(createdPet != null,
            "Skipping read test: pet creation in previous test must have succeeded.");

        // Act
        Response response = petClient.getPetById(createdPet.getId());

        // Assert
        assertThat(response.statusCode())
            .as("GET /pet/{id} should return 200 for an existing pet")
            .isEqualTo(200);

        Pet retrieved = response.as(Pet.class);

        assertThat(retrieved.getId())
            .as("Retrieved pet ID should match the created pet ID")
            .isEqualTo(createdPet.getId());

        assertThat(retrieved.getName())
            .as("Retrieved pet name should match")
            .isEqualTo(createdPet.getName());
    }

    @Test
    @Story("Read a Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN a pet ID that does not exist
        WHEN GET /pet/{id} is called
        THEN the response is 404
        """)
    @DisplayName("GET /pet/{id} — returns 404 for a non-existent pet ID")
    void getPetById_nonExistentId_returns404() {
        long nonExistentId = 999_888_777L;

        Response response = petClient.getPetById(nonExistentId);

        assertThat(response.statusCode())
            .as("GET /pet/{nonExistentId} should return 404")
            .isEqualTo(404);
    }

    @Test
    @Story("Read a Pet")
    @Severity(SeverityLevel.NORMAL)
    @Description("""
        GIVEN the findByStatus endpoint
        WHEN it is called with status=available
        THEN the response is 200
        AND every pet in the list has status=available
        """)
    @DisplayName("GET /pet/findByStatus — returns only pets with the requested status")
    void findPetByStatus_availableStatus_returns200WithOnlyAvailablePets() {
        Response response = petClient.findByStatus(Pet.Status.AVAILABLE.value());

        assertThat(response.statusCode())
            .as("findByStatus should return 200")
            .isEqualTo(200);

        List<Pet> pets = response.jsonPath().getList(".", Pet.class);

        assertThat(pets)
            .as("Response should contain at least one available pet")
            .isNotEmpty();

        assertThat(pets)
            .extracting(Pet::getStatus)
            .as("All pets in the response should have status=available")
            .allMatch(s -> Pet.Status.AVAILABLE.value().equals(s));
    }

    // =========================================================================
    // UPDATE — PUT /pet
    // =========================================================================

    @Test
    @Order(3)
    @Story("Update a Pet")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN an existing pet
        WHEN a PUT /pet request is made with updated name and status
        THEN the response is 200
        AND a subsequent GET confirms the changes persisted
        """)
    @DisplayName("PUT /pet — updates existing pet and changes are persisted")
    void updatePet_existingPet_returns200AndChangesArePersisted() {
        Assumptions.assumeTrue(createdPet != null,
            "Skipping update test: pet creation must have succeeded.");

        // Arrange
        Pet updatedPet = TestDataBuilder.anUpdatedVersionOf(createdPet);

        // Act — PUT
        Response putResponse = petClient.updatePet(updatedPet);

        assertThat(putResponse.statusCode())
            .as("PUT /pet should return 200")
            .isEqualTo(200);

        Pet putResponseBody = putResponse.as(Pet.class);
        assertThat(putResponseBody.getName())
            .as("Response body should reflect the updated name")
            .isEqualTo(updatedPet.getName());

        assertThat(putResponseBody.getStatus())
            .as("Response body should reflect the updated status: sold")
            .isEqualTo(Pet.Status.SOLD.value());

        // Assert — verify persistence with a GET
        Response getResponse = petClient.getPetById(createdPet.getId());
        Pet retrievedAfterUpdate = getResponse.as(Pet.class);

        assertThat(retrievedAfterUpdate.getName())
            .as("GET after PUT should return the updated name")
            .isEqualTo(updatedPet.getName());

        assertThat(retrievedAfterUpdate.getStatus())
            .as("GET after PUT should return the updated status")
            .isEqualTo(Pet.Status.SOLD.value());
    }

    // =========================================================================
    // DELETE — DELETE /pet/{petId}
    // =========================================================================

    @Test
    @Order(4)
    @Story("Delete a Pet")
    @Severity(SeverityLevel.BLOCKER)
    @Description("""
        GIVEN an existing pet
        WHEN DELETE /pet/{id} is called
        THEN the response is 200
        AND a subsequent GET returns 404, confirming the pet is gone
        """)
    @DisplayName("DELETE /pet/{id} — deletes pet and subsequent GET returns 404")
    void deletePet_existingPet_returns200AndSubsequentGetReturns404() {
        Assumptions.assumeTrue(createdPet != null,
            "Skipping delete test: pet creation must have succeeded.");

        // Act
        Response deleteResponse = petClient.deletePet(createdPet.getId());

        assertThat(deleteResponse.statusCode())
            .as("DELETE /pet/{id} should return 200")
            .isEqualTo(200);

        // Assert — pet is gone
        Response getAfterDelete = petClient.getPetById(createdPet.getId());

        assertThat(getAfterDelete.statusCode())
            .as("GET /pet/{id} after deletion should return 404")
            .isEqualTo(404);
    }

    @Test
    @Story("Delete a Pet")
    @Severity(SeverityLevel.NORMAL)
    @Description("""
        GIVEN a pet ID that does not exist (or was already deleted)
        WHEN DELETE /pet/{id} is called
        THEN the response is 404
        """)
    @DisplayName("DELETE /pet/{id} — returns 404 for a non-existent pet")
    void deletePet_nonExistentId_returns404() {
        long nonExistentId = 987_654_321L;

        Response response = petClient.deletePet(nonExistentId);

        assertThat(response.statusCode())
            .as("Deleting a non-existent pet should return 404")
            .isEqualTo(404);
    }

    // =========================================================================
    // CONTRACT & SCHEMA CHECKS
    // =========================================================================

    @Test
    @Story("Create a Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        GIVEN a valid POST /pet response
        WHEN the response headers are inspected
        THEN the Content-Type header is application/json
        """)
    @DisplayName("POST /pet — response Content-Type header is application/json")
    void createPet_responseHeaders_contentTypeIsJson() {
        Pet pet = TestDataBuilder.aValidPet();

        Response response = petClient.createPet(pet);

        assertThat(response.contentType())
            .as("Response Content-Type should include application/json")
            .containsIgnoringCase("application/json");
    }
}
