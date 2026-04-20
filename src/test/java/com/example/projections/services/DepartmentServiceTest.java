package com.example.projections.services;

import com.example.projections.dtos.departments.DepartmentRequest;
import com.example.projections.dtos.departments.DepartmentResponse;
import com.example.projections.entities.Employee;
import com.example.projections.entities.Department;
import com.example.projections.mappers.DepartmentMapperImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hibernate.validator.internal.util.Contracts.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Import({DepartmentService.class, DepartmentMapperImpl.class})
public class DepartmentServiceTest extends BaseServiceTest {
    @Autowired
    private DepartmentService departmentService;

    @Nested
    @DisplayName("Create tests")
    class CreateTests {
        @Test
        void shouldReturnCorrectlyMappedDTOWhenProvidedCorrectRequest() {
            Employee employee1 = saveTestAuthor();
            Employee employee2 = saveAnotherTestAuthor();
            Set<Long> authorIds = Set.of(employee1.getId(), employee2.getId());

            DepartmentRequest request = DepartmentRequest.builder()
                    .title("New Department")
                    .publicationYear(Year.of(2023))
                    .pageCount(150)
                    .isHardcover(false)
                    .authorIds(authorIds)
                    .build();

            DepartmentResponse response = departmentService.create(request);

            DepartmentResponse expected = DepartmentResponse.builder()
                    .title("New Department")
                    .publicationYear(Year.of(2023))
                    .pageCount(150)
                    .isHardcover(false)
                    .authorIds(authorIds)
                    .deletedAt(null)
                    .build();

            assertThat(response).usingRecursiveComparison().ignoringFields("id").isEqualTo(expected);
        }

        @Test
        void shouldSaveAuthorsToDBWhenAuthorsNotDeleted() {
            Employee employee1 = saveTestAuthor();
            Employee employee2 = saveAnotherTestAuthor();
            Set<Long> authorIds = Set.of(employee1.getId(), employee2.getId());

            DepartmentRequest request = DepartmentRequest.builder()
                    .title("New Department")
                    .publicationYear(Year.of(2023))
                    .pageCount(150)
                    .isHardcover(false)
                    .authorIds(authorIds)
                    .build();

            DepartmentResponse response = departmentService.create(request);

            Department saved = departmentRepository.findById(response.getId()).orElseThrow();
            Set<Employee> expected = Set.of(employee1, employee2);
            assertThat(saved.getEmployees()).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("Get one")
    class GetOneTests {
        @Test
        void shouldReturnDepartmentWithAuthorsWhenDepartmentIsNotDeleted() {
            Employee employee1 = saveTestAuthor();
            Employee employee2 = saveAnotherTestAuthor();
            Department Department = saveTestDepartment(Set.of(employee1, employee2));

            DepartmentResponse response = departmentService.getOne(Department.getId());

            DepartmentResponse expected = DepartmentResponse.builder()
                    .id(Department.getId())
                    .title(Department.getTitle())
                    .publicationYear(Department.getPublicationYear())
                    .pageCount(Department.getPageCount())
                    .isHardcover(Department.getIsHardcover())
                    .authorIds(Set.of(employee1.getId(), employee2.getId()))
                    .deletedAt(null)
                    .build();

            assertThat(response).usingRecursiveComparison().isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("Get list")
    class GetListTests {
        @Test
        void shouldReturnEmptyPageWhenNoDepartmentsExist() {
            Pageable pageable = PageRequest.of(0, 10, Sort.unsorted());
            Page<DepartmentResponse> result = departmentService.getList(pageable);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
            assertThat(result.getNumber()).isZero();
            assertThat(result.getSize()).isEqualTo(10);
        }

        @Test
        void shouldReturnCorrectTotalCountWhenMultipleAuthorsPerDepartment() {
            save15DepartmentsForPaginationAndCountTest();

            long expectedTotalCount = 15;
            Pageable pageable = PageRequest.of(0, 10, Sort.unsorted());

            Page<DepartmentResponse> result = departmentService.getList(pageable);

            assertThat(result.getTotalElements()).isEqualTo(expectedTotalCount);
            assertThat(result.getTotalPages()).isEqualTo(2); // 15 элементов / 10 = 2 страницы
        }

        @Test
        void shouldReturnDistinctDepartments_WhenDepartmentHasMultipleAuthors() {
            String DepartmentName = "Department With 3 Authors";
            saveDepartmentWith3Authors(DepartmentName); // создает 3 строки в JOIN

            Page<DepartmentResponse> result = departmentService.getList(Pageable.ofSize(10));

            long count = result.getContent().stream()
                    .filter(b -> b.getTitle().equals(DepartmentName))
                    .count();
            assertEquals(1, count, "Department should appear only once despite having 3 authors");
        }

        @Test
        void shouldExcludeDeletedAuthorsFromResponse() {
            Employee activeEmployee = saveTestAuthor();
            Employee deletedEmployee = saveDeletedTestAuthor();
            String DepartmentName = "Department With Mixed Authors";
            Department Department = getBaseDepartment().toBuilder()
                    .title(DepartmentName)
                    .employees(Set.of(activeEmployee, deletedEmployee))
                    .build();
            departmentRepository.save(Department);

            Page<DepartmentResponse> result = departmentService.getList(Pageable.ofSize(10));
            DepartmentResponse resultDepartment = result.getContent().stream()
                    .filter(b -> b.getTitle().equals(DepartmentName))
                            .findFirst()
                    .orElseThrow(() -> new AssertionError("Department not found in response"));

            assertThat(resultDepartment.getAuthorIds()).isEqualTo(Set.of(activeEmployee.getId()));
        }

        @Test
        void shouldExcludeDeletedDepartmentFromResponse() {
            Employee activeEmployee = saveTestAuthor();
            Employee anotherEmployee = saveAnotherTestAuthor();

           saveTestDepartment(Set.of(activeEmployee));
           saveDeletedTestDepartment(Set.of(anotherEmployee, activeEmployee));

            Page<DepartmentResponse> result = departmentService.getList(Pageable.ofSize(10));

            boolean hasDeletedDepartment = result.getContent().stream()
                    .anyMatch(b -> b.getDeletedAt() != null);
            assertFalse(hasDeletedDepartment, "Deleted Departments should be excluded");
        }

        @Test
        void shouldApplyFallbackSort_WhenDepartmentNamesAreIdentical() {
            Employee sharedEmployee = saveTestAuthor();

            Department Department = Department.builder()
                    .title("First Department")
                    .publicationYear(Year.of(2024))
                    .pageCount(100)
                    .isHardcover(true)
                    .employees(Set.of(sharedEmployee))
                    .deletedAt(null)
                    .build();
            Department Department2 = Department.toBuilder().build();
            Department savedDepartment1 = departmentRepository.save(Department);
            Department savedDepartment2 = departmentRepository.save(Department2);

            assertTrue(savedDepartment1.getId() < savedDepartment2.getId(),
                    "Test setup: Department1 should have smaller ID than Department2");

            Pageable pageable = PageRequest.of(0, 10, Sort.by("title").ascending());
            Page<DepartmentResponse> result = departmentService.getList(pageable);

            assertEquals(2, result.getContent().size());

            // 2. Порядок по ID: Department1 (меньший ID) должен идти первым
            // Это доказывает, что fallback-сортировка работает
            List<Long> actualIds = result.getContent().stream()
                    .map(DepartmentResponse::getId)
                    .toList();

            assertEquals(List.of(savedDepartment1.getId(), savedDepartment2.getId()), actualIds,
                    "Departments with same title should be sorted by ID (fallback)");
        }

        /**
         * Создает набор книг для тестирования пагинации и COUNT(DISTINCT).
         * Возвращает список созданных книг.
         * Структура:
         * - 5 книг с 1 автором
         * - 5 книг с 2 авторами (создают дубли строк при JOIN)
         * - 5 книг с 3 авторами (создают еще больше дублей)
         * Итого: 15 книг, но > 15 строк в результирующем сете JOIN.
         */
        private List<Department> save15DepartmentsForPaginationAndCountTest() {
            List<Department> createdDepartments = new ArrayList<>();

            Employee employee1 = saveTestAuthor();
            Employee employee2 = saveAnotherTestAuthor();
            Employee employee3 = saveTestAuthor3();

            Set<Employee> singleEmployeeSet = Set.of(employee1);
            Set<Employee> twoAuthorsSet = Set.of(employee1, employee2);
            Set<Employee> threeAuthorsSet = Set.of(employee1, employee2, employee3);

            // Создаем 5 книг с 1 автором
            for (int i = 0; i < 5; i++) {
                createdDepartments.add(saveTestDepartment(singleEmployeeSet));
            }

            // Создаем 5 книг с 2 авторами
            for (int i = 0; i < 5; i++) {
                createdDepartments.add(saveTestDepartment(twoAuthorsSet));
            }

            // Создаем 5 книг с 3 авторами
            for (int i = 0; i < 5; i++) {
                createdDepartments.add(saveTestDepartment(threeAuthorsSet));
            }

            return createdDepartments;
        }
    }

    @Nested
    @DisplayName("Update tests")
    class UpdateTests {
        @Test
        void shouldReturnUpdatedDepartmentWhenNotDeleted() {
            Employee employee1 = saveTestAuthor();
            Employee employee2 = saveAnotherTestAuthor();
            Set<Employee> employees = Set.of(employee1, employee2);
            Department Department = saveTestDepartment(employees);

            Set<Long> authorIds = Set.of(employee2.getId());

            DepartmentRequest request = DepartmentRequest.builder()
                    .title("Updated Title")
                    .publicationYear(Year.of(2024))
                    .pageCount(300)
                    .isHardcover(false)
                    .authorIds(authorIds)
                    .build();

            DepartmentResponse response = departmentService.update(Department.getId(), request);

            DepartmentResponse expected = new DepartmentResponse(
                    Department.getId(),
                    request.getTitle(),
                    request.getPublicationYear(),
                    request.getPageCount(),
                    request.getIsHardcover(),
                    request.getAuthorIds(),
                    null
            );

            assertThat(response).usingRecursiveComparison().isEqualTo(expected);
        }

        @Test
        void shouldUpdateDepartmentAuthorsWhenNewAuthorIdsValid() {
            Employee employee1 = saveTestAuthor();
            Employee employee2 = saveAnotherTestAuthor();
            Employee employee3 = saveTestAuthor3();
            Set<Employee> initialEmployees = Set.of(employee1, employee2);
            Department Department = saveTestDepartment(initialEmployees);

            Set<Long> newAuthorIds = Set.of(employee2.getId(), employee3.getId());
            Set<Employee> newEmployees = Set.of(employee2, employee3);

            DepartmentRequest request = DepartmentRequest.builder()
                    .title(Department.getTitle())
                    .publicationYear(Department.getPublicationYear())
                    .pageCount(Department.getPageCount())
                    .isHardcover(Department.getIsHardcover())
                    .authorIds(newAuthorIds)
                    .build();

            DepartmentResponse response = departmentService.update(Department.getId(), request);
            Department updatedDepartment = departmentRepository.findById(Department.getId()).orElseThrow();

            DepartmentResponse expected = new DepartmentResponse(
                    Department.getId(),
                    request.getTitle(),
                    request.getPublicationYear(),
                    request.getPageCount(),
                    request.getIsHardcover(),
                    newAuthorIds,
                    null
            );

            assertThat(response).usingRecursiveComparison().isEqualTo(expected);
            assertThat(updatedDepartment.getEmployees()).isEqualTo(newEmployees);
        }

        @Test
        void shouldNotUpdateDepartmentWhenDeleted() {
            Employee employee1 = saveTestAuthor();
            Employee deletedEmployee = saveDeletedTestAuthor();
            Department Department = saveTestDepartment(Set.of(employee1));

            Set<Long> newAuthorIds = Set.of(employee1.getId(), deletedEmployee.getId());

            DepartmentRequest request = DepartmentRequest.builder()
                    .title(Department.getTitle())
                    .publicationYear(Department.getPublicationYear())
                    .pageCount(Department.getPageCount())
                    .isHardcover(Department.getIsHardcover())
                    .authorIds(newAuthorIds)
                    .build();

            try {
                departmentService.update(Department.getId(), request);
            } catch (RuntimeException ignored) {
            }

            Department notUpdatedDepartment = departmentRepository.findById(Department.getId()).orElseThrow();
            assertThat(notUpdatedDepartment).usingRecursiveComparison().isEqualTo(Department);
        }
    }

    @Nested
    @DisplayName("Soft delete tests")
    class SoftDeleteTests {
        @Test
        void shouldMarkDepartmentAsDeletedWhenExists() {
            Employee employee = saveTestAuthor();
            Department Department = saveTestDepartment(Set.of(employee));

            departmentService.deleteSoft(Department.getId());

            assertThat(Department.isDeleted()).isTrue();
            assertThat(Department.getDeletedAt()).isNotNull();
        }

        @Test
        void shouldNotDeleteAlreadyDeletedDepartment() {
            Employee employee = saveTestAuthor();
            Department deletedDepartment = saveDeletedTestDepartment(Set.of(employee));
            Instant originalDeletedAt = deletedDepartment.getDeletedAt();

            try {
                departmentService.deleteSoft(deletedDepartment.getId());
            } catch (RuntimeException ignored) {
            }

            assertThat(deletedDepartment.getDeletedAt()).isEqualTo(originalDeletedAt);
        }
    }
}
