package com.tourmanagement.model;

public class Payment {
    private int paymentId;
    private int bookingId;
    private String status;
    private String receiptUrl;
    private int verifiedBy;
    private String verifiedAt;

    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReceiptUrl() { return receiptUrl; }
    public void setReceiptUrl(String receiptUrl) { this.receiptUrl = receiptUrl; }
    public int getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(int verifiedBy) { this.verifiedBy = verifiedBy; }
    public String getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(String verifiedAt) { this.verifiedAt = verifiedAt; }
}