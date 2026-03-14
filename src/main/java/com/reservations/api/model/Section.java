package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sections")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Section {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    @Column(nullable = false) private String name;
    private String description;
    @Column(name = "created_on") private LocalDateTime createdOn;
    @Column(name = "updated_on") private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() { createdOn = LocalDateTime.now(); updatedOn = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedOn = LocalDateTime.now(); }
}
