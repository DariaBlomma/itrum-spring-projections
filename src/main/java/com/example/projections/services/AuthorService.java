package com.example.projections.services;

import com.example.projections.dtos.authors.AuthorRequest;
import com.example.projections.dtos.authors.AuthorResponse;
import com.example.projections.entities.Employee;
import com.example.projections.entities.Book;
import com.example.projections.exceptions.InvalidRequestException;
import com.example.projections.exceptions.ResourceNotFoundException;
import com.example.projections.mappers.AuthorMapper;
import com.example.projections.repositories.EmployeeRepository;
import com.example.projections.repositories.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthorService {
    private final EmployeeRepository employeeRepository;
    private final AuthorMapper authorMapper;
    private final BookRepository bookRepository;

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Employee employee = authorMapper.toEntity(request);
        Set<Long> requestIds = request.getBookIds();
        if (!requestIds.isEmpty()) {
            List<Book> activeBooks = bookRepository.findActiveByIds(request.getBookIds());
            checkBooksOfRequest(activeBooks, requestIds);
            employee.setBooks(new HashSet<>(activeBooks));
        } else {
            employee.setBooks(new HashSet<>());
        }
        Employee saved = employeeRepository.save(employee);
        return authorMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public AuthorResponse getOne(Long authorId) {
        Employee employee = employeeRepository.findActiveById(authorId).orElseThrow(
                () -> new ResourceNotFoundException("Author does not exist or deleted with such id " + authorId)
        );
        return authorMapper.toResponse(employee);
    }

    private void checkBooksOfRequest(List<Book> activeBooks, Set<Long> requestIds) {
        if (activeBooks.size() < requestIds.size()) {
            Set<Long> foundIds = activeBooks.stream()
                    .map(Book::getId)
                    .collect(Collectors.toSet());

            Set<Long> invalidIds = requestIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toSet());
            throw new InvalidRequestException("Some books do not exist or were deleted. Invalid ids are: " + invalidIds);
        }
    }
}
