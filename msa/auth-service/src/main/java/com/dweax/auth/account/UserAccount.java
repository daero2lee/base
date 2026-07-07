package com.dweax.auth.account;

import com.dweax.common.security.Provider;
import com.dweax.common.security.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * The auth service's own record of a user. auth-service owns id generation; the id is propagated
 * to the rest of the platform via the {@code user-signup} event so every service keys off the
 * same identity. The nickname is refreshed on each login.
 */
@Entity
@Table(name = "user_accounts")
public class UserAccount extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String nickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Provider provider;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected UserAccount() {
    }

    public UserAccount(String email, String nickname, Provider provider, Role role) {
        this.email = email;
        this.nickname = nickname;
        this.provider = provider;
        this.role = role;
    }

    /** Updates the nickname if a non-null value is supplied. */
    public void updateNickname(String nickname) {
        if (nickname != null) {
            this.nickname = nickname;
        }
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getNickname() {
        return nickname;
    }

    public Provider getProvider() {
        return provider;
    }

    public Role getRole() {
        return role;
    }
}
