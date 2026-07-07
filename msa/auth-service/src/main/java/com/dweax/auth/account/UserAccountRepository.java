package com.dweax.auth.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Data access for {@link UserAccount} entities. */
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);
}
