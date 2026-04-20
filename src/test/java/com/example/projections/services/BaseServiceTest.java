package com.example.projections.services;

import com.example.projections.entities.Employee;
import com.example.projections.entities.Department;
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

    protected Department saveTestDepartment(Set<Employee> employees) {
        Department Department = Department.builder()
                .title("Test Department")
                .publicationYear(Year.of(2020))
                .pageCount(100)
                .isHardcover(true)
                .employees(employees)
                .build();
        return departmentRepository.save(Department);
    }

    protected Department saveAnotherTestDepartment(Set<Employee> employees) {
        Department Department = Department.builder()
                .title("Another Department")
                .publicationYear(Year.of(2019))
                .pageCount(200)
                .isHardcover(false)
                .employees(employees)
                .deletedAt(null)
                .build();
        return departmentRepository.save(Department);
    }

    protected Department saveDeletedTestDepartment(Set<Employee> employees) {
        Department Department = Department.builder()
                .title("Deleted Department")
                .publicationYear(Year.of(2019))
                .pageCount(200)
                .isHardcover(false)
                .employees(employees)
                .deletedAt(Instant.now())
                .build();
        return departmentRepository.save(Department);
    }

    protected Department getBaseDepartment() {
        return Department.builder()
                .publicationYear(Year.now())
                .pageCount(34)
                .isHardcover(true)
                .employees(Set.of())
                .deletedAt(null)
                .build();
    }

    protected Department saveDepartmentWith3Authors(String DepartmentName) {
        Employee activeEmployee = saveTestAuthor();
        Employee a1 = employeeRepository.save(activeEmployee.toBuilder().id(null).name("A1").build());
        Employee a2 = employeeRepository.save(activeEmployee.toBuilder().id(null).name("A2").build());
        Employee a3 = employeeRepository.save(activeEmployee.toBuilder().id(null).name("A3").build());
        Department Department = getBaseDepartment().toBuilder()
                .title(DepartmentName)
                .employees(Set.of(a1, a2, a3))
                .build();
        return departmentRepository.save(Department);
    }
}