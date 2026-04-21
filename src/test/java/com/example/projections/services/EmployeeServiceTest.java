package com.example.projections.services;

import com.example.projections.dtos.employees.EmployeeProjectionDTO;
import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.entities.Department;
import com.example.projections.entities.Employee;
import com.example.projections.mappers.EmployeeMapperImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;

@Import({EmployeeService.class, EmployeeMapperImpl.class}) // remove for testcontainers
public class EmployeeServiceTest extends BaseServiceTest {
    @Autowired
    private EmployeeService employeeService;

    @Nested
    @DisplayName("Create tests")
    class CreateTests {
        @Test
        void shouldReturnCorrectlyMappedDTOWhenProvidedCorrectRequest() {
            Department department = saveTestDepartment("Engineering");

            EmployeeRequest request = EmployeeRequest.builder()
                    .firstName("Alex")
                    .lastName("King")
                    .position("Senior Developer")
                    .salary(new BigDecimal("75000.00"))
                    .departmentId(department.getId())
                    .build();

            EmployeeProjectionDTO result = employeeService.create(request);

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Alex");
            assertThat(result.getLastName()).isEqualTo("King");
            assertThat(result.getPosition()).isEqualTo("Senior Developer");
            assertThat(result.getFullName()).isEqualTo("Alex King");
            assertThat(result.getDepartmentName()).isEqualTo("Engineering");

            assertThat(result.getDepartment()).isNotNull();
            assertThat(result.getDepartment().getId()).isEqualTo(department.getId());
            assertThat(result.getDepartment().getName()).isEqualTo("Engineering");
            assertThat(result.getDepartment().getDeletedAt()).isNull();
        }
    }

    @Nested
    @DisplayName("Get one")
    class GetOneTests {
        @Test
        void shouldReturnEmployeeWithoutDepartmentWhenEmployeeIsNotDeleted() {
            Employee employee1 = saveTestEmployee("One", "Two", null);

            EmployeeProjectionDTO result = employeeService.getOne(employee1.getId());

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("One");
            assertThat(result.getLastName()).isEqualTo("Two");
            assertThat(result.getFullName()).isEqualTo("One Two");
            assertThat(result.getPosition()).isEqualTo(employee1.getPosition());
            assertThat(result.getDepartmentName()).isEqualTo("No Department");
        }

        @Test
        void shouldReturnEmployeeWithDepartmentWhenEmployeeAndDepartmentIsNotDeleted() {
            Department department = saveTestDepartment("IT");

            Employee employee1 = saveTestEmployee("Two and", "Three", department);

            EmployeeProjectionDTO result = employeeService.getOne(employee1.getId());

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Two and");
            assertThat(result.getLastName()).isEqualTo("Three");
            assertThat(result.getFullName()).isEqualTo("Two and Three");
            assertThat(result.getPosition()).isEqualTo(employee1.getPosition());
            assertThat(result.getDepartmentName()).isEqualTo("IT");
        }
    }

    @Nested
    @DisplayName("Update tests")
    class UpdateTests {
        @Test
        void shouldReturnUpdatedEmployeeWithoutDepartmentWhenNotDeleted() {
            Employee employee1 = saveTestEmployee();

            EmployeeRequest request = EmployeeRequest.builder()
                    .firstName("Name updated 1")
                    .lastName("Name updated 2")
                    .position("Senior Developer")
                    .salary(new BigDecimal("75000.00"))
                    .build();

            EmployeeProjectionDTO result = employeeService.update(employee1.getId(), request);

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Name updated 1");
            assertThat(result.getLastName()).isEqualTo("Name updated 2");
            assertThat(result.getFullName()).isEqualTo("Name updated 1 Name updated 2");
            assertThat(result.getPosition()).isEqualTo(employee1.getPosition());
            assertThat(result.getDepartmentName()).isEqualTo("No Department");
        }

        @Test
        void shouldUpdatedEmployeeWithDepartmentWhenNotDeleted() {
            Department department = saveTestDepartment("IT");

            Employee employee1 = saveTestEmployeeWithDepartment(department);

            EmployeeRequest request = EmployeeRequest.builder()
                    .firstName("Name updated 1")
                    .lastName("Name updated 2")
                    .position("Senior Developer")
                    .salary(new BigDecimal("75000.00"))
                    .build();

            EmployeeProjectionDTO result = employeeService.update(employee1.getId(), request);

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("Name updated 1");
            assertThat(result.getLastName()).isEqualTo("Name updated 2");
            assertThat(result.getFullName()).isEqualTo("Name updated 1 Name updated 2");
            assertThat(result.getPosition()).isEqualTo(employee1.getPosition());
            assertThat(result.getDepartmentName()).isEqualTo("IT");
        }
    }

    @Nested
    @DisplayName("Soft delete tests")
    class SoftDeleteTests {
        @Test
        void shouldMarkDepartmentAsDeletedWhenExists() {
            Employee employee = saveTestEmployee();

            employeeService.deleteSoft(employee.getId());

            assertThat(employee.isDeleted()).isTrue();
            assertThat(employee.getDeletedAt()).isNotNull();
        }

        @Test
        void shouldNotDeleteAlreadyDeletedDepartment() {
            Employee deletedEmployee = saveDeletedTestEmployee();
            Instant originalDeletedAt = deletedEmployee.getDeletedAt();

            try {
                employeeService.deleteSoft(deletedEmployee.getId());
            } catch (RuntimeException ignored) {
            }

            assertThat(deletedEmployee.getDeletedAt()).isEqualTo(originalDeletedAt);
        }
    }
}
