package com.dearlavion.storeengine.masterdata.party.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the travel party sizes (e.g. Solo/Group) — powers the Travel Besty /travel survey and product tagging. */
@Document(collection = "master_parties")
public class Party extends ReferenceItem {
}
