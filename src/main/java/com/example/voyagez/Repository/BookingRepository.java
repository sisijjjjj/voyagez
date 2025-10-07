package com.example.voyagez.Repository;

import com.example.voyagez.Entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Existing methods...
    List<Booking> findByUserId(Long userId);
    List<Booking> findByCustomerEmail(String email);
    List<Booking> findByStatus(String status);
    Long countByUserId(Long userId);
    List<Booking> findByStartDateAfter(LocalDate date);
    List<Booking> findByEndDateBefore(LocalDate date);
    List<Booking> findByStartDateBeforeAndEndDateAfter(LocalDate start, LocalDate end);
    boolean existsByUserIdAndDestinationId(Long userId, Long destinationId);

    // New methods for admin functionality
    Long countByStatus(String status);

    @Query("SELECT SUM(b.totalPrice) FROM Booking b WHERE b.status = 'COMPLETED'")
    Double getTotalRevenue();

    List<Booking> findByStartDate(LocalDate date);
    List<Booking> findByStartDateBetween(LocalDate start, LocalDate end);
    List<Booking> findByBookingDateBetween(LocalDate start, LocalDate end);

    // Pagination methods
    Page<Booking> findByStatus(String status, Pageable pageable);
    Page<Booking> findByCustomerEmailContainingIgnoreCase(String email, Pageable pageable);
    Page<Booking> findByCustomerNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Booking> findByDestinationTitleContainingIgnoreCase(String destination, Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE " +
            "LOWER(b.customerName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(b.customerEmail) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(b.destinationTitle) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Booking> searchBookings(String search, Pageable pageable);

    Page<Booking> findByStartDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);
}