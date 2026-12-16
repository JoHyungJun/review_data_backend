package dev.reviewdata.backend.user.api.controller;

import dev.reviewdata.backend.user.api.dto.UserRegistrationRequest;
import dev.reviewdata.backend.user.api.dto.UserRegistrationResponse;
import dev.reviewdata.backend.user.application.UserRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserRegistrationController {

	private final UserRegistrationService userRegistrationService;

	public UserRegistrationController(UserRegistrationService userRegistrationService) {
		this.userRegistrationService = userRegistrationService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserRegistrationResponse register(@Valid @RequestBody UserRegistrationRequest request) {
		return userRegistrationService.register(request);
	}
}
