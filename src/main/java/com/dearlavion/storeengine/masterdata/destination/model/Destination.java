package com.dearlavion.storeengine.masterdata.destination.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the trip destinations (e.g. Beach/Mountain/City) — powers the Travel Besty /travel survey and product tagging. */
@Document(collection = "master_destinations")
public class Destination extends ReferenceItem {
}
