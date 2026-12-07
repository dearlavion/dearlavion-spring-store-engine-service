package com.dearlavion.storeengine.masterdata.transportation.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the transportation modes (e.g. Flight/Car/Train/Cruise) — powers the Travel Besty /travel survey and product tagging. */
@Document(collection = "master_transportation_modes")
public class TransportationMode extends ReferenceItem {
}
