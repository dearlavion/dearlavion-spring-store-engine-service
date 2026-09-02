package com.dearlavion.storeengine.collection.request;

import jakarta.validation.constraints.NotBlank;

/** @param productItemId the exact SKU, when one has been chosen. */
public record KitProductRequest(@NotBlank String productId, String productItemId) {
}
