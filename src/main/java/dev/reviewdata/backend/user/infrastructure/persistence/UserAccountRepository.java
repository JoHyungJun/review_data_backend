package dev.reviewdata.backend.user.infrastructure.persistence;

import dev.reviewdata.backend.user.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {

	boolean existsByEmail(String email);
}
