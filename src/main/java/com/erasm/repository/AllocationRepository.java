package com.erasm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.erasm.entity.Allocation;
import com.erasm.entity.Employee;
import com.erasm.entity.Project;
import com.erasm.enums.AllocationStatus;

@Repository
public interface AllocationRepository extends JpaRepository<Allocation, Long>{

	List<Allocation> findByStatus(AllocationStatus status);
	List<Allocation> findByEmployeeAndStatus(Employee employee, AllocationStatus status);
	List<Allocation> findByEmployee(Employee employee);
	List<Allocation> findByProject(Project project);
	boolean existsByProjectAndStatus(Project project, AllocationStatus status);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    java.util.Optional<Allocation> findLockedById(Long id);

    List<Allocation> findByRequest(com.erasm.entity.ResourceRequest request);

    @org.springframework.data.jpa.repository.Query("""
        select a from Allocation a where a.status = com.erasm.enums.AllocationStatus.ACTIVE
        and a.startDate <= :end and a.endDate >= :start
        """)
    List<Allocation> overlapping(java.time.LocalDate start, java.time.LocalDate end);

    default List<Allocation> current() {
        var day = java.time.LocalDate.now();
        return overlapping(day, day);
    }
}
