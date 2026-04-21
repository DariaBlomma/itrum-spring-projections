package com.example.projections.services;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.DepartmentResponse;
import com.example.projections.entities.Department;
import com.example.projections.exceptions.ConflictException;
import com.example.projections.exceptions.ResourceNotFoundException;
import com.example.projections.mappers.DepartmentMapper;
import com.example.projections.repositories.EmployeeRepository;
import com.example.projections.repositories.DepartmentRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        Department department = departmentMapper.toEntity(request);
        Department saved = departmentRepository.save(department);
        return departmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getOne(Long departmentId) {
        Department department = departmentRepository.findActiveById(departmentId).orElseThrow(
                () -> new ResourceNotFoundException("Department does not exist or deleted with such id " + departmentId));
        return departmentMapper.toResponse(department);
    }

    @Transactional
    public DepartmentResponse update(Long departmentId, DepartmentRequest request) {
        Department department = departmentRepository.findActiveById(departmentId).orElseThrow(
                () -> new ResourceNotFoundException("Department does not exist or deleted with such id " + departmentId));
        departmentMapper.update(request, department);
        return departmentMapper.toResponse(department);
    }

    @Transactional
    public void deleteSoft(Long departmentId) {
        Department department = departmentRepository.findById(departmentId).orElseThrow(
                () -> new ResourceNotFoundException("Department does not exist such ids " + departmentId));
        if (department.isDeleted()) {
            throw new ConflictException("Department is already deleted");
        }
        department.setDeletedAt(Instant.now());
    }
}
