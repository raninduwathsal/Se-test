package com.tourmanagement.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.tourmanagement.model.Payment;
import com.tourmanagement.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.UUID;

@Service
public class FinanceService {
    private static final Logger logger = LoggerFactory.getLogger(FinanceService.class);
    private final JdbcTemplate jdbcTemplate;

    public FinanceService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Payment> getPendingPayments(String search, int page, int size) {
        logger.info("Fetching pending payments with search: {}", search);
        String sql = "SELECT p.* FROM Payments p JOIN Bookings b ON p.BookingID = b.BookingID " +
                "JOIN Users u ON b.UserID = u.UserID WHERE p.Status = 'PENDING' AND (u.Username LIKE ? OR b.PaymentRequestID LIKE ?)" +
                " ORDER BY p.PaymentID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String searchPattern = "%" + (search != null ? search : "") + "%";
        return jdbcTemplate.query(sql, new Object[]{searchPattern, searchPattern, (page - 1) * size, size}, (rs, rowNum) -> {
            Payment payment = new Payment();
            payment.setPaymentId(rs.getInt("PaymentID"));
            payment.setBookingId(rs.getInt("BookingID"));
            payment.setStatus(rs.getString("Status"));
            payment.setReceiptUrl(rs.getString("ReceiptUrl"));
            payment.setVerifiedBy(rs.getInt("VerifiedBy"));
            payment.setVerifiedAt(rs.getString("VerifiedAt"));
            return payment;
        });
    }

    public void verifyPayment(int paymentId, String status, int verifiedBy) throws Exception {
        logger.info("Verifying payment {} with status: {}", paymentId, status);
        String receiptUrl = status.equals("APPROVED") ? generateReceipt(paymentId) : null;
        String sql = "UPDATE Payments SET Status = ?, ReceiptUrl = ?, VerifiedBy = ?, VerifiedAt = GETDATE() WHERE PaymentID = ?";
        int rows = jdbcTemplate.update(sql, status, receiptUrl, verifiedBy, paymentId);
        if (rows == 0) throw new ResourceNotFoundException("Payment not found: " + paymentId);
        if (status.equals("APPROVED") || status.equals("REJECTED")) {
            jdbcTemplate.update("UPDATE Bookings SET Status = ? WHERE BookingID = (SELECT BookingID FROM Payments WHERE PaymentID = ?)",
                    status, paymentId);
        }
    }

    private String generateReceipt(int paymentId) throws Exception {
        String filePath = "receipts/receipt_" + paymentId + "_" + System.currentTimeMillis() + ".pdf";
        File file = new File(filePath);
        file.getParentFile().mkdirs();
        PdfWriter writer = new PdfWriter(file);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        document.add(new Paragraph("Receipt for Payment ID: " + paymentId));
        document.add(new Paragraph("Status: APPROVED"));
        document.add(new Paragraph("Date: " + new java.util.Date()));
        document.close();
        return filePath;
    }

    public void deletePayment(int paymentId) {
        logger.info("Deleting payment: {}", paymentId);
        String sql = "DELETE FROM Payments WHERE PaymentID = ?";
        int rows = jdbcTemplate.update(sql, paymentId);
        if (rows == 0) throw new ResourceNotFoundException("Payment not found: " + paymentId);
    }
}