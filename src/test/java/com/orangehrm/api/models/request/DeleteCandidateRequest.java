package com.orangehrm.api.models.request;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Request model for DELETE /api/v2/recruitment/candidates.
 *
 * <p>OrangeHRM accepts a JSON body with an {@code ids} array to support bulk deletion.
 * Example: {@code {"ids": [42]}}
 */
@Getter
@Builder
public class DeleteCandidateRequest {

    /** One or more candidate IDs to delete. */
    private List<Integer> ids;
}
