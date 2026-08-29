package com.dearlavion.storeengine.planner.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

/** Plain dates, not date-times — a stay is measured in days; its activities carry the clock. */
public record DestinationRequest(
        String id,
        @NotBlank(message = "Destination name is required") String name,
        @NotNull(message = "Destination start date is required") LocalDate startsOn,
        /** Optional — a single-day stop has no meaningful end, and a trip still being planned may
         *  not know it yet. Start stays required: an entry with no date can't be placed. */
        LocalDate endsOn,
        @Valid List<ActivityRequest> activities
) {
}
