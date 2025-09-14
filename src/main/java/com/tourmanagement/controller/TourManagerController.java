package com.tourmanagement.controller;

import com.tourmanagement.model.TourPackage;
import com.tourmanagement.service.TourManagerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tour-manager")
@PreAuthorize("hasRole('TOUR_MANAGER')")
public class TourManagerController {

    private final TourManagerService tourManagerService;

    public TourManagerController(TourManagerService tourManagerService) {
        this.tourManagerService = tourManagerService;
    }

    @GetMapping("/tours")
    public ResponseEntity<List<TourPackage>> getTours(@RequestParam(required = false) String search,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(tourManagerService.getTours(search, page, size));
    }

    @PostMapping("/tours")
    public ResponseEntity<Void> createTour(@RequestBody TourPackage tour) {
        tourManagerService.createTour(tour);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/tours/{id}")
    public ResponseEntity<Void> updateTour(@PathVariable int id, @RequestBody TourPackage tour) {
        tourManagerService.updateTour(id, tour);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tours/{id}")
    public ResponseEntity<Void> deleteTour(@PathVariable int id) {
        tourManagerService.deleteTour(id);
        return ResponseEntity.ok().build();
    }
}