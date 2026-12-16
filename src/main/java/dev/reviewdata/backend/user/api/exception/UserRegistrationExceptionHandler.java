package dev.reviewdata.backend.user.api.exception;

import dev.reviewdata.backend.user.domain.DuplicateUserEmailException;
import dev.reviewdata.backend.user.domain.InvalidUserPasswordException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class UserRegistrationExceptionHandler {

	@ExceptionHandler(InvalidUserPasswordException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ProblemDetail handleInvalidPassword(InvalidUserPasswordException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(DuplicateUserEmailException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public ProblemDetail handleDuplicateEmail(DuplicateUserEmailException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
	}
}
