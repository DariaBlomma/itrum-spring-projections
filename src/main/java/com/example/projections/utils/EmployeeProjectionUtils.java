package com.example.projections.utils;

import com.example.projections.entities.Department;
import com.example.projections.entities.Employee;

public final class EmployeeProjectionUtils {

    private EmployeeProjectionUtils() {
    }

    public static String getFullName(Employee employee) {
        if (employee == null) return "";
        return employee.getFirstName() + " " + employee.getLastName();
    }

    public static String getFullName(String firstName, String lastName) {
        return firstName + " " + lastName;
    }

    public static String getDepartmentName(Department department) {
        if (department == null || department.isDeleted()) {
            return "No Department";
        }
        return department.getName();
    }
}