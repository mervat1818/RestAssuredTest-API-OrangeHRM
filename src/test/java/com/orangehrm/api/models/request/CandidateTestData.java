package com.orangehrm.api.models.request;

import lombok.Data;

@Data
public class CandidateTestData {
    private String description;
    private CandidateRequest payload;
    private boolean setValidVacancy;
}
