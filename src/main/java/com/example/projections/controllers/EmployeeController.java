package com.example.projections.controllers;

import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.projections.employees.EmployeeProjection;
import com.example.projections.services.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/authors")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeProjection create(@Valid @RequestBody EmployeeRequest request) {
        return employeeService.create(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EmployeeProjection getOne(@PathVariable("id") Long employeeId) {
        return employeeService.getOne(employeeId);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EmployeeProjection update(@PathVariable("id") Long employeeId, @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(employeeId, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSoft(@PathVariable("id") Long employeeId) {
        employeeService.deleteSoft(employeeId);
    }
}
