package com.dearlavion.storeengine.survey.response;

import com.dearlavion.storeengine.survey.KitEngine;
import com.dearlavion.storeengine.survey.request.SurveyAnswersRequest;

import java.time.Instant;

/**
 * What an admin sees when trying a trip: the answers, the catalog the engine used (and how old it
 * is, since a stale cache is the first thing to rule out), and the kit with every other product
 * accounted for.
 */
public record ExplainResponse(SurveyAnswersRequest answers, Instant catalogBuiltAt, int catalogProducts,
                              KitEngine.Explanation explanation) {
}
