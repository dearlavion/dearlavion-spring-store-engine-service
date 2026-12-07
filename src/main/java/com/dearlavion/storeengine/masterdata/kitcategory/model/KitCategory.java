package com.dearlavion.storeengine.masterdata.kitcategory.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the kit product categories (e.g. Essentials/Clothing) — used to group products in a kit. */
@Document(collection = "master_kit_categories")
public class KitCategory extends ReferenceItem {
}
