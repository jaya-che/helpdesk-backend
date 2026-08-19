package com.helpdesk.helpdesk_backend.controller;

import com.helpdesk.helpdesk_backend.entity.Ticket;
import com.helpdesk.helpdesk_backend.entity.User;
import com.helpdesk.helpdesk_backend.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    public Ticket createTicket(
            @Valid @RequestBody Ticket ticket,
            @AuthenticationPrincipal User user
    ) {

        ticket.setUser(user);

        return ticketService.createTicket(ticket);
    }

    @GetMapping
    public Page<Ticket> getTickets(

            @RequestParam(required = false)
            Ticket.Status status,

            @RequestParam(required = false)
            Ticket.Priority priority,

            @RequestParam(required = false)
            Ticket.Category category,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdDate").descending()
        );

        return ticketService.getTickets(
                status,
                priority,
                category,
                pageable
        );
    }

    @GetMapping("/{id}")
    public Ticket getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id);
    }

    @PutMapping("/{id}/status")
    public Ticket updateTicketStatus(
            @PathVariable Long id,
            @RequestBody Ticket.Status status
    ) {
        return ticketService.updateTicketStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public void deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
    }
}