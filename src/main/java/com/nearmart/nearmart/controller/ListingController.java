package com.nearmart.nearmart.controller;

import com.nearmart.nearmart.dto.ListingRequestDto;
import com.nearmart.nearmart.dto.ListingResponseDto;
import com.nearmart.nearmart.dto.NearbyListingResponseDto;
import com.nearmart.nearmart.service.ListingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.nearmart.nearmart.dto.NearbyListingResponseDto;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    @GetMapping
    public ResponseEntity<List<ListingResponseDto>> getAllListings() {
        return ResponseEntity.ok(listingService.getAllActiveListings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListingResponseDto> getListingById(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.getListingById(id));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ListingResponseDto>> getBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(listingService.getListingsBySeller(sellerId));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ListingResponseDto>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(listingService.getListingsByCategory(categoryId));
    }

   @PostMapping
public ResponseEntity<ListingResponseDto> createListing(@AuthenticationPrincipal Long userId,
                                                        @Valid @RequestBody ListingRequestDto dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(listingService.createListing(userId, dto));
}

@PutMapping("/{id}")
public ResponseEntity<ListingResponseDto> updateListing(@PathVariable Long id,
                                                        @AuthenticationPrincipal Long userId,
                                                        @Valid @RequestBody ListingRequestDto dto) {
    return ResponseEntity.ok(listingService.updateListing(id, userId, dto));
}

@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteListing(@PathVariable Long id, @AuthenticationPrincipal Long userId) {
    listingService.deleteListing(id, userId);
    return ResponseEntity.noContent().build();
}
    @GetMapping("/nearby")
public ResponseEntity<List<NearbyListingResponseDto>> getNearby(
        @RequestParam double lat,
        @RequestParam double lng,
        @RequestParam(defaultValue = "5") double radiusKm) {
    return ResponseEntity.ok(listingService.getNearbyListings(lat, lng, radiusKm));
}
}