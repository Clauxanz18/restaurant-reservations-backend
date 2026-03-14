package com.reservations.api.controller;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.SectionRequest;
import com.reservations.api.dto.SectionResponse;
import com.reservations.api.service.SectionService;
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
public class StaffSectionController {

    private final SectionService sectionService;

    @GetMapping("/restaurants/{restaurantId}/sections")
    public ResponseEntity<PagedResponse<SectionResponse>> listSections(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(sectionService.listSections(restaurantId, page, size));
    }

    @PostMapping("/restaurants/{restaurantId}/sections")
    public ResponseEntity<SectionResponse> createSection(
            @PathVariable Long restaurantId, @Valid @RequestBody SectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sectionService.createSection(restaurantId, request));
    }

    @PutMapping("/sections/{id}")
    public ResponseEntity<SectionResponse> updateSection(
            @PathVariable Long id, @Valid @RequestBody SectionRequest request) {
        return ResponseEntity.ok(sectionService.updateSection(id, request));
    }

    @DeleteMapping("/sections/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return ResponseEntity.noContent().build();
    }
}
