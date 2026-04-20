package com.example.projections.mappers;

import com.example.projections.dtos.employees.EmployeeProjectionDTO;
import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.entities.Employee;
import com.example.projections.projections.employees.EmployeeProjection;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Employee toEntity(EmployeeRequest request);

    EmployeeProjectionDTO toResponse(Employee employee);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void update(EmployeeRequest request, @MappingTarget Employee employee);

    default EmployeeProjectionDTO projectionToDto(EmployeeProjection projection) {
        if (projection == null) return null;

        return EmployeeProjectionDTO.builder()
                .firstName(projection.getFirstName())
                .lastName(projection.getLastName())
                .position(projection.getPosition())
                .department(projection.getDepartment())
                .build();
    }
}
