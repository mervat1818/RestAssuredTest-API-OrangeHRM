package com.orangehrm.api.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmployeeRequest {

    private String firstName;

    private String middleName;

    private String lastName;

    private String employeeId;

}
