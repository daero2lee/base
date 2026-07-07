package com.dweax.user.repository;

import com.dweax.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

/** Data access for {@link User} entities. */
public interface UserRepository extends JpaRepository<User, Long> {
}
