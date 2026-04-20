package com.example.projections.services;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.BookResponse;
import com.example.projections.entities.Employee;
import com.example.projections.entities.Book;
import com.example.projections.exceptions.ConflictException;
import com.example.projections.exceptions.InvalidRequestException;
import com.example.projections.exceptions.ResourceNotFoundException;
import com.example.projections.mappers.DepartmentMapper;
import com.example.projections.repositories.EmployeeRepository;
import com.example.projections.repositories.DepartmentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final EmployeeRepository employeeRepository;

    private final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "title",
            "publicationYear",
            "pageCount",
            "isHardcover"
    );

    @Transactional
    public BookResponse create(DepartmentRequest request) {
        Book book = departmentMapper.toEntity(request);
        List<Employee> activeEmployees = employeeRepository.findActiveByIds(request.getAuthorIds());
        checkAuthorsOfRequest(activeEmployees, request.getAuthorIds());
        book.setEmployees(new HashSet<>(activeEmployees));
        Book saved = departmentRepository.save(book);
        return departmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BookResponse getOne(Long bookId) {
        Book book = departmentRepository.findActiveByIdWithAuthors(bookId).orElseThrow(
                () -> new ResourceNotFoundException("Book does not exist or deleted with such id " + bookId));
        return departmentMapper.toResponse(book);
    }

    @Transactional(readOnly = true)
    public Page<BookResponse> getList(Pageable pageable) {
        validateSortFields(pageable.getSort());
        Pageable stablePageable = addFallbackSort(pageable);
        Page<Book> bookPage = departmentRepository.findAllActiveWithAuthorsPaginated(stablePageable);
        return bookPage.map(departmentMapper::toResponse);
    }

    @Transactional
    public BookResponse update(Long bookId, DepartmentRequest request) {
        Book book = departmentRepository.findActiveByIdWithAuthors(bookId).orElseThrow(
                () -> new ResourceNotFoundException("Book does not exist or deleted with such id " + bookId));
        Set<Long> requestIds = request.getAuthorIds();
        List<Employee> activeEmployees = employeeRepository.findActiveByIds(requestIds);
        checkAuthorsOfRequest(activeEmployees, request.getAuthorIds());
        departmentMapper.update(request, book);
        book.setEmployees(new HashSet<>(activeEmployees));
        return departmentMapper.toResponse(book);
    }

    @Transactional
    public void deleteSoft(Long bookId) {
        Book book = departmentRepository.findById(bookId).orElseThrow(
                () -> new ResourceNotFoundException("Book does not exist such ids " + bookId));
        if (book.isDeleted()) {
            throw new ConflictException("Book is already deleted");
        }
        book.setDeletedAt(Instant.now());
    }

    private void checkAuthorsOfRequest(List<Employee> activeEmployees, Set<Long> requestIds) {
        if (activeEmployees.size() < requestIds.size()) {
            Set<Long> foundIds = activeEmployees.stream()
                    .map(Employee::getId)
                    .collect(Collectors.toSet());

            Set<Long> invalidIds = requestIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toSet());
            throw new InvalidRequestException("Some authors do not exist or were deleted. Invalid ids are: " + invalidIds);
        }
    }

    private void validateSortFields(Sort sort) {
        for (Sort.Order order : sort) {
            String prop = order.getProperty();
            if (!ALLOWED_SORT_FIELDS.contains(prop)) {
                throw new InvalidRequestException("Such property is not supported for sorting " + prop);
            }
        }
    }

    private Pageable addFallbackSort(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by("id").ascending());
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
