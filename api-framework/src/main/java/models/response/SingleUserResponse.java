package models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * /api/users/{id} returns JSON like:
 *   { "data": { "id": 1, "email": "...", ... }, "support": {...} }
 *
 * Two-level POJO needed to deserialize this. Common interview gotcha — candidates
 * try to map the outer object directly to User and wonder why fields are null.
 *
 * Solution: a wrapper class with a 'data' field of type User.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SingleUserResponse {
    private User data;
    private Support support;

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Support {
        private String url;
        private String text;
    }
}
