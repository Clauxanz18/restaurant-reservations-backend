package com.reservations.api.service;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.SectionRequest;
import com.reservations.api.dto.SectionResponse;
import com.reservations.api.exception.ConflictException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.Restaurant;
import com.reservations.api.model.Section;
import com.reservations.api.repository.RestaurantTableRepository;
import com.reservations.api.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SectionService {

    private final SectionRepository sectionRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    public PagedResponse<SectionResponse> listSections(Long restaurantId, int page, int size) {
        Page<Section> sections = sectionRepository.findByRestaurantId(restaurantId, PageRequest.of(page, size));
        return PagedResponse.<SectionResponse>builder()
                .content(sections.getContent().stream().map(this::toResponse).toList())
                .currentPage(sections.getNumber())
                .totalPages(sections.getTotalPages())
                .totalElements(sections.getTotalElements())
                .build();
    }

    public SectionResponse createSection(Long restaurantId, SectionRequest request) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        Section section = Section.builder()
                .restaurant(restaurant)
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toResponse(sectionRepository.save(section));
    }

    public SectionResponse updateSection(Long id, SectionRequest request) {
        Section section = findById(id);
        section.setName(request.getName());
        section.setDescription(request.getDescription());
        return toResponse(sectionRepository.save(section));
    }

    public void deleteSection(Long id) {
        Section section = findById(id);
        if (tableRepository.existsBySectionId(id)) {
            throw new ConflictException("Cannot delete section with existing tables");
        }
        sectionRepository.delete(section);
    }

    public Section findById(Long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + id));
    }

    private SectionResponse toResponse(Section s) {
        return SectionResponse.builder()
                .id(s.getId())
                .restaurantId(s.getRestaurant().getId())
                .name(s.getName())
                .description(s.getDescription())
                .build();
    }
}
