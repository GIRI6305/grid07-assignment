package com.grid07.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "is_premium", nullable = false)
    private boolean isPremium;

    public User() {}

    public User(Long id, String username, boolean isPremium) {
        this.id = id;
        this.username = username;
        this.isPremium = isPremium;
    }

    public static UserBuilder builder() { return new UserBuilder(); }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public boolean isPremium() { return isPremium; }
    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPremium(boolean isPremium) { this.isPremium = isPremium; }

    public static class UserBuilder {
        private Long id;
        private String username;
        private boolean isPremium;
        public UserBuilder id(Long id) { this.id = id; return this; }
        public UserBuilder username(String username) { this.username = username; return this; }
        public UserBuilder isPremium(boolean isPremium) { this.isPremium = isPremium; return this; }
        public User build() { return new User(id, username, isPremium); }
    }
}
