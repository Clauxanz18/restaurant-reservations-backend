package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Restaurant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String address;
    private String phone;
    private String email;
    @Column(nullable = false) private String timezone;
    @Column(name = "opening_time", nullable = false) private LocalTime openingTime;
    @Column(name = "closing_time", nullable = false) private LocalTime closingTime;
    @Column(name = "default_reservation_duration", nullable = false) private Integer defaultReservationDuration;
    @Column(name = "created_on") private LocalDateTime createdOn;
    @Column(name = "updated_on") private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() { createdOn = LocalDateTime.now(); updatedOn = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedOn = LocalDateTime.now(); }
}
