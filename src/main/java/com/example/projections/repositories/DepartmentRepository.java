package com.example.projections.repositories;

import com.example.projections.entities.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    @Query("SELECT d FROM Department d WHERE d.id = :id AND d.deletedAt IS NULL")
    Optional<Department> findActiveById(@Param("id") Long id);

    @Query("SELECT d FROM Department d WHERE d.id IN :ids AND d.deletedAt IS NULL")
    List<Department> findActiveByIds(@Param("ids") List<Long> ids);
}
