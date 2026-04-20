package com.example.projections.services;

import com.example.projections.entities.Employee;
import com.example.projections.entities.Book;
import com.example.projections.repositories.EmployeeRepository;
import com.example.projections.repositories.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import java.time.Instant;
import java.time.Year;
import java.util.Set;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public abstract class BaseServiceTest {
    @Autowired
    protected DepartmentRepository departmentRepository;

    @Autowired
    protected EmployeeRepository employeeRepository;

    protected Employee saveTestAuthor() {
        Employee employee = Employee.builder()
                .name("Author One")
                .build();
        return employeeRepository.save(employee);
    }

    protected Employee saveAnotherTestAuthor() {
        Employee employee = Employee.builder()
                .name("Author Two")
                .build();
        return employeeRepository.save(employee);
    }

    protected Employee saveTestAuthor3() {
        Employee employee = Employee.builder()
                .name("Author Three")
                .build();
        return employeeRepository.save(employee);
    }

    protected Employee saveDeletedTestAuthor() {
        Employee employee = Employee.builder()
                .name("Deleted Author")
                .deletedAt(Instant.now())
                .build();
        return employeeRepository.save(employee);
    }

    protected Book saveTestBook(Set<Employee> employees) {
        Book book = Book.builder()
                .title("Test Book")
                .publicationYear(Year.of(2020))
                .pageCount(100)
                .isHardcover(true)
                .employees(employees)
                .build();
        return departmentRepository.save(book);
    }

    protected Book saveAnotherTestBook(Set<Employee> employees) {
        Book book = Book.builder()
                .title("Another Book")
                .publicationYear(Year.of(2019))
                .pageCount(200)
                .isHardcover(false)
                .employees(employees)
                .deletedAt(null)
                .build();
        return departmentRepository.save(book);
    }

    protected Book saveDeletedTestBook(Set<Employee> employees) {
        Book book = Book.builder()
                .title("Deleted Book")
                .publicationYear(Year.of(2019))
                .pageCount(200)
                .isHardcover(false)
                .employees(employees)
                .deletedAt(Instant.now())
                .build();
        return departmentRepository.save(book);
    }

    protected Book getBaseBook() {
        return Book.builder()
                .publicationYear(Year.now())
                .pageCount(34)
                .isHardcover(true)
                .employees(Set.of())
                .deletedAt(null)
                .build();
    }

    protected Book saveBookWith3Authors(String bookName) {
        Employee activeEmployee = saveTestAuthor();
        Employee a1 = employeeRepository.save(activeEmployee.toBuilder().id(null).name("A1").build());
        Employee a2 = employeeRepository.save(activeEmployee.toBuilder().id(null).name("A2").build());
        Employee a3 = employeeRepository.save(activeEmployee.toBuilder().id(null).name("A3").build());
        Book book = getBaseBook().toBuilder()
                .title(bookName)
                .employees(Set.of(a1, a2, a3))
                .build();
        return departmentRepository.save(book);
    }
}