package com.tourmanagement.controller;

import com.tourmanagement.model.SupportTicket;
import com.tourmanagement.model.TicketMessage;
import com.tourmanagement.service.SupportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/tickets")
    @PreAuthorize("hasRole('END_USER')")
    public ResponseEntity<Void> createTicket(@RequestBody SupportTicket ticket) {
        supportService.createTicket(ticket);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tickets")
    @PreAuthorize("hasAnyRole('SUPPORT', 'END_USER')")
    public ResponseEntity<List<SupportTicket>> getTickets(@RequestParam(required = false) String search,
                                                          @RequestParam(required = false) String status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(supportService.getTickets(search, status, page, size));
    }

    @PostMapping("/tickets/{id}/messages")
    @PreAuthorize("hasAnyRole('SUPPORT', 'END_USER')")
    public ResponseEntity<Void> addMessage(@PathVariable int id, @RequestBody TicketMessage message) {
        message.setTicketId(id);
        supportService.addMessage(id, message);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/tickets/{id}/status")
    @PreAuthorize("hasRole('SUPPORT')")
    public ResponseEntity<Void> updateTicketStatus(@PathVariable int id, @RequestBody String status) {
        supportService.updateTicketStatus(id, status);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/custom-request")
    @PreAuthorize("hasRole('END_USER')")
    public ResponseEntity<Void> createCustomRequest(@RequestBody SupportTicket ticket) {
        ticket.setCustomRequest(true);
        supportService.createTicket(ticket);
        return ResponseEntity.ok().build();
    }
}