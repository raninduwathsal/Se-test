package com.tourmanagement.service;

import com.tourmanagement.model.SupportTicket;
import com.tourmanagement.model.TicketMessage;
import com.tourmanagement.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupportService {
    private static final Logger logger = LoggerFactory.getLogger(SupportService.class);
    private final JdbcTemplate jdbcTemplate;

    public SupportService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createTicket(SupportTicket ticket) {
        logger.info("Creating ticket for user: {}", ticket.getUserId());
        String sql = "INSERT INTO SupportTickets (UserID, Title, Status, IsCustomRequest) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, ticket.getUserId(), ticket.getTitle(), ticket.getStatus(), ticket.isCustomRequest());
    }

    public List<SupportTicket> getTickets(String search, String status, int page, int size) {
        logger.info("Fetching tickets with search: {}, status: {}", search, status);
        String sql = "SELECT * FROM SupportTickets WHERE (Title LIKE ? OR UserID IN (SELECT UserID FROM Users WHERE Username LIKE ?))" +
                (status != null ? " AND Status = ?" : "") +
                " ORDER BY TicketID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String searchPattern = "%" + (search != null ? search : "") + "%";
        Object[] params = status != null ?
                new Object[]{searchPattern, searchPattern, status, (page - 1) * size, size} :
                new Object[]{searchPattern, searchPattern, (page - 1) * size, size};
        return jdbcTemplate.query(sql, params, (rs, rowNum) -> {
            SupportTicket ticket = new SupportTicket();
            ticket.setTicketId(rs.getInt("TicketID"));
            ticket.setUserId(rs.getInt("UserID"));
            ticket.setAgentId(rs.getInt("AgentID"));
            ticket.setTitle(rs.getString("Title"));
            ticket.setStatus(rs.getString("Status"));
            ticket.setCustomRequest(rs.getBoolean("IsCustomRequest"));
            ticket.setCreatedAt(rs.getString("CreatedAt"));
            return ticket;
        });
    }

    public void addMessage(int ticketId, TicketMessage message) {
        logger.info("Adding message to ticket: {}", ticketId);
        String sql = "INSERT INTO TicketMessages (TicketID, SenderID, Message) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, ticketId, message.getSenderId(), message.getMessage());
    }

    public void updateTicketStatus(int ticketId, String status) {
        logger.info("Updating ticket {} status to: {}", ticketId, status);
        String sql = "UPDATE SupportTickets SET Status = ?, AgentID = ? WHERE TicketID = ?";
        int rows = jdbcTemplate.update(sql, status, status.equals("IN_PROGRESS") || status.equals("CLOSED") ? 1 : null, ticketId);
        if (rows == 0) throw new ResourceNotFoundException("Ticket not found: " + ticketId);
    }
}