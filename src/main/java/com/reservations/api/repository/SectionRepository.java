package com.reservations.api.repository;
import com.reservations.api.model.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SectionRepository extends JpaRepository<Section, Long> {
    Page<Section> findByRestaurantId(Long restaurantId, Pageable pageable);
}
