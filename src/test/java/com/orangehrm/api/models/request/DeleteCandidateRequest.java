package com.orangehrm.api.models.request;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DeleteCandidateRequest {

    private List<Integer> ids;
}
