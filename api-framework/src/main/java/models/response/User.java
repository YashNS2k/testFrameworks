package models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response POJO for /api/users/{id}.
 *
 * Annotations explained — interview question favorites:
 *
 * @Data           Lombok: generates getters, setters, toString, equals, hashCode
 * @Builder        Lombok: lets you do User.builder().id(1).email(...).build()
 * @NoArgsConstructor   Jackson NEEDS a no-arg constructor to deserialize JSON
 * @AllArgsConstructor  Builder needs this to construct fully-initialized objects
 *
 * @JsonProperty   Maps JSON field "first_name" → Java field "firstName"
 *                 Without this, you'd need Java field named "first_name" (ugly)
 *
 * @JsonIgnoreProperties(ignoreUnknown=true)
 *                 If the API adds a new field, deserialization doesn't break.
 *                 Always set this on response models. Without it, ANY new field
 *                 in the response = test failure with UnrecognizedPropertyException.
 *
 * Why a separate request and response model?
 *   API request often has fewer fields than response (no id, no createdAt, no
 *   server-generated metadata). Combining them encourages bad test data setup.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private int id;
    private String email;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    private String avatar;
}
