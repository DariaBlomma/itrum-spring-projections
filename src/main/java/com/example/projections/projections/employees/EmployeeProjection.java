package com.example.projections.projections.employees;

import com.example.projections.entities.Department;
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
        return getFirstName() + " " + getLastName();
    }

    default String getDepartmentName() {
        Department dept = getDepartment();
        if (dept == null || dept.isDeleted()) {
            return "No Department";
        }
        return dept.getName();
    }
}
