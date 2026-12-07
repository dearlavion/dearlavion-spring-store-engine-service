package com.dearlavion.storeengine.survey.model;

/**
 * One line of "why this product was picked": a plain-language text and the points it added. A pick's
 * reasons sum to its score, so the explanation can never disagree with the ranking.
 */
public record Reason(String text, double points) {
}
