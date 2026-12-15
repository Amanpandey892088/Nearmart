package com.nearmart.nearmart.repository;

import com.nearmart.nearmart.model.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    List<Listing> findBySellerId(Long sellerId);
    List<Listing> findByCategoryId(Long categoryId);
    List<Listing> findByActiveTrue();
    boolean existsByCategoryId(Long categoryId);
boolean existsBySellerId(Long sellerId);

    @Query(value = """
            SELECT * FROM listings
            WHERE active = true
              AND (6371 * acos(LEAST(1.0,
                    cos(radians(:lat)) * cos(radians(latitude))
                    * cos(radians(longitude) - radians(:lng))
                    + sin(radians(:lat)) * sin(radians(latitude))
              ))) <= :radiusKm
            ORDER BY (6371 * acos(LEAST(1.0,
                    cos(radians(:lat)) * cos(radians(latitude))
                    * cos(radians(longitude) - radians(:lng))
                    + sin(radians(:lat)) * sin(radians(latitude))
              ))) ASC
            """, nativeQuery = true)
    List<Listing> findNearby(@Param("lat") double lat,
                             @Param("lng") double lng,
                             @Param("radiusKm") double radiusKm);
}