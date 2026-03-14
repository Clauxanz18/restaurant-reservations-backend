package com.reservations.api.repository;
import com.reservations.api.model.Reservation;
import com.reservations.api.model.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByConfirmationCode(String confirmationCode);
    Page<Reservation> findByRestaurantId(Long restaurantId, Pageable pageable);
    Page<Reservation> findByRestaurantIdAndReservationDate(Long restaurantId, LocalDate date, Pageable pageable);
    Page<Reservation> findByRestaurantIdAndStatus(Long restaurantId, ReservationStatus status, Pageable pageable);
    Page<Reservation> findByRestaurantIdAndReservationDateAndStatus(Long restaurantId, LocalDate date, ReservationStatus status, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses " +
           "AND r.startTime < :endTime AND r.endTime > :startTime")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r FROM Reservation r WHERE r.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses")
    List<Reservation> findByRestaurantIdAndDateAndStatuses(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date,
            @Param("statuses") List<ReservationStatus> statuses);

    boolean existsByTableIdAndReservationDateGreaterThanEqualAndStatusIn(Long tableId, LocalDate date, List<ReservationStatus> statuses);
}
