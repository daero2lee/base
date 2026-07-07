package com.dweax.platform.user.domain;

import com.dweax.platform.common.domain.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Platform user. Created or updated on OAuth2 login and exposed through the user CRUD API. */
@Entity
@Table(name = "users")
public class User extends BaseTimeEntity {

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

    protected User() {
    }

    public User(String email, String nickname, Provider provider, Role role) {
        this.email = email;
        this.nickname = nickname;
        this.provider = provider;
        this.role = role;
    }

    /** Applies mutable profile changes; null arguments leave the current value unchanged. */
    public void update(String nickname, Role role) {
        if (nickname != null) {
            this.nickname = nickname;
        }
        if (role != null) {
            this.role = role;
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
