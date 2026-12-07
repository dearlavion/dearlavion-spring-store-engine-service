package com.dearlavion.storeengine.survey.model;

import java.util.List;

/** One packing-list line. {@code score} and {@code reasons} explain why it was recommended. */
public record KitChecklistItem(String label, String productId, String productItemId, String sizeLabel,
                               double score, List<Reason> reasons) {
}
