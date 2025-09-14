package com.tourmanagement.service;

import com.tourmanagement.model.Booking;
import com.tourmanagement.model.Review;
import com.tourmanagement.model.TourPackage;
import com.tourmanagement.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final JdbcTemplate jdbcTemplate;

    public UserService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<TourPackage> getTours(String search, String location, Double priceMax, Integer durationMin, String dateFrom, String dateTo, int page, int size) {
        logger.info("Fetching tours with search: {}, location: {}, priceMax: {}", search, location, priceMax);
        StringBuilder sql = new StringBuilder("SELECT * FROM TourPackages WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (search != null) {
            sql.append(" AND (Name LIKE ? OR Location LIKE ?)");
            String searchPattern = "%" + search + "%";
            params.add(searchPattern);
            params.add(searchPattern);
        }
        if (location != null) {
            sql.append(" AND Location = ?");
            params.add(location);
        }
        if (priceMax != null) {
            sql.append(" AND Price <= ?");
            params.add(priceMax);
        }
        if (durationMin != null) {
            sql.append(" AND Duration >= ?");
            params.add(durationMin);
        }
        if (dateFrom != null) {
            sql.append(" AND (StartDate IS NULL OR StartDate <= ?)");
            params.add(dateFrom);
        }
        if (dateTo != null) {
            sql.append(" AND (EndDate IS NULL OR EndDate >= ?)");
            params.add(dateTo);
        }
        sql.append(" ORDER BY TourID OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add((page - 1) * size);
        params.add(size);
        return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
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

    public TourPackage getTourDetails(int tourId) {
        logger.info("Fetching tour details: {}", tourId);
        String sql = "UPDATE TourPackages SET ViewCount = ViewCount + 1 WHERE TourID = ?; " +
                "SELECT * FROM TourPackages WHERE TourID = ?";
        return jdbcTemplate.query(sql, new Object[]{tourId, tourId}, rs -> {
            if (rs.next()) {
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
            }
            throw new ResourceNotFoundException("Tour not found: " + tourId);
        });
    }

    public Booking bookTour(int userId, int tourId) {
        logger.info("Booking tour {} for user {}", tourId, userId);
        String paymentRequestId = UUID.randomUUID().toString();
        String sql = "INSERT INTO Bookings (UserID, TourID, Status, PaymentRequestID) VALUES (?, ?, 'PENDING', ?)";
        jdbcTemplate.update(sql, userId, tourId, paymentRequestId);
        String bookingSql = "SELECT * FROM Bookings WHERE PaymentRequestID = ?";
        Booking booking = jdbcTemplate.queryForObject(bookingSql, new Object[]{paymentRequestId}, (rs, rowNum) -> {
            Booking b = new Booking();
            b.setBookingId(rs.getInt("BookingID"));
            b.setUserId(rs.getInt("UserID"));
            b.setTourId(rs.getInt("TourID"));
            b.setStatus(rs.getString("Status"));
            b.setPaymentRequestId(rs.getString("PaymentRequestID"));
            b.setCreatedAt(rs.getString("CreatedAt"));
            return b;
        });
        jdbcTemplate.update("INSERT INTO Payments (BookingID, Status) VALUES (?, 'PENDING')", booking.getBookingId());
        return booking;
    }

    public void uploadPaymentSlip(int bookingId, String slipUrl) {
        logger.info("Uploading payment slip for booking: {}", bookingId);
        String sql = "UPDATE Bookings SET PaymentSlipUrl = ? WHERE BookingID = ?";
        int rows = jdbcTemplate.update(sql, slipUrl, bookingId);
        if (rows == 0) throw new ResourceNotFoundException("Booking not found: " + bookingId);
    }

    public void createReview(Review review) {
        logger.info("Creating review for booking: {}", review.getBookingId());
        String sql = "SELECT Status FROM Bookings WHERE BookingID = ?";
        String status = jdbcTemplate.queryForObject(sql, new Object[]{review.getBookingId()}, String.class);
        if (!"APPROVED".equals(status)) throw new IllegalStateException("Cannot review unapproved booking");
        sql = "INSERT INTO Reviews (BookingID, Rating, Comment) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, review.getBookingId(), review.getRating(), review.getComment());
    }

    public void updateReview(int reviewId, Review review) {
        logger.info("Updating review: {}", reviewId);
        String sql = "UPDATE Reviews SET Rating = ?, Comment = ?, IsEdited = 1, UpdatedAt = GETDATE() WHERE ReviewID = ?";
        int rows = jdbcTemplate.update(sql, review.getRating(), review.getComment(), reviewId);
        if (rows == 0) throw new ResourceNotFoundException("Review not found: " + reviewId);
    }
}