package com.example.projections.mappers;

import com.example.projections.dtos.books.BookRequest;
import com.example.projections.dtos.books.BookResponse;
import com.example.projections.entities.Employee;
import com.example.projections.entities.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface BookMapper {
    Book toEntity(BookRequest request);

    @Mapping(source = "authors", target = "authorIds")
    BookResponse toResponse(Book book);

    default Set<Long> mapAuthorsToIds(Collection<Employee> employees) {
        if (employees == null) return Set.of();
        return employees.stream()
                .filter(author -> !author.isDeleted())
                .map(Employee::getId)
                .collect(Collectors.toUnmodifiableSet());
    }

    void update(BookRequest request, @MappingTarget Book user);
}
