package com.orangehrm.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

/**
 * Request model for the POST /api/v2/recruitment/candidates endpoint.
 *
 * <p>Uses the Builder pattern (Lombok) so callers assemble only the fields they need;
 * {@code @JsonInclude(NON_NULL)} prevents null fields from being serialised into the body.
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CandidateRequest {

    /** Required */
    private String firstName;

    /** Optional */
    private String middleName;

    /** Required */
    private String lastName;

    /** Required — must be a valid e-mail address */
    private String email;

    /** Optional */
    private String contactNumber;

    /** Required — numeric ID of an existing vacancy */
    private Integer vacancyId;

    /** Optional free-text notes */
    private String comment;

    /** Required — ISO-8601 date string, e.g. "2026-04-12" */
    private String dateOfApplication;

    /** Optional — GDPR consent flag */
    @Builder.Default
    private boolean consentToKeepData = false;
}
