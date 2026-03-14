package com.reservations.api.controller;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.TableRequest;
import com.reservations.api.dto.TableResponse;
import com.reservations.api.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class StaffTableController {

    private final TableService tableService;

    @GetMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<PagedResponse<TableResponse>> listTables(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(tableService.listTables(restaurantId, page, size));
    }

    @PostMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long restaurantId, @Valid @RequestBody TableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tableService.createTable(restaurantId, request));
    }

    @PutMapping("/tables/{id}")
    public ResponseEntity<TableResponse> updateTable(
            @PathVariable Long id, @Valid @RequestBody TableRequest request) {
        return ResponseEntity.ok(tableService.updateTable(id, request));
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }
}
