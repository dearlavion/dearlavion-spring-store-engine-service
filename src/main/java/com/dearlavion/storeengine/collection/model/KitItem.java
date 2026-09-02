package com.dearlavion.storeengine.collection.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * One line of a kit: a heading the user types, holding the products chosen under it.
 *
 * <p>Before this, an item <em>was</em> a product — {@code label} plus a single {@code productId}.
 * Documents in that shape are still in Mongo and are read here unchanged; CollectionService
 * normalises them into a one-product {@code products} list on the way out, so callers only ever see
 * one shape and no stored data had to be rewritten. Those documents take the new shape the next time
 * their kit is saved, and {@link #productId} can be deleted once none are left.
 */
@Getter
@Setter
public class KitItem {

    private String label;

    /** Products under this heading. May be empty — a heading can exist before anything is picked. */
    private List<KitProduct> products = new ArrayList<>();

    /** @deprecated legacy single-product shape; read only, see the class comment. */
    @Deprecated
    private String productId;
}
