package com.example.projections.controllers;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.DepartmentResponse;
import com.example.projections.services.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Departments")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@Valid @RequestBody DepartmentRequest request) {
        return departmentService.create(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DepartmentResponse getOne( @PathVariable("id") Long departmentId) {
        return departmentService.getOne(departmentId);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DepartmentResponse update(@PathVariable("id") Long departmentId, @Valid @RequestBody DepartmentRequest request) {
        return departmentService.update(departmentId, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSoft(@PathVariable("id") Long departmentId) {
        departmentService.deleteSoft(departmentId);
    }
}
