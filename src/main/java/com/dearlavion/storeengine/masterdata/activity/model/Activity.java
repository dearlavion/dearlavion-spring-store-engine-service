package com.dearlavion.storeengine.masterdata.activity.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the trip activities (e.g. Hiking/Swimming) — powers the Travel Besty /travel survey and product tagging. */
@Document(collection = "master_activities")
public class Activity extends ReferenceItem {
}
