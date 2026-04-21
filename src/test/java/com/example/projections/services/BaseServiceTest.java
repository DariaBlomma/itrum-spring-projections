package com.example.projections.services;

import com.example.projections.TestContainersConfig;
import com.example.projections.entities.Employee;
import com.example.projections.entities.Department;
import com.example.projections.repositories.EmployeeRepository;
import com.example.projections.repositories.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;
import java.time.Instant;

//@SpringBootTest
@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY) // remove for testcontainers
public abstract class BaseServiceTest {
    @Autowired
    protected DepartmentRepository departmentRepository;

    @Autowired
    protected EmployeeRepository employeeRepository;

    protected Employee saveTestEmployee() {
        Employee employee = Employee.builder()
                .firstName("John")
                .lastName("Doe")
                .position("Senior Developer")
                .salary(new BigDecimal("75000.00"))
                .build();
        return employeeRepository.save(employee);
    }

    protected Employee saveTestEmployee(String firstName, String lastName, Department department) {
        Employee employee = Employee.builder()
                .firstName(firstName)
                .lastName(lastName)
                .position("Senior Developer")
                .salary(new BigDecimal("75000.00"))
                .department(department)
                .build();
        return employeeRepository.save(employee);
    }

    protected Employee saveTestEmployeeWithDepartment(Department department) {
        Employee employee = Employee.builder()
                .firstName("Mari")
                .lastName("Cybercrime")
                .position("Senior Developer")
                .salary(new BigDecimal("95000.00"))
                .department(department)
                .build();
        return employeeRepository.save(employee);
    }


    protected Employee saveDeletedTestEmployee() {
        Employee deletedEmployee = Employee.builder()
                .firstName("Bob")
                .lastName("Johnson")
                .position("Junior Developer")
                .salary(new BigDecimal("45000.00"))
                .deletedAt(Instant.now())
                .build();
        return employeeRepository.save(deletedEmployee);
    }

    protected Department saveTestDepartment(String name) {
        Department department = Department.builder()
                .name(name)
                .build();
        return departmentRepository.save(department);
    }

    protected Department saveAnotherTestDepartment() {
        Department department = Department.builder()
                .name("Another Department")
                .build();
        return departmentRepository.save(department);
    }

    protected Department saveDeletedTestDepartment() {
        Department department = Department.builder()
                .name("Deleted Department")
                .deletedAt(Instant.now())
                .build();
        return departmentRepository.save(department);
    }
}