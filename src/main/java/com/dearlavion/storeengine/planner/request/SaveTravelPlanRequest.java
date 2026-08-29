package com.dearlavion.storeengine.planner.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * The whole plan in one payload, for both create and update. The UI edits a plan as a single form,
 * so one write is atomic and there is no need for a dozen nested endpoints each repeating the same
 * ownership check.
 */
public record SaveTravelPlanRequest(
        @NotBlank(message = "Event name is required") String name,
        @Valid List<DestinationRequest> destinations
) {
}
