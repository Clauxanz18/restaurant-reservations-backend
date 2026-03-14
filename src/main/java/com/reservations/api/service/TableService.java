package com.reservations.api.service;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.TableRequest;
import com.reservations.api.dto.TableResponse;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.exception.ConflictException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.ReservationStatus;
import com.reservations.api.model.Restaurant;
import com.reservations.api.model.RestaurantTable;
import com.reservations.api.model.Section;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TableService {

    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantService restaurantService;
    private final SectionService sectionService;

    public PagedResponse<TableResponse> listTables(Long restaurantId, int page, int size) {
        Page<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId, PageRequest.of(page, size));
        return PagedResponse.<TableResponse>builder()
                .content(tables.getContent().stream().map(this::toResponse).toList())
                .currentPage(tables.getNumber())
                .totalPages(tables.getTotalPages())
                .totalElements(tables.getTotalElements())
                .build();
    }

    public TableResponse createTable(Long restaurantId, TableRequest request) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        Section section = sectionService.findById(request.getSectionId());

        if (!section.getRestaurant().getId().equals(restaurantId)) {
            throw new BadRequestException("Section does not belong to this restaurant");
        }
        if (tableRepository.existsByRestaurantIdAndTableNumber(restaurantId, request.getTableNumber())) {
            throw new ConflictException("Table number already exists in this restaurant");
        }

        RestaurantTable table = RestaurantTable.builder()
                .restaurant(restaurant)
                .section(section)
                .tableNumber(request.getTableNumber())
                .capacity(request.getCapacity())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return toResponse(tableRepository.save(table));
    }

    public TableResponse updateTable(Long id, TableRequest request) {
        RestaurantTable table = findById(id);
        if (request.getSectionId() != null) {
            Section section = sectionService.findById(request.getSectionId());
            if (!section.getRestaurant().getId().equals(table.getRestaurant().getId())) {
                throw new BadRequestException("Section does not belong to this restaurant");
            }
            table.setSection(section);
        }
        if (request.getTableNumber() != null) {
            if (!request.getTableNumber().equals(table.getTableNumber()) &&
                tableRepository.existsByRestaurantIdAndTableNumber(table.getRestaurant().getId(), request.getTableNumber())) {
                throw new ConflictException("Table number already exists in this restaurant");
            }
            table.setTableNumber(request.getTableNumber());
        }
        if (request.getCapacity() != null) table.setCapacity(request.getCapacity());
        if (request.getIsActive() != null) table.setIsActive(request.getIsActive());
        return toResponse(tableRepository.save(table));
    }

    public void deleteTable(Long id) {
        RestaurantTable table = findById(id);
        List<ReservationStatus> activeStatuses = List.of(
                ReservationStatus.PENDING, ReservationStatus.CONFIRMED, ReservationStatus.SEATED);
        if (reservationRepository.existsByTableIdAndReservationDateGreaterThanEqualAndStatusIn(
                id, LocalDate.now(), activeStatuses)) {
            throw new ConflictException("Cannot delete table with future active reservations");
        }
        tableRepository.delete(table);
    }

    public RestaurantTable findById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private TableResponse toResponse(RestaurantTable t) {
        return TableResponse.builder()
                .id(t.getId())
                .restaurantId(t.getRestaurant().getId())
                .sectionId(t.getSection().getId())
                .sectionName(t.getSection().getName())
                .tableNumber(t.getTableNumber())
                .capacity(t.getCapacity())
                .isActive(t.getIsActive())
                .build();
    }
}
