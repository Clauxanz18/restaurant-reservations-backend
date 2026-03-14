package com.reservations.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservations.api.config.SecurityConfig;
import com.reservations.api.dto.StatusChangeRequest;
import com.reservations.api.dto.ReservationResponse;
import com.reservations.api.security.JwtAuthenticationEntryPoint;
import com.reservations.api.security.JwtAuthenticationFilter;
import com.reservations.api.security.JwtTokenProvider;
import com.reservations.api.security.CustomUserDetailsService;
import com.reservations.api.security.SecurityUtils;
import com.reservations.api.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StaffReservationController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class})
class StaffReservationControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ReservationService reservationService;
    @MockBean private SecurityUtils securityUtils;
    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private CustomUserDetailsService userDetailsService;


    @Test
    void listReservations_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/staff/reservations").param("restaurantId", "1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void changeStatus_returnsUpdatedReservation() throws Exception {
        ReservationResponse response = ReservationResponse.builder()
                .id(1L).status("CONFIRMED").build();
        when(reservationService.changeStatus(eq(1L), any())).thenReturn(response);

        StatusChangeRequest request = new StatusChangeRequest();
        request.setStatus("CONFIRMED");

        mockMvc.perform(patch("/api/staff/reservations/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
