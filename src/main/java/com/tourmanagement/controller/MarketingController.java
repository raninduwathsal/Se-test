package com.tourmanagement.controller;

import com.tourmanagement.model.Discount;
import com.tourmanagement.model.TourPackage;
import com.tourmanagement.service.MarketingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/marketing")
@PreAuthorize("hasRole('MARKETING')")
public class MarketingController {

    private final MarketingService marketingService;

    public MarketingController(MarketingService marketingService) {
        this.marketingService = marketingService;
    }

    @GetMapping("/tours")
    public ResponseEntity<List<TourPackage>> getTours(@RequestParam(required = false) String search,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(marketingService.getTours(search, page, size));
    }

    @PostMapping("/discounts")
    public ResponseEntity<Void> createDiscount(@RequestBody Discount discount) {
        marketingService.createDiscount(discount);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/discounts/{id}")
    public ResponseEntity<Void> updateDiscount(@PathVariable int id, @RequestBody Discount discount) {
        marketingService.updateDiscount(id, discount);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/discounts/{id}")
    public ResponseEntity<Void> deleteDiscount(@PathVariable int id) {
        marketingService.deleteDiscount(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats(@RequestParam int tourId,
                                                        @RequestParam(defaultValue = "month") String period) {
        return ResponseEntity.ok(marketingService.getStats(tourId, period));
    }

    @PutMapping("/tours/{id}/images")
    public ResponseEntity<Void> updateTourImages(@PathVariable int id,
                                                 @RequestBody Map<String, String> images) {
        marketingService.updateTourImages(id, images.get("thumbnailUrl"), images.get("coverUrl"), images.get("carouselUrls"));
        return ResponseEntity.ok().build();
    }
}