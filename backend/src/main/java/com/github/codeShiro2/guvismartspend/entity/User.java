package com.github.codeShiro2.guvismartspend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user")
    private List<Notification> notifications;

    @PrePersist
    void onCreate() { this.createdAt = LocalDateTime.now(); }


    @Column(nullable = false)
    @Builder.Default
    private boolean enabled = false;
}
