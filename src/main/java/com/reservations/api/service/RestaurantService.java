package com.reservations.api.service;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.RestaurantRequest;
import com.reservations.api.dto.RestaurantResponse;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.Restaurant;
import com.reservations.api.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public PagedResponse<RestaurantResponse> listRestaurants(int page, int size) {
        Page<Restaurant> restaurants = restaurantRepository.findAll(PageRequest.of(page, size));
        return PagedResponse.<RestaurantResponse>builder()
                .content(restaurants.getContent().stream().map(this::toResponse).toList())
                .currentPage(restaurants.getNumber())
                .totalPages(restaurants.getTotalPages())
                .totalElements(restaurants.getTotalElements())
                .build();
    }

    public RestaurantResponse getRestaurant(Long id) {
        return toResponse(findById(id));
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .timezone(request.getTimezone())
                .openingTime(request.getOpeningTime())
                .closingTime(request.getClosingTime())
                .defaultReservationDuration(request.getDefaultReservationDuration())
                .build();
        return toResponse(restaurantRepository.save(restaurant));
    }

    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request) {
        Restaurant restaurant = findById(id);
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setTimezone(request.getTimezone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        restaurant.setDefaultReservationDuration(request.getDefaultReservationDuration());
        return toResponse(restaurantRepository.save(restaurant));
    }

    public Restaurant findById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private RestaurantResponse toResponse(Restaurant r) {
        return RestaurantResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .address(r.getAddress())
                .phone(r.getPhone())
                .email(r.getEmail())
                .timezone(r.getTimezone())
                .openingTime(r.getOpeningTime())
                .closingTime(r.getClosingTime())
                .defaultReservationDuration(r.getDefaultReservationDuration())
                .build();
    }
}
