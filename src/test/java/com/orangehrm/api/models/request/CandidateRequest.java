package com.orangehrm.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CandidateRequest {

    private String firstName;

    private String middleName;

    private String lastName;

    private String email;

    private String contactNumber;

    private Integer vacancyId;

    private String comment;

    private String dateOfApplication;

    @Builder.Default
    private boolean consentToKeepData = false;
}
