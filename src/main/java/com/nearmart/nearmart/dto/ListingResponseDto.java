package com.nearmart.nearmart.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ListingResponseDto {

    private Long id;
    private String title;
    private String description;
    private Double price;
    private Integer quantity;
    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private Boolean active;

    // Flattened seller info — not the full User object
    private Long sellerId;
    private String sellerName;

    // Flattened category info
    private Long categoryId;
    private String categoryName;
}