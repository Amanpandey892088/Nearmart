package com.nearmart.nearmart.service;

import com.nearmart.nearmart.dto.ListingRequestDto;
import com.nearmart.nearmart.dto.ListingResponseDto;
import com.nearmart.nearmart.exception.ForbiddenException;
import com.nearmart.nearmart.exception.ResourceNotFoundException;
import com.nearmart.nearmart.model.Category;
import com.nearmart.nearmart.model.Listing;
import com.nearmart.nearmart.model.User;
import com.nearmart.nearmart.repository.CategoryRepository;
import com.nearmart.nearmart.repository.ListingRepository;
import com.nearmart.nearmart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import com.nearmart.nearmart.dto.NearbyListingResponseDto;
import com.nearmart.nearmart.util.GeoUtils;
import org.springframework.transaction.annotation.Transactional;
import com.nearmart.nearmart.exception.ForbiddenException;
@Service
@RequiredArgsConstructor
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public List<ListingResponseDto> getAllActiveListings() {
        return listingRepository.findByActiveTrue()
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public ListingResponseDto getListingById(Long id) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));
        return toResponseDto(listing);
    }

    public List<ListingResponseDto> getListingsBySeller(Long sellerId) {
        return listingRepository.findBySellerId(sellerId)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<ListingResponseDto> getListingsByCategory(Long categoryId) {
        return listingRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

  @Transactional
public ListingResponseDto createListing(Long sellerId, ListingRequestDto dto) {
    User seller = userRepository.findById(sellerId)
            .orElseThrow(() -> new ResourceNotFoundException("Seller not found with id: " + sellerId));

    Category category = categoryRepository.findById(dto.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + dto.getCategoryId()));

    Listing listing = new Listing();
    listing.setTitle(dto.getTitle());
    listing.setDescription(dto.getDescription());
    listing.setPrice(dto.getPrice());
    listing.setQuantity(dto.getQuantity());
    listing.setImageUrl(dto.getImageUrl());
    listing.setLatitude(dto.getLatitude());
    listing.setLongitude(dto.getLongitude());
    listing.setActive(true);
    listing.setSeller(seller);
    listing.setCategory(category);

    return toResponseDto(listingRepository.save(listing));
}

@Transactional
public ListingResponseDto updateListing(Long id, Long userId, ListingRequestDto dto) {
    Listing listing = listingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));

    if (!listing.getSeller().getId().equals(userId)) {
        throw new ForbiddenException("You can only modify your own listings");
    }

    Category category = categoryRepository.findById(dto.getCategoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + dto.getCategoryId()));

    listing.setTitle(dto.getTitle());
    listing.setDescription(dto.getDescription());
    listing.setPrice(dto.getPrice());
    listing.setQuantity(dto.getQuantity());
    listing.setImageUrl(dto.getImageUrl());
    listing.setLatitude(dto.getLatitude());
    listing.setLongitude(dto.getLongitude());
    listing.setCategory(category);

    return toResponseDto(listingRepository.save(listing));
}

@Transactional
public void deleteListing(Long id, Long userId) {
    Listing listing = listingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));

    if (!listing.getSeller().getId().equals(userId)) {
        throw new ForbiddenException("You can only delete your own listings");
    }

    listing.setActive(false); // soft delete
}
@Transactional(readOnly = true)
public List<NearbyListingResponseDto> getNearbyListings(double lat, double lng, double radiusKm) {
    return listingRepository.findNearby(lat, lng, radiusKm)
            .stream()
            .map(listing -> {
                double distance = GeoUtils.distanceKm(lat, lng, listing.getLatitude(), listing.getLongitude());
                double rounded = Math.round(distance * 100.0) / 100.0;
                return new NearbyListingResponseDto(toResponseDto(listing), rounded);
            })
            .collect(Collectors.toList());
}
    private ListingResponseDto toResponseDto(Listing listing) {
        return new ListingResponseDto(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getPrice(),
                listing.getQuantity(),
                listing.getImageUrl(),
                listing.getLatitude(),
                listing.getLongitude(),
                listing.getActive(),
                listing.getSeller().getId(),
                listing.getSeller().getName(),
                listing.getCategory().getId(),
                listing.getCategory().getName()
        );
    }
}