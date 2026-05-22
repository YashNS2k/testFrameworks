package utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.restassured.response.Response;

/**
 * Centralized Jackson ObjectMapper.
 *
 * Interview talking points:
 *  - ONE ObjectMapper per app — it's thread-safe and expensive to construct.
 *  - FAIL_ON_UNKNOWN_PROPERTIES=false: backwards compatibility when API adds fields.
 *  - JavaTimeModule: parses ISO date strings → java.time.* (no more long timestamps).
 *  - WRITE_DATES_AS_TIMESTAMPS=false: outputs "2024-01-15T10:30:00Z", not epoch millis.
 *
 * Why static methods?
 *   Tests do JsonUtils.fromJson(response, User.class). Functional, stateless.
 */
public class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public static <T> T fromJson(String json, Class<T> type) {
        try {
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize: " + json, e);
        }
    }

    public static <T> T fromJson(Response response, Class<T> type) {
        return fromJson(response.asString(), type);
    }

    public static String toJson(Object obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize: " + obj, e);
        }
    }

    public static String toPrettyJson(Object obj) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to pretty-serialize", e);
        }
    }
}
