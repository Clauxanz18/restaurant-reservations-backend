package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurant_tables",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "table_number"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RestaurantTable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;
    @Column(name = "table_number", nullable = false) private String tableNumber;
    @Column(nullable = false) private Integer capacity;
    @Column(name = "is_active", nullable = false) @Builder.Default
    private Boolean isActive = true;
    @Column(name = "created_on") private LocalDateTime createdOn;
    @Column(name = "updated_on") private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() { createdOn = LocalDateTime.now(); updatedOn = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedOn = LocalDateTime.now(); }
}
