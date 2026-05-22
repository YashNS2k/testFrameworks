package models.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for POST /api/users.
 *
 * Why separate from User response model?
 * - Request fields: name, job (what client sends)
 * - Response fields: id, createdAt (what server adds)
 * Mixing them lets tests set fake IDs in requests — accidental coverage gap.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    private String name;
    private String job;
}
