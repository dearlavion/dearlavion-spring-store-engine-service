package com.dearlavion.storeengine.masterdata.gender.model;

import com.dearlavion.storeengine.masterdata.common.ReferenceItem;
import org.springframework.data.mongodb.core.mapping.Document;

/** One of the traveler gender options — used to tailor kit recommendations. */
@Document(collection = "master_genders")
public class Gender extends ReferenceItem {
}
