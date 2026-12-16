package dev.reviewdata.backend.user.domain;

public class InvalidUserPasswordException extends RuntimeException {

	public InvalidUserPasswordException() {
		super("비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
	}
}
