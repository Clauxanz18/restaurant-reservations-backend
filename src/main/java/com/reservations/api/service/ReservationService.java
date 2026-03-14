package com.reservations.api.service;

import com.reservations.api.dto.*;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    private static final List<ReservationStatus> BLOCKING_STATUSES =
            List.of(ReservationStatus.CONFIRMED, ReservationStatus.SEATED);

    @Transactional
    public ReservationResponse createReservation(Long restaurantId, ReservationRequest request) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        validateReservationRequest(request, restaurant);

        LocalTime endTime = request.getStartTime()
                .plusMinutes(restaurant.getDefaultReservationDuration());

        RestaurantTable assignedTable = findAvailableTable(
                restaurantId, request.getPartySize(),
                request.getReservationDate(), request.getStartTime(), endTime);

        Reservation reservation = Reservation.builder()
                .restaurant(restaurant)
                .table(assignedTable)
                .confirmationCode(generateConfirmationCode())
                .guestName(request.getGuestName())
                .guestPhone(request.getGuestPhone())
                .guestEmail(request.getGuestEmail())
                .partySize(request.getPartySize())
                .reservationDate(request.getReservationDate())
                .startTime(request.getStartTime())
                .endTime(endTime)
                .status(assignedTable != null ? ReservationStatus.CONFIRMED : ReservationStatus.PENDING)
                .notes(request.getNotes())
                .build();

        return toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse getByConfirmationCode(String confirmationCode) {
        Reservation reservation = reservationRepository.findByConfirmationCode(confirmationCode)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return toResponse(reservation);
    }

    @Transactional
    public ReservationResponse cancelByConfirmationCode(String confirmationCode) {
        Reservation reservation = reservationRepository.findByConfirmationCode(confirmationCode)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (!reservation.getStatus().canTransitionTo(ReservationStatus.CANCELLED)) {
            throw new BadRequestException("Cannot cancel reservation in status: " + reservation.getStatus());
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public PagedResponse<ReservationResponse> listReservations(
            Long restaurantId, LocalDate date, ReservationStatus status, int page, int size) {
        Page<Reservation> reservations;
        PageRequest pageRequest = PageRequest.of(page, size);

        if (date != null && status != null) {
            reservations = reservationRepository.findByRestaurantIdAndReservationDateAndStatus(
                    restaurantId, date, status, pageRequest);
        } else if (date != null) {
            reservations = reservationRepository.findByRestaurantIdAndReservationDate(
                    restaurantId, date, pageRequest);
        } else if (status != null) {
            reservations = reservationRepository.findByRestaurantIdAndStatus(
                    restaurantId, status, pageRequest);
        } else {
            reservations = reservationRepository.findByRestaurantId(restaurantId, pageRequest);
        }

        return PagedResponse.<ReservationResponse>builder()
                .content(reservations.getContent().stream().map(this::toResponse).toList())
                .currentPage(reservations.getNumber())
                .totalPages(reservations.getTotalPages())
                .totalElements(reservations.getTotalElements())
                .build();
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationRequest request) {
        Reservation reservation = findById(id);
        Restaurant restaurant = reservation.getRestaurant();

        if (request.getGuestName() != null) reservation.setGuestName(request.getGuestName());
        if (request.getGuestPhone() != null) reservation.setGuestPhone(request.getGuestPhone());
        if (request.getGuestEmail() != null) reservation.setGuestEmail(request.getGuestEmail());
        if (request.getNotes() != null) reservation.setNotes(request.getNotes());

        if (request.getPartySize() != null) reservation.setPartySize(request.getPartySize());
        if (request.getReservationDate() != null) reservation.setReservationDate(request.getReservationDate());
        if (request.getStartTime() != null) {
            reservation.setStartTime(request.getStartTime());
            reservation.setEndTime(request.getStartTime()
                    .plusMinutes(restaurant.getDefaultReservationDuration()));
        }

        // Re-run auto-assignment if date/time/party changed, excluding self from conflicts
        if (request.getReservationDate() != null || request.getStartTime() != null || request.getPartySize() != null) {
            RestaurantTable newTable = findAvailableTable(
                    restaurant.getId(), reservation.getPartySize(),
                    reservation.getReservationDate(), reservation.getStartTime(), reservation.getEndTime(),
                    reservation.getId());
            reservation.setTable(newTable);
            reservation.setStatus(newTable != null ? ReservationStatus.CONFIRMED : ReservationStatus.PENDING);
        }

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse changeStatus(Long id, ReservationStatus newStatus) {
        Reservation reservation = findById(id);
        if (!reservation.getStatus().canTransitionTo(newStatus)) {
            throw new BadRequestException(
                    "Cannot transition from " + reservation.getStatus() + " to " + newStatus);
        }
        reservation.setStatus(newStatus);
        return toResponse(reservationRepository.save(reservation));
    }

    private RestaurantTable findAvailableTable(Long restaurantId, int partySize,
                                                LocalDate date, LocalTime startTime, LocalTime endTime) {
        return findAvailableTable(restaurantId, partySize, date, startTime, endTime, null);
    }

    private RestaurantTable findAvailableTable(Long restaurantId, int partySize,
                                                LocalDate date, LocalTime startTime, LocalTime endTime,
                                                Long excludeReservationId) {
        List<RestaurantTable> candidates = tableRepository.findByRestaurantIdAndIsActiveTrue(restaurantId)
                .stream()
                .filter(t -> t.getCapacity() >= partySize)
                .sorted(Comparator.comparingInt(RestaurantTable::getCapacity))
                .toList();

        for (RestaurantTable table : candidates) {
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    table.getId(), date, startTime, endTime, BLOCKING_STATUSES);
            // Exclude the current reservation from conflicts (for updates)
            if (excludeReservationId != null) {
                conflicts = conflicts.stream()
                        .filter(r -> !r.getId().equals(excludeReservationId))
                        .toList();
            }
            if (conflicts.isEmpty()) {
                return table;
            }
        }
        return null;
    }

    private void validateReservationRequest(ReservationRequest request, Restaurant restaurant) {
        if (request.getGuestPhone() == null && request.getGuestEmail() == null) {
            throw new BadRequestException("Guest must provide at least phone or email");
        }
        if (request.getReservationDate() != null && !request.getReservationDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Reservation date must be in the future");
        }
        LocalTime start = request.getStartTime();
        LocalTime endTime = start.plusMinutes(restaurant.getDefaultReservationDuration());
        if (start.isBefore(restaurant.getOpeningTime()) || !start.isBefore(restaurant.getClosingTime()) || endTime.isAfter(restaurant.getClosingTime())) {
            throw new BadRequestException("Reservation time must be within restaurant operating hours ("
                    + restaurant.getOpeningTime() + " - " + restaurant.getClosingTime() + ")");
        }
    }

    private Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private String generateConfirmationCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ReservationResponse toResponse(Reservation r) {
        return ReservationResponse.builder()
                .id(r.getId())
                .restaurantId(r.getRestaurant().getId())
                .restaurantName(r.getRestaurant().getName())
                .tableId(r.getTable() != null ? r.getTable().getId() : null)
                .tableNumber(r.getTable() != null ? r.getTable().getTableNumber() : null)
                .confirmationCode(r.getConfirmationCode())
                .guestName(r.getGuestName())
                .guestPhone(r.getGuestPhone())
                .guestEmail(r.getGuestEmail())
                .partySize(r.getPartySize())
                .reservationDate(r.getReservationDate())
                .startTime(r.getStartTime())
                .endTime(r.getEndTime())
                .status(r.getStatus().name())
                .notes(r.getNotes())
                .createdOn(r.getCreatedOn())
                .build();
    }
}
