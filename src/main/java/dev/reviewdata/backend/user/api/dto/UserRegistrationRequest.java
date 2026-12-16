package dev.reviewdata.backend.user.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(
		@NotBlank @Email @Size(max = 254) String email,
		@NotBlank @Size(min = 8, max = 72) String password
) {

	@Override
	public String toString() {
		return "UserRegistrationRequest[email=" + email + ", password=[REDACTED]]";
	}
}
