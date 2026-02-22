package com.n26.petstore.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Represents a Pet resource as defined by the Petstore OpenAPI specification.
 *
 * {@code @JsonIgnoreProperties(ignoreUnknown = true)} ensures forward compatibility
 * if the API adds new fields — tests won't break on deserialisation.
 *
 * {@code @JsonInclude(NON_NULL)} prevents null fields from being serialised in
 * request bodies, keeping payloads clean and avoiding "required field missing" rejections.
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Pet {

    private Long id;
    private Category category;
    private String name;
    private List<String> photoUrls;
    private List<Tag> tags;
    private String status;  // available | pending | sold

    /**
     * Allowed pet status values, aligned with the Petstore API contract.
     */
    public enum Status {
        AVAILABLE("available"),
        PENDING("pending"),
        SOLD("sold");

        private final String value;

        Status(String value) { this.value = value; }

        public String value() { return value; }
    }
}
