package com.tourmanagement.service;

import com.tourmanagement.model.TourPackage;
import com.tourmanagement.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TourManagerService {
    private static final Logger logger = LoggerFactory.getLogger(TourManagerService.class);
    private final JdbcTemplate jdbcTemplate;

    public TourManagerService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TourPackage> getTours(String search, int page, int size) {
        logger.info("Fetching tours with search: {}", search);
        String sql = "SELECT * FROM TourPackages WHERE Name LIKE ? OR Location LIKE ? ORDER BY TourID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        String searchPattern = "%" + (search != null ? search : "") + "%";
        return jdbcTemplate.query(sql, new Object[]{searchPattern, searchPattern, (page - 1) * size, size}, (rs, rowNum) -> {
            TourPackage tour = new TourPackage();
            tour.setTourId(rs.getInt("TourID"));
            tour.setName(rs.getString("Name"));
            tour.setDescription(rs.getString("Description"));
            tour.setLocation(rs.getString("Location"));
            tour.setPrice(rs.getDouble("Price"));
            tour.setDuration(rs.getInt("Duration"));
            tour.setThumbnailUrl(rs.getString("ThumbnailUrl"));
            tour.setCoverUrl(rs.getString("CoverUrl"));
            tour.setCarouselUrls(rs.getString("CarouselUrls"));
            tour.setViewCount(rs.getInt("ViewCount"));
            tour.setCreatedBy(rs.getInt("CreatedBy"));
            tour.setCreatedAt(rs.getString("CreatedAt"));
            tour.setStartDate(rs.getString("StartDate"));
            tour.setEndDate(rs.getString("EndDate"));
            return tour;
        });
    }

    public void createTour(TourPackage tour) {
        logger.info("Creating tour: {}", tour.getName());
        String sql = "INSERT INTO TourPackages (Name, Description, Location, Price, Duration, ThumbnailUrl, CoverUrl, CarouselUrls, CreatedBy, StartDate, EndDate) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, tour.getName(), tour.getDescription(), tour.getLocation(), tour.getPrice(), tour.getDuration(),
                tour.getThumbnailUrl(), tour.getCoverUrl(), tour.getCarouselUrls(), tour.getCreatedBy(), tour.getStartDate(), tour.getEndDate());
    }

    public void updateTour(int tourId, TourPackage tour) {
        logger.info("Updating tour: {}", tourId);
        String sql = "UPDATE TourPackages SET Name = ?, Description = ?, Location = ?, Price = ?, Duration = ?, ThumbnailUrl = ?, CoverUrl = ?, CarouselUrls = ?, StartDate = ?, EndDate = ? WHERE TourID = ?";
        int rows = jdbcTemplate.update(sql, tour.getName(), tour.getDescription(), tour.getLocation(), tour.getPrice(), tour.getDuration(),
                tour.getThumbnailUrl(), tour.getCoverUrl(), tour.getCarouselUrls(), tour.getStartDate(), tour.getEndDate(), tourId);
        if (rows == 0) throw new ResourceNotFoundException("Tour not found: " + tourId);
    }

    public void deleteTour(int tourId) {
        logger.info("Deleting tour: {}", tourId);
        String sql = "SELECT COUNT(*) FROM Bookings WHERE TourID = ? AND Status IN ('PENDING', 'APPROVED')";
        int count = jdbcTemplate.queryForObject(sql, new Object[]{tourId}, Integer.class);
        if (count > 0) throw new IllegalStateException("Cannot delete tour with active bookings");
        sql = "DELETE FROM TourPackages WHERE TourID = ?";
        int rows = jdbcTemplate.update(sql, tourId);
        if (rows == 0) throw new ResourceNotFoundException("Tour not found: " + tourId);
    }
}