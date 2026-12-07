package com.dearlavion.storeengine.masterdata.collections.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * The registry row for one reference-data collection — the single list clients read from
 * {@code GET /collections}, covering the 8 original types and admin-created ones alike.
 *
 * <p>The 8 originals are seeded here on startup (see CollectionBootstrap) rather than hardcoded as
 * a Java constant, so their labels are admin-editable and new collections sit alongside them as
 * peers. What still separates them is {@link #builtIn}: an original's values live in its own Mongo
 * collection behind its own controllers ({@code /destinations}), and the /travel survey and
 * kit-scoring engine reference its key by name — so it can be renamed but not deleted. A custom
 * collection's values all share {@code custom_collection_items}, partitioned by collectionKey.
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "master_collections")
public class CollectionDefinition {

    /** Stable identifier used in URLs and in store-engine's kit_settings, e.g. "destination" or "fabric". Immutable. */
    @Id
    private String key;

    /** Admin-editable display name, e.g. "Destinations". */
    private String label;

    /**
     * Where this collection's values are read from, relative to the service root:
     * {@code destinations} for a built-in, {@code collections/<key>/items} for a custom one. Admin
     * writes are at {@code /admin/<path>} in both cases, so this one field is all a client needs to
     * build every URL.
     */
    private String path;

    /** True for the 8 originals — renameable, never deletable. */
    private boolean builtIn;

    /**
     * The Mongo collection holding this collection's values: {@code master_destinations} for a
     * built-in, and for a custom one {@code master_} plus the snake_cased key ({@code fabricType} ->
     * {@code master_fabric_type}). The prefix keeps master data apart from the shop's collections. Stored
     * rather than derived on the fly so the name is pinned at creation and a later change to the
     * derivation rule can't orphan existing data.
     */
    private String storage;

    public CollectionDefinition(String key, String label, String path, boolean builtIn, String storage) {
        this.key = key;
        this.label = label;
        this.path = path;
        this.builtIn = builtIn;
        this.storage = storage;
    }

    /** Path convention for an admin-created collection, whose values have no dedicated endpoints. */
    public static String customPath(String key) {
        return "collections/" + key + "/items";
    }

    /** camelCase key -> {@code master_} + snake_case Mongo collection, matching the built-ins' naming. */
    public static String storageFor(String key) {
        return "master_" + key.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT);
    }
}
