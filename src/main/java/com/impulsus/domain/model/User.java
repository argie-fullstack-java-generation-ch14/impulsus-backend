package com.impulsus.domain.model;

import java.time.LocalDateTime;

public class User {

    private final Long id;
    private final String name;
    private final String email;
    private final String password;
    private final Role role;
    private final String src;
    private final LocalDateTime createdAt;

    public User(Long id, String name, String email, String password, Role role, String src,
                LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.src = src;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getSrc() { return src; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
