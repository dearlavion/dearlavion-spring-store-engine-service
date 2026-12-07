package com.dearlavion.storeengine.masterdata.season.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the trip seasons (e.g. Summer/Winter/Rainy) — powers the Travel Besty /travel survey and product tagging. */
@Document(collection = "master_seasons")
public class Season extends ReferenceItem {
}
