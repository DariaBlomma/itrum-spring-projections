package com.example.projections.services;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.DepartmentResponse;
import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.entities.Employee;
import com.example.projections.entities.Department;
import com.example.projections.exceptions.ConflictException;
import com.example.projections.exceptions.InvalidRequestException;
import com.example.projections.exceptions.ResourceNotFoundException;
import com.example.projections.mappers.EmployeeMapper;
import com.example.projections.projections.employees.EmployeeProjection;
import com.example.projections.repositories.EmployeeRepository;
import com.example.projections.repositories.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public EmployeeProjection create(EmployeeRequest request) {
        Employee employee = employeeMapper.toEntity(request);
        Department department = departmentRepository.findActiveById(request.getDepartmentId()).orElseThrow(
                () -> new ResourceNotFoundException("Department does not exist or deleted with such id " + request.getDepartmentId()));
        employee.setDepartment(department);
        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EmployeeProjection getOne(Long id) {
        return employeeRepository.findActiveById(id).orElseThrow(
                () -> new ResourceNotFoundException("Employee does not exist or deleted with such id " + id)
        );
    }

    @Transactional
    public EmployeeProjection update(Long employeeId, EmployeeRequest request) {
        Employee employee = employeeRepository.findActiveEmployeeById(employeeId).orElseThrow(
                () -> new ResourceNotFoundException("Employee does not exist or deleted with such id " + employeeId));
        employeeMapper.update(request, employee);
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findActiveById(request.getDepartmentId()).orElseThrow(
                    () -> new ResourceNotFoundException("Department does not exist or deleted with such id " + request.getDepartmentId()));
            employee.setDepartment(department);
        }

        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public void deleteSoft(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(
                () -> new ResourceNotFoundException("Employee does not exist such ids " + employeeId));
        if (employee.isDeleted()) {
            throw new ConflictException("Employee is already deleted");
        }
        employee.setDeletedAt(Instant.now());
    }
}
