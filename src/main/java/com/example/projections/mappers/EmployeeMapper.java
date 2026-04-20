package com.example.projections.mappers;

import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.entities.Employee;
import com.example.projections.projections.employees.EmployeeProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    Employee toEntity(EmployeeRequest request);

    EmployeeProjection toResponse(Employee employee);

    @Mapping(target = "departmentId", ignore = true)
    void update(EmployeeRequest request, @MappingTarget Employee employee);
}
