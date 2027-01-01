package com.erasm.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.erasm.entity.Employee;
import com.erasm.entity.Role;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	Optional<Employee> findByEmployeeCode(String employeeCode);
	Optional<Employee> findByEmail(String email);
	boolean existsByEmployeeCode(String employeeCode);
	boolean existsByEmail(String email);
	boolean existsByPhone(String phone);
	List<Employee> findByDepartment(String department);
	List<Employee> findByRole(Role role);
	@org.springframework.data.jpa.repository.Query("""
            select e from Employee e
            where lower(concat(e.firstName, ' ', e.lastName)) like lower(concat('%', :name, '%'))
            """)
    List<Employee> searchByName(@org.springframework.data.repository.query.Param("name") String name);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Employee> findLockedById(Long id);
}
