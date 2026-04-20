package com.example.projections.mappers;

import com.example.projections.dtos.authors.AuthorRequest;
import com.example.projections.dtos.authors.AuthorResponse;
import com.example.projections.entities.Employee;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthorMapper {
    Employee toEntity(AuthorRequest request);

    AuthorResponse toResponse(Employee employee);;
}
