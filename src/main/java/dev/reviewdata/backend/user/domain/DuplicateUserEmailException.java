package dev.reviewdata.backend.user.domain;

public class DuplicateUserEmailException extends RuntimeException {

	public DuplicateUserEmailException() {
		super("이미 등록된 이메일입니다.");
	}

	public DuplicateUserEmailException(Throwable cause) {
		super("이미 등록된 이메일입니다.", cause);
	}
}
