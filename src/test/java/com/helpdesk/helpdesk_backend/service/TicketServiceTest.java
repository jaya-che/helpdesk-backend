package com.helpdesk.helpdesk_backend.service;

import com.helpdesk.helpdesk_backend.entity.Ticket;
import com.helpdesk.helpdesk_backend.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    private Ticket sampleTicket;

    @BeforeEach
    void setUp() {
        sampleTicket = new Ticket();
        sampleTicket.setId(1L);
        sampleTicket.setTitle("Printer not working");
        sampleTicket.setDescription("Office printer on 3rd floor won't turn on");
        sampleTicket.setStatus(Ticket.Status.OPEN);
    }

    @Test
    void createTicket_savesAndReturnsTicket() {
        when(ticketRepository.save(any(Ticket.class))).thenReturn(sampleTicket);

        Ticket result = ticketService.createTicket(sampleTicket);

        assertThat(result.getTitle()).isEqualTo("Printer not working");
        verify(ticketRepository, times(1)).save(sampleTicket);
    }

    @Test
    void getAllTickets_returnsListFromRepository() {
        when(ticketRepository.findAll()).thenReturn(List.of(sampleTicket));

        List<Ticket> result = ticketService.getAllTickets();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Printer not working");
    }

    @Test
    void getTicketById_whenFound_returnsTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(sampleTicket));

        Ticket result = ticketService.getTicketById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getTicketById_whenNotFound_throwsException() {
        when(ticketRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ticketService.getTicketById(99L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void updateTicketStatus_updatesAndSavesTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(sampleTicket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(sampleTicket);

        Ticket result = ticketService.updateTicketStatus(1L, Ticket.Status.RESOLVED);

        assertThat(result.getStatus()).isEqualTo(Ticket.Status.RESOLVED);
        verify(ticketRepository, times(1)).save(sampleTicket);
    }

    @Test
    void deleteTicket_callsRepositoryDeleteById() {
        ticketService.deleteTicket(1L);

        verify(ticketRepository, times(1)).deleteById(1L);
    }
}