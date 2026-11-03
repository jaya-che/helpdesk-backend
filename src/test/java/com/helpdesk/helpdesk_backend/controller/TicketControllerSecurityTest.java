package com.helpdesk.helpdesk_backend.controller;

import com.helpdesk.helpdesk_backend.entity.Ticket;
import com.helpdesk.helpdesk_backend.repository.UserRepository;
import com.helpdesk.helpdesk_backend.security.JwtAuthFilter;
import com.helpdesk.helpdesk_backend.security.JwtUtil;
import com.helpdesk.helpdesk_backend.security.SecurityConfig;
import com.helpdesk.helpdesk_backend.service.TicketService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketController.class)
@Import({
        SecurityConfig.class,
        JwtAuthFilter.class
})
class TicketControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService ticketService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserRepository userRepository;


    // CUSTOMER must NOT be allowed to update ticket status
    @Test
    @WithMockUser(
            username = "customer@example.com",
            roles = "CUSTOMER"
    )
    void customerCannotUpdateTicketStatus() throws Exception {

        mockMvc.perform(
                        put("/api/tickets/1/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("\"IN_PROGRESS\"")
                )
                .andExpect(status().isForbidden());

        verify(
                ticketService,
                never()
        ).updateTicketStatus(
                anyLong(),
                any(Ticket.Status.class)
        );
    }


    // SUPPORT_AGENT CAN update ticket status
    @Test
    @WithMockUser(
            username = "agent@example.com",
            roles = "SUPPORT_AGENT"
    )
    void supportAgentCanUpdateTicketStatus() throws Exception {

        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.IN_PROGRESS);

        when(
                ticketService.updateTicketStatus(
                        1L,
                        Ticket.Status.IN_PROGRESS
                )
        ).thenReturn(ticket);

        mockMvc.perform(
                        put("/api/tickets/1/status")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("\"IN_PROGRESS\"")
                )
                .andExpect(status().isOk());

        verify(ticketService).updateTicketStatus(
                1L,
                Ticket.Status.IN_PROGRESS
        );
    }


    // SUPPORT_AGENT must NOT be allowed to delete tickets
    @Test
    @WithMockUser(
            username = "agent@example.com",
            roles = "SUPPORT_AGENT"
    )
    void supportAgentCannotDeleteTicket() throws Exception {

        mockMvc.perform(
                        delete("/api/tickets/1")
                )
                .andExpect(status().isForbidden());

        verify(
                ticketService,
                never()
        ).deleteTicket(anyLong());
    }


    // ADMIN CAN delete tickets
    @Test
    @WithMockUser(
            username = "admin@example.com",
            roles = "ADMIN"
    )
    void adminCanDeleteTicket() throws Exception {

        doNothing()
                .when(ticketService)
                .deleteTicket(1L);

        mockMvc.perform(
                        delete("/api/tickets/1")
                )
                .andExpect(status().isOk());

        verify(ticketService).deleteTicket(1L);
    }
}