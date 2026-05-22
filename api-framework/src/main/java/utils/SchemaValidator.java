package utils;

import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * JSON Schema validation. The question most candidates can't answer.
 *
 * What it does:
 *   Validates a response's STRUCTURE (field names, types, required fields)
 *   against a JSON Schema file. Catches contract changes the API team didn't tell you about.
 *
 * Why this beats POJO deserialization alone:
 *   POJO with @JsonIgnoreProperties(ignoreUnknown=true) silently drops new fields.
 *   Schema validation makes the API contract EXPLICIT and reviewable in Git.
 *
 * Interview gold:
 *   "How do you know the API team didn't change a field type?"
 *   → "Every contract test validates the response schema. If the schema needs
 *      updating, that's a deliberate change reviewed via PR."
 */
public class SchemaValidator {

    private static final Logger log = LogManager.getLogger(SchemaValidator.class);

    public static void validate(Response response, String schemaPath) {
        log.info("Validating response against schema: {}", schemaPath);
        response.then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(schemaPath));
    }
}
