package com.example.projections.repositories;

import com.example.projections.entities.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface AuthorRepository extends JpaRepository<Employee, Long> {
    @Query("SELECT a FROM Author a WHERE a.id = :id AND a.deletedAt IS NULL")
    Optional<Employee> findActiveById(@Param("id") Long id);

    @Query("SELECT a FROM Author a WHERE a.id IN :ids AND a.deletedAt IS NULL")
    List<Employee> findActiveByIds(@Param("ids") Set<Long> ids);
}
