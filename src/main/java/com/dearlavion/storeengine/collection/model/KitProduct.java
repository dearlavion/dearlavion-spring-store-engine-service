package com.dearlavion.storeengine.collection.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * One product chosen under a {@link KitItem}.
 *
 * <p>{@code productItemId} names the exact SKU — "50ml", "Small" — rather than the generic product,
 * which is what lets a saved kit say what to actually buy. It's optional: a kit can reference a
 * product before anyone has decided which variant, and the survey's own checklist resolves the SKU
 * per trip rather than storing one.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KitProduct {

    private String productId;
    private String productItemId;

    public KitProduct(String productId) {
        this(productId, null);
    }
}
