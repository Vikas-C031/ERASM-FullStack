package com.erasm.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.erasm.dto.request.ChangePasswordRequestDTO;
import com.erasm.dto.request.UserRequestDTO;
import com.erasm.dto.response.UserResponseDTO;
import com.erasm.entity.Employee;
import com.erasm.entity.User;
import com.erasm.exception.EmployeeNotFoundException;
import com.erasm.exception.UserNotFoundException;
import com.erasm.mapper.UserMapper;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.UserRepository;

@Service
@org.springframework.transaction.annotation.Transactional
public class UserService {
	
	private final UserRepository userRepository;
	private final EmployeeRepository employeeRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final AuditLogService auditLogService;
	
	private static final Logger logger =LoggerFactory.getLogger(UserService.class);
	
	public UserService(UserRepository userRepository, EmployeeRepository employeeRepository, UserMapper userMapper,
			PasswordEncoder passwordEncoder,AuditLogService auditLogService) {
		
		this.userRepository = userRepository;
		this.employeeRepository = employeeRepository;
		this.userMapper = userMapper;
		this.passwordEncoder = passwordEncoder;
		this.auditLogService=auditLogService;
	}
	
	public UserResponseDTO createUser(UserRequestDTO dto) {
		logger.info("Processing user account change.");
		if (dto.getPassword() == null || dto.getPassword().isBlank()) throw new IllegalArgumentException("Password is required");
		if(userRepository.existsByUsername(dto.getUsername())) {
			logger.warn("Operation rejected due to invalid or conflicting details.");
			throw new IllegalArgumentException("Username already exists");
		}
		if(userRepository.existsByEmail(dto.getEmail())) {
			logger.warn("Operation rejected due to invalid or conflicting details.");
			throw new IllegalArgumentException("Email already exists");
		}
		Employee employee =employeeRepository.findById(dto.getEmployeeId()).orElseThrow(()->new EmployeeNotFoundException("Employee not found with id: "+dto.getEmployeeId()));
		
		if(userRepository.existsByEmployee(employee)) {
			throw new IllegalArgumentException("Employee already has a user account");
		}
		User user=userMapper.toEntity(dto, employee);
		
		user.setPassword(passwordEncoder.encode(dto.getPassword()));
		User savedUser=userRepository.save(user);
		logger.info("Processing user account change.");
		return userMapper.toResponseDTO(savedUser);
	}
	public List<UserResponseDTO> getAllUsers(){
		List<User> users=userRepository.findAll();
		return userMapper.toResponseDTOList(users);
		
		
	}
	public UserResponseDTO getUserById(Long id) {
		User user=userRepository.findById(id).orElseThrow(()->new UserNotFoundException("User not found with id: "+id));
		return userMapper.toResponseDTO(user);
	}
	
	public UserResponseDTO updateUser(Long id,UserRequestDTO dto) {
		logger.info("Updating user with id: {}", id);
		User existingUser=userRepository.findById(id).orElseThrow(()->new UserNotFoundException("USer not found with id: "+id));
		if(userRepository.existsByUsername(dto.getUsername())
				&& !existingUser.getUsername().equals(dto.getUsername())) {
			throw new IllegalArgumentException("Username already exists");
		}
		if(userRepository.existsByEmail(dto.getEmail())
				&& !existingUser.getEmail().equals(dto.getEmail())) {
			throw new IllegalArgumentException("Email already exists");
		}
		Employee employee = employeeRepository.findById(dto.getEmployeeId()).orElseThrow(() ->new EmployeeNotFoundException("Employee not found with id: " + dto.getEmployeeId()));

		if(userRepository.existsByEmployee(employee)
		            && !existingUser.getEmployee().getId().equals(employee.getId())) {

		        throw new IllegalArgumentException(
		                "Employee already has a user account");
		 }
		 if (com.erasm.security.CustomUserDetails.current().filter(a -> a.getUser().getId().equals(id)
                && !a.getEmployeeId().equals(dto.getEmployeeId())).isPresent())
            throw new IllegalArgumentException("An administrator cannot reassign their own account");
        existingUser.setUsername(dto.getUsername());
		 existingUser.setEmail(dto.getEmail());
		 if (dto.getPassword() != null) {
             if (dto.getPassword().isBlank()) throw new IllegalArgumentException("Password cannot be blank");
             existingUser.setPassword(passwordEncoder.encode(dto.getPassword()));
         }
		 existingUser.setEmployee(employee);
		 User updatedUser = userRepository.save(existingUser);
		 logger.info("Updateduser with id: {}", id);
		 return userMapper.toResponseDTO(updatedUser);
	}
	public void deleteUser(Long id) {
		logger.info("Deleting user with id: {}", id);
		User user=userRepository.findById(id).orElseThrow(()->new UserNotFoundException("User not found with the id: "+id));
		if (com.erasm.security.CustomUserDetails.current().filter(a -> a.getUser().getId().equals(id)).isPresent())
            throw new IllegalArgumentException("An administrator cannot delete their own account");
        userRepository.delete(user);
		logger.info("Deleted user with id: {}", id);
	}
	public void changePassword(
	        Long userId,
	        ChangePasswordRequestDTO dto) {

	    logger.info("Changing password for user id {}", userId);

	    User user = userRepository.findById(userId)
	            .orElseThrow(() ->
	                    new UserNotFoundException(
	                            "User not found with id: " + userId));

	    if (!passwordEncoder.matches(
	            dto.getCurrentPassword(),
	            user.getPassword())) {

	        logger.warn("Operation rejected due to invalid or conflicting details.");

	        throw new IllegalArgumentException(
	                "Current password is incorrect");
	    }

	    if (passwordEncoder.matches(
	            dto.getNewPassword(),
	            user.getPassword())) {

	        logger.warn("Operation rejected due to invalid or conflicting details.");

	        throw new IllegalArgumentException(
	                "New password must be different from current password");
	    }

	    user.setPassword(
	            passwordEncoder.encode(dto.getNewPassword()));

	    userRepository.save(user);

	    auditLogService.recordAction(
	            user.getEmployee(),
	            com.erasm.enums.AuditAction.UPDATE,
	            "User",
	            user.getId(),
	            "Password changed");

	    logger.info("Processing user account change.");
	}
	

}
