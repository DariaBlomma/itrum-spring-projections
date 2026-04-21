package com.example.projections.projections.employees;

import com.example.projections.entities.Department;
import com.example.projections.utils.EmployeeProjectionUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;

public interface EmployeeProjection {
    @JsonIgnore
    String getFirstName();
    @JsonIgnore
    String getLastName();
    String getPosition();
    @JsonIgnore
    Department getDepartment();

    default String getFullName() {
        return EmployeeProjectionUtils.getFullName(getFirstName(), getLastName());
    }

    default String getDepartmentName() {
        return EmployeeProjectionUtils.getDepartmentName(getDepartment());
    }
}
