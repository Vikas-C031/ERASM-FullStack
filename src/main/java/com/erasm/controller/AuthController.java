package com.erasm.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.erasm.dto.request.LoginRequestDTO;
import com.erasm.dto.request.RegisterRequestDTO;
import com.erasm.dto.response.LoginResponseDTO;
import com.erasm.dto.response.RegisterResponseDTO;
import com.erasm.service.AuthenticationService;

@RestController
@RequestMapping("/auth")
public class AuthController {
	
	private final AuthenticationService authenticationService;

	public AuthController(AuthenticationService authenticationService) {
		super();
		this.authenticationService = authenticationService;
	}
	
	@PostMapping("/logout")
    public ResponseEntity<Void> logout(@org.springframework.web.bind.annotation.RequestAttribute("sessionClaims")
            io.jsonwebtoken.Claims claims,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            com.erasm.security.CustomUserDetails principal) {
        authenticationService.logout(claims, principal);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
	public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto){
		
		return ResponseEntity.ok(authenticationService.login(dto));
	}
	
	@PostMapping("/register")
	public ResponseEntity<RegisterResponseDTO> register(
	        @Valid @RequestBody RegisterRequestDTO request) {

	    RegisterResponseDTO response =
	            authenticationService.register(request);

	    return ResponseEntity
	            .status(HttpStatus.CREATED)
	            .body(response);
	}

    @org.springframework.web.bind.annotation.GetMapping("/setup")
    public boolean setupAvailable() {
        return authenticationService.setupAvailable();
    }
}
