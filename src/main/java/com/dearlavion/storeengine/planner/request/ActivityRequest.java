package com.dearlavion.storeengine.planner.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * @param id kept when the client is editing an existing activity, null for a new one — see
 *           TravelPlanService.toActivity, which generates an id only when this is absent so
 *           editing a row doesn't churn its identity.
 */
public record ActivityRequest(
        String id,
        @NotBlank(message = "Activity name is required") String name,
        String description,
        @NotNull(message = "Activity start is required") LocalDateTime startsAt,
        /** Optional — plenty of entries are a moment rather than a span ("book insurance"), and a
         *  half-planned one shouldn't be rejected for not knowing yet when it finishes. */
        LocalDateTime endsAt
) {
}
