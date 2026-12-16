package dev.reviewdata.backend;

import dev.reviewdata.backend.user.api.controller.UserRegistrationController;
import dev.reviewdata.backend.user.api.dto.UserRegistrationResponse;
import dev.reviewdata.backend.user.application.UserRegistrationService;
import dev.reviewdata.backend.user.domain.DuplicateUserEmailException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRegistrationController.class)
class UserRegistrationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserRegistrationService userRegistrationService;

	@Test
	void registersUserAndReturnsOnlyPublicFields() throws Exception {
		UUID userId = UUID.randomUUID();
		when(userRegistrationService.register(any())).thenReturn(
				new UserRegistrationResponse(userId, "member@example.com", Instant.parse("2026-12-16T00:00:00Z"))
		);

		mockMvc.perform(post("/api/v1/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"member@example.com","password":"correct-horse-battery"}
						"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(userId.toString()))
				.andExpect(jsonPath("$.email").value("member@example.com"))
				.andExpect(jsonPath("$.createdAt").value("2026-12-16T00:00:00Z"))
				.andExpect(jsonPath("$.password").doesNotExist());

		verify(userRegistrationService).register(any());
	}

	@Test
	void rejectsInvalidRegistrationInput() throws Exception {
		mockMvc.perform(post("/api/v1/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"not-an-email","password":"short"}
						"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void returnsConflictWhenEmailAlreadyExists() throws Exception {
		when(userRegistrationService.register(any())).thenThrow(new DuplicateUserEmailException());

		mockMvc.perform(post("/api/v1/users")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"member@example.com","password":"correct-horse-battery"}
						"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.detail").value("이미 등록된 이메일입니다."));
	}
}
