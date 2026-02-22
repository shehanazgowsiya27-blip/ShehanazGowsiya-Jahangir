package com.n26.petstore.util;

import com.github.javafaker.Faker;
import com.n26.petstore.model.Category;
import com.n26.petstore.model.Pet;
import com.n26.petstore.model.Tag;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Factory for generating realistic Pet test data using JavaFaker.
 *
 * Benefits of this approach over hard-coded strings:
 * - Tests run with unique data each time — reduces interference on shared environments.
 * - Realistic names/values catch display truncation and encoding bugs.
 * - Builder pattern produces self-documenting test setup code.
 */
@UtilityClass
public class TestDataBuilder {

    private static final Faker FAKER = new Faker();

    /**
     * Builds a minimal valid Pet for creation.
     * All required fields populated; optional fields omitted.
     */
    public static Pet aValidPet() {
        return Pet.builder()
            .id(randomLongId())
            .name(FAKER.animal().name())
            .photoUrls(List.of("https://example.com/photos/" + FAKER.internet().uuid()))
            .status(Pet.Status.AVAILABLE.value())
            .category(Category.builder()
                .id(randomLongId())
                .name(FAKER.commerce().department())
                .build())
            .tags(List.of(Tag.builder()
                .id(randomLongId())
                .name(FAKER.lorem().word())
                .build()))
            .build();
    }

    /**
     * Builds a pet with a specific status.
     */
    public static Pet aPetWithStatus(Pet.Status status) {
        return aValidPet().toBuilder()
            .status(status.value())
            .build();
    }

    /**
     * Returns a copy of the given pet with a new name and SOLD status.
     * Useful for update tests — ensures we're testing a real change.
     */
    public static Pet anUpdatedVersionOf(Pet original) {
        return original.toBuilder()
            .name(FAKER.animal().name() + "-updated")
            .status(Pet.Status.SOLD.value())
            .build();
    }

    /**
     * Generates a random positive long ID that avoids Petstore's frequently
     * used low-number IDs (1–100) to reduce data collision with shared test data.
     */
    private static long randomLongId() {
        return ThreadLocalRandom.current().nextLong(100_000L, 999_999L);
    }
}
