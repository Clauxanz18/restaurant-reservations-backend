package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private String username;
    @Column(nullable = false, unique = true) private String email;
    @Column(nullable = false) private String password;
    @Column(name = "full_name") private String fullName;
    @Column(nullable = false) @Builder.Default private Boolean enabled = true;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    @Builder.Default private Set<Role> roles = new HashSet<>();
    @Column(name = "created_on") private LocalDateTime createdOn;
    @Column(name = "last_login") private LocalDateTime lastLogin;

    @PrePersist
    protected void onCreate() { createdOn = LocalDateTime.now(); }
}
