package com.tourmanagement.controller;

import com.tourmanagement.model.Payment;
import com.tourmanagement.service.FinanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@PreAuthorize("hasRole('FINANCE')")
public class FinanceController {

    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @GetMapping("/payments/pending")
    public ResponseEntity<List<Payment>> getPendingPayments(@RequestParam(required = false) String search,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(financeService.getPendingPayments(search, page, size));
    }

    @PutMapping("/payments/{id}/verify")
    public ResponseEntity<Void> verifyPayment(@PathVariable int id, @RequestBody String status,
                                              @RequestParam int verifiedBy) throws Exception {
        financeService.verifyPayment(id, status, verifiedBy);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/payments/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable int id) {
        financeService.deletePayment(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/reports")
    public ResponseEntity<List<Map<String, Object>>> getReports(@RequestParam(required = false) String filter,
                                                                @RequestParam(required = false) String dateFrom,
                                                                @RequestParam(required = false) String dateTo) {
        // Placeholder: Implement report generation (e.g., aggregate bookings/payments)
        return ResponseEntity.ok(Collections.emptyList());
    }
}