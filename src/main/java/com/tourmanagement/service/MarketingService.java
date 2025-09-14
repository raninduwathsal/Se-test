package com.tourmanagement.service;

import com.tourmanagement.model.Discount;
import com.tourmanagement.model.TourPackage;
import com.tourmanagement.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MarketingService {
    private static final Logger logger = LoggerFactory.getLogger(MarketingService.class);
    private final JdbcTemplate jdbcTemplate;

    public MarketingService(JdbcTemplate jdbcTemplate) {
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

    public void createDiscount(Discount discount) {
        logger.info("Creating discount for tour: {}", discount.getTourId());
        String sql = "INSERT INTO Discounts (TourID, Percentage, StartDate, EndDate, CreatedBy) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, discount.getTourId(), discount.getPercentage(), discount.getStartDate(), discount.getEndDate(), discount.getCreatedBy());
        updateTourPrice(discount.getTourId());
    }

    public void updateDiscount(int discountId, Discount discount) {
        logger.info("Updating discount: {}", discountId);
        String sql = "UPDATE Discounts SET Percentage = ?, StartDate = ?, EndDate = ? WHERE DiscountID = ?";
        int rows = jdbcTemplate.update(sql, discount.getPercentage(), discount.getStartDate(), discount.getEndDate(), discountId);
        if (rows == 0) throw new ResourceNotFoundException("Discount not found: " + discountId);
        updateTourPrice(discount.getTourId());
    }

    private void updateTourPrice(int tourId) {
        String sql = "SELECT TOP 1 Percentage FROM Discounts WHERE TourID = ? AND StartDate <= GETDATE() AND EndDate >= GETDATE() ORDER BY DiscountID DESC";
        Double percentage = jdbcTemplate.queryForObject(sql, new Object[]{tourId}, Double.class);
        if (percentage != null) {
            sql = "UPDATE TourPackages SET Price = Price * (1 - ? / 100) WHERE TourID = ?";
            jdbcTemplate.update(sql, percentage, tourId);
        }
    }

    public void deleteDiscount(int discountId) {
        logger.info("Deleting discount: {}", discountId);
        String sql = "SELECT TourID FROM Discounts WHERE DiscountID = ?";
        Integer tourId = jdbcTemplate.queryForObject(sql, new Object[]{discountId}, Integer.class);
        sql = "DELETE FROM Discounts WHERE DiscountID = ?";
        int rows = jdbcTemplate.update(sql, discountId);
        if (rows == 0) throw new ResourceNotFoundException("Discount not found: " + discountId);
        if (tourId != null) updateTourPrice(tourId); // Reset price if needed
    }

    public Map<String, Object> getStats(int tourId, String period) {
        logger.info("Fetching stats for tour: {}, period: {}", tourId, period);
        String dateFilter = period.equals("month") ? " AND CreatedAt >= DATEADD(MONTH, -1, GETDATE())" : "";
        String viewSql = "SELECT ViewCount FROM TourPackages WHERE TourID = ?";
        String bookingSql = "SELECT COUNT(*) FROM Bookings WHERE TourID = ?" + dateFilter;
        Map<String, Object> stats = new HashMap<>();
        stats.put("viewCount", jdbcTemplate.queryForObject(viewSql, new Object[]{tourId}, Integer.class));
        stats.put("bookingCount", jdbcTemplate.queryForObject(bookingSql, new Object[]{tourId}, Integer.class));
        return stats;
    }

    public void updateTourImages(int tourId, String thumbnailUrl, String coverUrl, String carouselUrls) {
        logger.info("Updating images for tour: {}", tourId);
        String sql = "UPDATE TourPackages SET ThumbnailUrl = ?, CoverUrl = ?, CarouselUrls = ? WHERE TourID = ?";
        int rows = jdbcTemplate.update(sql, thumbnailUrl, coverUrl, carouselUrls, tourId);
        if (rows == 0) throw new ResourceNotFoundException("Tour not found: " + tourId);
    }
}