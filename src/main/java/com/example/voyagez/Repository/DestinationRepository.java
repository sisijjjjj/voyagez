package com.example.voyagez.Repository;

import com.example.voyagez.Entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByAvailableTrue();
    List<Destination> findByRegion(String region);
    List<Destination> findByBudget(String budget);
    List<Destination> findByRatingGreaterThanEqual(Double minRating);
    List<Destination> findByRegionAndBudget(String region, String budget);
    List<Destination> findByRatingGreaterThanEqualAndAvailableTrue(Double minRating);

    @Query("SELECT d FROM Destination d WHERE " +
            "(:region IS NULL OR d.region = :region) AND " +
            "(:budget IS NULL OR d.budget = :budget) AND " +
            "(:minRating IS NULL OR d.rating >= :minRating) AND " +
            "(:available IS NULL OR d.available = :available)")
    List<Destination> findByFilters(@Param("region") String region,
                                    @Param("budget") String budget,
                                    @Param("minRating") Double minRating,
                                    @Param("available") Boolean available);

    @Query("SELECT d FROM Destination d WHERE " +
            "LOWER(d.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.location) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(d.region) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Destination> search(@Param("searchTerm") String searchTerm);
}