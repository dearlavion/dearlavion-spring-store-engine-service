package com.dearlavion.storeengine.masterdata.collections;

import com.dearlavion.storeengine.masterdata.collections.model.CollectionDefinition;

import java.util.List;

/**
 * Registry rows for the 8 original types, inserted on first startup by {@link CollectionBootstrap}.
 * Seed data, not a runtime constant: once a row exists the database is the source of truth, so an
 * admin renaming "Parties" to "Who's Going" survives every restart. Keys must match the
 * {@code @RequestMapping} paths on each type's controllers, and the keys this service's
 * kit_settings document orders the survey by.
 */
public final class CollectionRegistrySeed {

    public static final List<CollectionDefinition> BUILT_INS = List.of(
            new CollectionDefinition("destination", "Destinations", "destinations", true, "master_destinations"),
            new CollectionDefinition("season", "Seasons", "seasons", true, "master_seasons"),
            new CollectionDefinition("party", "Parties", "parties", true, "master_parties"),
            new CollectionDefinition("transportation", "Transportation", "transportation-modes", true, "master_transportation_modes"),
            new CollectionDefinition("activity", "Activities", "activities", true, "master_activities"),
            new CollectionDefinition("kitCategory", "Kit Categories", "kit-categories", true, "master_kit_categories"),
            new CollectionDefinition("duration", "Durations", "durations", true, "master_durations"),
            new CollectionDefinition("gender", "Genders", "genders", true, "master_genders"),
            // What a product IS (one per product, drives the shop). KitCategory above is what a
            // product is PACKED IN (several per product, drives the survey) — different axes.
            new CollectionDefinition("productCategory", "Product Categories", "product-categories", true, "master_product_categories")
    );

    private CollectionRegistrySeed() {
    }
}
