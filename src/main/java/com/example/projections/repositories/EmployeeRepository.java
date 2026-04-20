package com.example.projections.repositories;

import com.example.projections.dtos.employees.EmployeeRequest;
import com.example.projections.entities.Employee;
import com.example.projections.projections.employees.EmployeeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<EmployeeProjection> findEmployeeById(Long id);

    @Query("""
        SELECT e
        FROM Employee e
        LEFT JOIN FETCH e.department d
        WHERE e.id = :id
        AND e.deletedAt IS NULL
        """)
    Optional<EmployeeProjection> findActiveById(@Param("id") Long id);

    @Query("""
        SELECT e
        FROM Employee e
        LEFT JOIN FETCH e.department d
        WHERE e.id = :id
        AND e.deletedAt IS NULL
        """)
    Optional<Employee> findActiveEmployeeById(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT e
        FROM Employee e
        LEFT JOIN FETCH e.department d
        WHERE e.id IN :ids
        AND e.deletedAt IS NULL
        """)
    List<EmployeeProjection> findActiveByIds(@Param("ids") List<Long> ids);
}
