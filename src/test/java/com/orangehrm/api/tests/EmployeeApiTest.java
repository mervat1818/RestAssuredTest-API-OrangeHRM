package com.orangehrm.api.tests;

import com.orangehrm.api.models.request.EmployeeRequest;
import com.orangehrm.api.services.EmployeeService;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("PIM Module")
@Feature("Employee Management")
public class EmployeeApiTest extends BaseTest {

    private final EmployeeService employeeService = new EmployeeService();

    private int createdEmpNumber;

    @Test(description = "GET /pim/employees — list employees and verify response structure", priority = 1)
    @Story("List Employees")
    @Severity(SeverityLevel.CRITICAL)
    public void listEmployees_shouldReturn200_withValidStructure() {

        Response response = employeeService.listEmployees();

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.getTime()).as("Response time").isLessThan(5000L);

        int total = response.jsonPath().getInt("meta.total");
        assertThat(total).isGreaterThan(0);

        String firstEmployeeFirstName = response.jsonPath().getString("data[0].firstName");
        assertThat(firstEmployeeFirstName).isNotNull().isNotEmpty();
    }

    @Test(description = "POST /pim/employees — create employee and verify persistence", priority = 2)
    @Story("Add New Employee")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Creates a new employee and verifies the response contains correct data and count increases.")
    public void addEmployee_shouldReturn200_andPersistRecord() {

        int countBefore = employeeService.getTotalEmployeeCount();

        String uniqueEmpId = "TA" + System.currentTimeMillis() % 100000;

        EmployeeRequest payload = EmployeeRequest.builder()
                .firstName("ApiTest")
                .middleName("Auto")
                .lastName("Employee")
                .employeeId(uniqueEmpId)
                .build();

        Response response = employeeService.addEmployee(payload);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.getTime()).as("Response time").isLessThan(5000L);

        Integer empNumber = response.jsonPath().get("data.empNumber");
        assertThat(empNumber).isNotNull().isPositive();

        assertThat(response.jsonPath().getString("data.firstName")).isEqualTo("ApiTest");
        assertThat(response.jsonPath().getString("data.lastName")).isEqualTo("Employee");

        int countAfter = employeeService.getTotalEmployeeCount();
        assertThat(countAfter).isEqualTo(countBefore + 1);

        createdEmpNumber = empNumber;
    }

    @Test(description = "GET /pim/employees/{empNumber} — get employee by ID", priority = 3,
          dependsOnMethods = "addEmployee_shouldReturn200_andPersistRecord")
    @Story("Get Employee By ID")
    @Severity(SeverityLevel.NORMAL)
    public void getEmployeeById_shouldReturn200_withCorrectData() {

        Response response = employeeService.getEmployeeById(createdEmpNumber);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.getTime()).as("Response time").isLessThan(5000L);

        assertThat(response.jsonPath().getString("data.firstName")).isEqualTo("ApiTest");
        assertThat(response.jsonPath().getString("data.lastName")).isEqualTo("Employee");
    }


    @Test(description = "DELETE /pim/employees — delete employee and verify removal", priority = 4,
          dependsOnMethods = "getEmployeeById_shouldReturn200_withCorrectData")
    @Story("Delete Employee")
    @Severity(SeverityLevel.NORMAL)
    public void deleteEmployee_shouldReturn200_andRemoveRecord() {

        int countBefore = employeeService.getTotalEmployeeCount();

        Response response = employeeService.deleteEmployee(createdEmpNumber);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.getTime()).as("Response time").isLessThan(5000L);

        int countAfter = employeeService.getTotalEmployeeCount();
        assertThat(countAfter).isEqualTo(countBefore - 1);
    }
}
