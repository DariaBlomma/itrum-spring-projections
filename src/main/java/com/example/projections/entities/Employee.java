package com.example.projections.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String firstName;

    @Column(nullable = false, length = 200)
    private String lastName;

    @Column(nullable = false, length = 200)
    private String position;

    @Column(precision = 19, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal salary = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    private Department department;

    private Instant deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
