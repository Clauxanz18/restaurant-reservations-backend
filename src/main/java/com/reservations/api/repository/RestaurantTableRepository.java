package com.reservations.api.repository;
import com.reservations.api.model.RestaurantTable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    Page<RestaurantTable> findByRestaurantId(Long restaurantId, Pageable pageable);
    List<RestaurantTable> findByRestaurantIdAndIsActiveTrue(Long restaurantId);
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
    boolean existsBySectionId(Long sectionId);
}
