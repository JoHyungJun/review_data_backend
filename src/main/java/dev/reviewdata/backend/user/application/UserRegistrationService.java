package dev.reviewdata.backend.user.application;

import dev.reviewdata.backend.user.api.dto.UserRegistrationRequest;
import dev.reviewdata.backend.user.api.dto.UserRegistrationResponse;
import dev.reviewdata.backend.user.domain.DuplicateUserEmailException;
import dev.reviewdata.backend.user.domain.InvalidUserPasswordException;
import dev.reviewdata.backend.user.domain.UserAccount;
import dev.reviewdata.backend.user.infrastructure.persistence.UserAccountRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserRegistrationService {
	private static final String EMAIL_UNIQUE_CONSTRAINT = "uk_app_users_email";

	private final UserAccountRepository userAccountRepository;
	private final PasswordEncoder passwordEncoder;

	public UserRegistrationService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
		this.userAccountRepository = userAccountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public UserRegistrationResponse register(UserRegistrationRequest request) {
		if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new InvalidUserPasswordException();
		}

		String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
		if (userAccountRepository.existsByEmail(normalizedEmail)) {
			throw new DuplicateUserEmailException();
		}

		UserAccount account = UserAccount.register(normalizedEmail, passwordEncoder.encode(request.password()));
		try {
			UserAccount savedAccount = userAccountRepository.saveAndFlush(account);
			return new UserRegistrationResponse(
					savedAccount.getId(),
					savedAccount.getEmail(),
					savedAccount.getCreatedAt()
			);
		} catch (DataIntegrityViolationException exception) {
			if (isEmailUniqueConstraintViolation(exception)) {
				throw new DuplicateUserEmailException(exception);
			}
			throw exception;
		}
	}

	private boolean isEmailUniqueConstraintViolation(Throwable exception) {
		Throwable cause = exception;
		while (cause != null) {
			if (cause instanceof ConstraintViolationException violation
					&& EMAIL_UNIQUE_CONSTRAINT.equals(violation.getConstraintName())) {
				return true;
			}
			cause = cause.getCause();
		}
		return false;
	}
}
