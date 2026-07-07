package com.dweax.auth.service;

import com.dweax.auth.account.UserAccount;
import com.dweax.auth.account.UserAccountRepository;
import com.dweax.auth.messaging.UserSignupProducer;
import com.dweax.common.event.UserSignupEvent;
import com.dweax.common.exception.BusinessException;
import com.dweax.common.exception.ErrorCode;
import com.dweax.common.security.Provider;
import com.dweax.common.security.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Owns the auth service's user store. On login it upserts the account (keyed by email) and emits
 * the {@code user-signup} event so the rest of the platform can synchronise off the same identity.
 */
@Service
@Transactional(readOnly = true)
public class UserAccountService {

    private final UserAccountRepository repository;
    private final UserSignupProducer userSignupProducer;

    public UserAccountService(UserAccountRepository repository, UserSignupProducer userSignupProducer) {
        this.repository = repository;
        this.userSignupProducer = userSignupProducer;
    }

    /**
     * Creates the account on first login or refreshes the nickname on subsequent logins, keyed by
     * email, then publishes a {@code user-signup} event. Returns the persisted account.
     */
    @Transactional
    public UserAccount upsertOnLogin(String email, String nickname, Provider provider) {
        UserAccount account = repository.findByEmail(email)
                .map(existing -> {
                    existing.updateNickname(nickname);
                    return existing;
                })
                .orElseGet(() -> repository.save(new UserAccount(email, nickname, provider, Role.USER)));
        publishSignup(account);
        return account;
    }

    /**
     * Loads an account by id (used on token refresh to re-issue an access token with fresh claims).
     *
     * @throws BusinessException {@code USER_NOT_FOUND} if the account no longer exists
     */
    public UserAccount getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private void publishSignup(UserAccount account) {
        userSignupProducer.publish(new UserSignupEvent(
                account.getId(),
                account.getEmail(),
                account.getNickname(),
                account.getProvider(),
                account.getRole(),
                Instant.now()));
    }
}
