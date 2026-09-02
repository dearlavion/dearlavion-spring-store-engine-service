package com.dearlavion.storeengine.collection.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * @param products  may be empty — an item can be a heading the user has not filled in yet
 * @param productId legacy single-product form, still accepted so an older client keeps working
 */
public record KitItemRequest(
        @NotBlank String label,
        @Valid List<KitProductRequest> products,
        String productId
) {
}
