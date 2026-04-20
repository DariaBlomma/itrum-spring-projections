package com.example.projections.mappers;

import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.entities.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    Employee toEntity(EmployeeRequest request);

    void update(EmployeeRequest request, @MappingTarget Employee employee);
}
