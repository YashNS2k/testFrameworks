package models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated list response — /api/users?page=2 returns:
 *   {
 *     "page": 2, "per_page": 6, "total": 12, "total_pages": 2,
 *     "data": [ {...}, {...} ],
 *     "support": {...}
 *   }
 *
 * Pattern question: "How do you validate paginated responses?"
 * Answer: deserialize the wrapper, then iterate response.getData() and validate
 * each item. Also assert page math: page <= total_pages, data.size() <= per_page.
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserListResponse {

    private int page;

    @JsonProperty("per_page")
    private int perPage;

    private int total;

    @JsonProperty("total_pages")
    private int totalPages;

    private List<User> data;
}
