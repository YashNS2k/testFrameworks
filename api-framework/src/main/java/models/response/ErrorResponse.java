package models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Error responses are first-class. If you don't have a POJO for them,
 * your negative tests resort to .jsonPath().getString("error") with magic
 * strings and miss schema validation on errors.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorResponse {
    private String error;
}
