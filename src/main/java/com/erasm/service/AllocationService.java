package com.erasm.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.erasm.dto.request.AllocationRequestDTO;
import com.erasm.dto.response.AllocationResponseDTO;
import com.erasm.entity.Allocation;
import com.erasm.entity.Employee;
import com.erasm.entity.Project;
import com.erasm.enums.AllocationStatus;
import com.erasm.enums.AuditAction;
import com.erasm.exception.EmployeeNotFoundException;
import com.erasm.exception.ProjectNotFoundException;
import com.erasm.mapper.AllocationMapper;
import com.erasm.repository.AllocationRepository;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.ProjectRepository;

@Service
@org.springframework.transaction.annotation.Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
public class AllocationService {
	private final AllocationRepository allocationRepository;
    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final Staffing staffing;
    private final AllocationMapper allocationMapper;
    private final AuditLogService auditLogService;
    
    private static final Logger logger =LoggerFactory.getLogger(AllocationService.class);

    public AllocationService(
            AllocationRepository allocationRepository,
            EmployeeRepository employeeRepository,
            ProjectRepository projectRepository,
            Staffing staffing, AllocationMapper allocationMapper,
            AuditLogService auditLogService) {

        this.allocationRepository = allocationRepository;
        this.employeeRepository = employeeRepository;
        this.projectRepository = projectRepository;
        this.staffing = staffing;
        this.allocationMapper = allocationMapper;
        this.auditLogService = auditLogService;
    }
    
    // Serialize changes for the same employee before checking available capacity.
    private void checkCapacity(Employee employee, Project project, AllocationRequestDTO dto, Long ignoredId) {
        if (project.getStatus() == com.erasm.enums.ProjectStatus.COMPLETED) {
            throw new IllegalArgumentException("A completed project cannot receive allocations");
        }
        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        if (dto.getStartDate().isBefore(project.getStartDate()) || dto.getEndDate().isAfter(project.getEndDate()))
            throw new IllegalArgumentException("Assignment dates must fall within the project dates");
        int peak = Staffing.peak(allocationRepository.findByEmployeeAndStatus(employee, AllocationStatus.ACTIVE),
                dto.getStartDate(), dto.getEndDate(), ignoredId, project.getId());
        if (peak + dto.getAllocationPercentage() > 100)
            throw new com.erasm.exception.AllocationException("Only " + (100 - peak) + "% capacity available for these dates");
    }

    public AllocationResponseDTO createAllocation(AllocationRequestDTO dto) {

    	logger.info(
    		    "Allocating employee {} to project {}",
    		    dto.getEmployeeID(),
    		    dto.getProjectId()
    		);
    	
        Employee employee = employeeRepository.findLockedById(dto.getEmployeeID())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: " + dto.getEmployeeID()));

        Project project = projectRepository.findLockedById(dto.getProjectId())
                .orElseThrow(() ->
                        new ProjectNotFoundException(
                                "Project not found with id: " + dto.getProjectId()));

        checkCapacity(employee, project, dto, null);
        Allocation allocation =
                allocationMapper.toEntity(dto, employee, project);

        allocation.setStatus(AllocationStatus.ACTIVE);
        staffing.link(allocation, dto.getRequestId(), dto.getSkillId());

        Allocation savedAllocation =
                allocationRepository.save(allocation);

        auditLogService.recordAction(
                employee,
                AuditAction.CREATE,
                "Allocation",
                savedAllocation.getId(),
                "Employee allocated to project " + project.getProjectName());

        logger.info(
        	    "Allocation created successfully with id: {}",
        	    savedAllocation.getId()
        	);
        return allocationMapper.toResponseDTO(savedAllocation);
    }
    public List<AllocationResponseDTO> getAllAllocations() {

        List<Allocation> allocations = allocationRepository.findAll();

        return allocationMapper.toResponseDTOList(allocations);
    }
    public AllocationResponseDTO getAllocationById(Long id) {

        Allocation allocation = allocationRepository.findById(id)
                .orElseThrow(() ->
                        new jakarta.persistence.EntityNotFoundException("Allocation not found with id: " + id));

        return allocationMapper.toResponseDTO(allocation);
    }
    public AllocationResponseDTO updateAllocation(Long id, AllocationRequestDTO dto) {
        return revise(id, dto, "Allocation updated");
    }

    public void deleteAllocation(Long id) {

    	logger.info(
    		    "Deleting allocation with id: {}",
    		    id
    		);
        Allocation allocation = allocationRepository.findLockedById(id)
                .orElseThrow(() ->
                        new jakarta.persistence.EntityNotFoundException("Allocation not found with id: " + id));

        allocationRepository.delete(allocation);
        staffing.reconcile(allocation.getRequest());

        auditLogService.recordAction(
                allocation.getEmployee(),
                AuditAction.DELETE,
                "Allocation",
                allocation.getId(),
                "Allocation deleted");
        logger.info(
        	    "Allocation deleted successfully."
        	);
    }
    public AllocationResponseDTO releaseAllocation(Long id) {

        logger.info("Releasing allocation {}", id);

        Allocation allocation = allocationRepository.findLockedById(id)
                .orElseThrow(() ->
                        new jakarta.persistence.EntityNotFoundException("Allocation not found with id: " + id));

        if (allocation.getStatus() != AllocationStatus.ACTIVE) {

            logger.warn(
                    "Allocation {} cannot be released because it is {}",
                    id,
                    allocation.getStatus());

            throw new IllegalArgumentException(
                    "Only ACTIVE allocations can be released");
        }

        allocation.setStatus(AllocationStatus.COMPLETED);
        staffing.reconcile(allocation.getRequest());

        Allocation updatedAllocation =
                allocationRepository.save(allocation);

        auditLogService.recordAction(
                allocation.getEmployee(),
                AuditAction.UPDATE,
                "Allocation",
                updatedAllocation.getId(),
                "Allocation released");

        logger.info(
                "Allocation {} released successfully.",
                updatedAllocation.getId());

        return allocationMapper.toResponseDTO(updatedAllocation);
    }
    
    public AllocationResponseDTO reallocateAllocation(
            Long id,
            AllocationRequestDTO dto) {

        return revise(id, dto, "Allocation reallocated");
    }

    private AllocationResponseDTO revise(Long id, AllocationRequestDTO dto, String description) {

        Allocation allocation = allocationRepository.findLockedById(id)
                .orElseThrow(() ->
                        new jakarta.persistence.EntityNotFoundException("Allocation not found with id: " + id));

        if (allocation.getStatus() != AllocationStatus.ACTIVE) {

            logger.warn(
                    "Allocation {} is {} and cannot be reallocated.",
                    id,
                    allocation.getStatus());

            throw new IllegalArgumentException(
                    "Only active allocations can be changed");
        }

        Employee employee = employeeRepository.findLockedById(dto.getEmployeeID())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: "
                                        + dto.getEmployeeID()));

        Project project = projectRepository.findLockedById(dto.getProjectId())
                .orElseThrow(() ->
                        new ProjectNotFoundException(
                                "Project not found with id: "
                                        + dto.getProjectId()));

        checkCapacity(employee, project, dto, id);
        var previous = allocation.getRequest();
        allocation.setEmployee(employee);
        allocation.setProject(project);
        allocation.setAllocationPercentage(dto.getAllocationPercentage());
        allocation.setProjectRole(dto.getProjectRole());
        allocation.setStartDate(dto.getStartDate());
        allocation.setEndDate(dto.getEndDate());
        staffing.link(allocation, dto.getRequestId(), dto.getSkillId());
        staffing.reconcile(previous);

        Allocation updatedAllocation =
                allocationRepository.save(allocation);

        auditLogService.recordAction(
                employee,
                AuditAction.UPDATE,
                "Allocation",
                updatedAllocation.getId(),
                description);

        logger.info(
                "Allocation {} reallocated successfully.",
                updatedAllocation.getId());

        return allocationMapper.toResponseDTO(updatedAllocation);
    }
    
    public List<AllocationResponseDTO> getAllocationsByEmployee(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id: " + employeeId));

        List<Allocation> allocations =
                allocationRepository.findByEmployee(employee);

        return allocationMapper.toResponseDTOList(allocations);
    }
    public List<AllocationResponseDTO> getAllocationsByProject(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ProjectNotFoundException(
                                "Project not found with id: " + projectId));

        List<Allocation> allocations =
                allocationRepository.findByProject(project);

        return allocationMapper.toResponseDTOList(allocations);
    }
    
    
    

}
