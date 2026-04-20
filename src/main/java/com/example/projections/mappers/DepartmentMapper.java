package com.example.projections.mappers;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.DepartmentResponse;
import com.example.projections.entities.Department;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    Department toEntity(DepartmentRequest request);

    DepartmentResponse toResponse(Department department);

    void update(DepartmentRequest request, @MappingTarget Department department);
}
