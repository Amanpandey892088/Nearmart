package com.nearmart.nearmart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NearbyListingResponseDto {
    private ListingResponseDto listing;
    private Double distanceKm;
}