package com.example.projections.mappers;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.DepartmentResponse;
import com.example.projections.entities.Department;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employees", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Department toEntity(DepartmentRequest request);

    DepartmentResponse toResponse(Department department);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employees", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void update(DepartmentRequest request, @MappingTarget Department department);
}
