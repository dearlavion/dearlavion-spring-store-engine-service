package com.dearlavion.storeengine.planner.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * One thing the traveller plans to do — "Explore city, Sept 9, 1–5 PM".
 *
 * <p>A date-<em>time</em> range, unlike its parent destination's plain dates: an activity is an
 * appointment measured in hours, a destination is a stay measured in days.
 *
 * <p>Times are local wall-clock, not instants. "1 PM" means 1 PM where the destination is, and
 * displays identically to everyone regardless of where they open the app — the alternative shows a
 * Bangkok lunch at 2 PM to a Manila user.
 */
@Getter
@Setter
public class PlannedActivity {

    /** Generated server-side so the UI can address this row to edit or delete it. */
    private String id;

    /** Unique within its destination — see TravelPlanService.assertActivityNamesUnique. */
    private String name;

    private String description;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
}
