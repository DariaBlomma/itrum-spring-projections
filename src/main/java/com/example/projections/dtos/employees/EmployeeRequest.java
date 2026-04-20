package com.example.projections.dtos.employees;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@RequiredArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {
    @NotNull(message = "Firstname is required")
    @Size(min = 2, max = 200, message = "Firstname must be between 2 and 200 characters")
    private String firstName;

    @NotNull(message = "Lastname is required")
    @Size(min = 2, max = 200, message = "Lastname must be between 2 and 200 characters")
    private String lastName;

    @NotNull(message = "Position is required")
    @Size(min = 2, max = 200, message = "Position must be between 2 and 200 characters")
    private String position;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.01", message = "Salary must be greater than 0")
    @DecimalMax(value = "1000000.00", message = "Salary cannot exceed 1,000,000")
    @Digits(integer = 10, fraction = 2, message = "Salary must have at most 2 decimal places")
    private BigDecimal salary;

    private Long departmentId;
}
