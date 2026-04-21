package com.example.projections.dtos.employees;

import com.example.projections.entities.Department;
import com.example.projections.utils.EmployeeProjectionUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@Builder(toBuilder = true)
@RequiredArgsConstructor
@AllArgsConstructor
public class EmployeeProjectionDTO {
    @JsonIgnore
    private String firstName;
    @JsonIgnore
    private String lastName;
    private String position;
    @JsonIgnore
    private Department department;

    public String getFullName() {
        return EmployeeProjectionUtils.getFullName(firstName, lastName);
    }

    public String getDepartmentName() {
        return EmployeeProjectionUtils.getDepartmentName(department);
    }
}
