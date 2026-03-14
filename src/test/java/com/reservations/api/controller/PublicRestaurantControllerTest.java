package com.reservations.api.controller;

import com.reservations.api.config.SecurityConfig;
import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.RestaurantResponse;
import com.reservations.api.security.JwtAuthenticationEntryPoint;
import com.reservations.api.security.JwtAuthenticationFilter;
import com.reservations.api.security.JwtTokenProvider;
import com.reservations.api.security.CustomUserDetailsService;
import com.reservations.api.service.AvailabilityService;
import com.reservations.api.service.ReservationService;
import com.reservations.api.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PublicRestaurantController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class PublicRestaurantControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private RestaurantService restaurantService;
    @MockBean private ReservationService reservationService;
    @MockBean private AvailabilityService availabilityService;
    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private CustomUserDetailsService userDetailsService;
    @MockBean private JwtAuthenticationEntryPoint entryPoint;

    @Test
    void listRestaurants_returnsPagedResponse() throws Exception {
        RestaurantResponse restaurant = RestaurantResponse.builder()
                .id(1L).name("La Cocina").address("123 Main").build();
        PagedResponse<RestaurantResponse> response = PagedResponse.<RestaurantResponse>builder()
                .content(List.of(restaurant)).currentPage(0).totalPages(1).totalElements(1).build();

        when(restaurantService.listRestaurants(0, 20)).thenReturn(response);

        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("La Cocina"));
    }
}
