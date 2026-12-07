package com.dearlavion.storeengine.survey.model;

import java.util.List;

/** A product the engine chose, with its score and the {@link Reason}s that add up to it. */
public record KitPick(String label, String productId, String category, double score, List<Reason> reasons) {
}
