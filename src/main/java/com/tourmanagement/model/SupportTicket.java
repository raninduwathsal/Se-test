package com.tourmanagement.model;

public class SupportTicket {
    private int ticketId;
    private int userId;
    private int agentId;
    private String title;
    private String status;
    private boolean isCustomRequest;
    private String createdAt;

    // Getters and Setters
    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getAgentId() { return agentId; }
    public void setAgentId(int agentId) { this.agentId = agentId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isCustomRequest() { return isCustomRequest; }
    public void setCustomRequest(boolean isCustomRequest) { this.isCustomRequest = isCustomRequest; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}