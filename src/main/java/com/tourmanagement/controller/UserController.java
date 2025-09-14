package com.tourmanagement.controller;

import com.tourmanagement.model.Booking;
import com.tourmanagement.model.Review;
import com.tourmanagement.model.TourPackage;
import com.tourmanagement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@PreAuthorize("hasRole('END_USER')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/tours")
    public ResponseEntity<List<TourPackage>> getTours(@RequestParam(required = false) String search,
                                                      @RequestParam(required = false) String location,
                                                      @RequestParam(required = false) Double priceMax,
                                                      @RequestParam(required = false) Integer durationMin,
                                                      @RequestParam(required = false) String dateFrom,
                                                      @RequestParam(required = false) String dateTo,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.getTours(search, location, priceMax, durationMin, dateFrom, dateTo, page, size));
    }

    @GetMapping("/tours/{id}")
    public ResponseEntity<TourPackage> getTourDetails(@PathVariable int id) {
        return ResponseEntity.ok(userService.getTourDetails(id));
    }

    @PostMapping("/bookings")
    public ResponseEntity<Map<String, Object>> bookTour(@RequestBody Map<String, Integer> request) {
        int userId = request.get("userId");
        int tourId = request.get("tourId");
        Booking booking = userService.bookTour(userId, tourId);
        Map<String, Object> response = Map.of(
                "booking", booking,
                "bankDetails", Map.of(
                        "bank", "ABC Bank",
                        "account", "123456789",
                        "branch", "Main",
                        "swift", "ABCDEF"
                ),
                "paymentRequestId", booking.getPaymentRequestId(),
                "message", "Please transfer payment with reference " + booking.getPaymentRequestId() + " and upload the slip URL."
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bookings/{id}/slip")
    public ResponseEntity<Void> uploadPaymentSlip(@PathVariable int id, @RequestBody String slipUrl) {
        userService.uploadPaymentSlip(id, slipUrl);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reviews/{bookingId}")
    public ResponseEntity<Void> createReview(@PathVariable int bookingId, @RequestBody Review review) {
        review.setBookingId(bookingId);
        userService.createReview(review);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/reviews/{id}")
    public ResponseEntity<Void> updateReview(@PathVariable int id, @RequestBody Review review) {
        userService.updateReview(id, review);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getBookings(@RequestParam int userId) {
        // Placeholder: Fetch bookings for user
        return ResponseEntity.ok(Collections.emptyList());
    }
}