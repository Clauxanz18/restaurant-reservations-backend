package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "table_id")
    private RestaurantTable table;
    @Column(name = "confirmation_code", nullable = false, unique = true)
    private String confirmationCode;
    @Column(name = "guest_name", nullable = false) private String guestName;
    @Column(name = "guest_phone") private String guestPhone;
    @Column(name = "guest_email") private String guestEmail;
    @Column(name = "party_size", nullable = false) private Integer partySize;
    @Column(name = "reservation_date", nullable = false) private LocalDate reservationDate;
    @Column(name = "start_time", nullable = false) private LocalTime startTime;
    @Column(name = "end_time", nullable = false) private LocalTime endTime;
    @Enumerated(EnumType.STRING) @Column(nullable = false) @Builder.Default
    private ReservationStatus status = ReservationStatus.PENDING;
    private String notes;
    @Column(name = "created_on") private LocalDateTime createdOn;
    @Column(name = "updated_on") private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() { createdOn = LocalDateTime.now(); updatedOn = LocalDateTime.now(); }
    @PreUpdate
    protected void onUpdate() { updatedOn = LocalDateTime.now(); }
}
