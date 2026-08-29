package com.dearlavion.storeengine.planner.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Somewhere the traveller stays — "Bangkok – Din Daeng, Sept 9 – Sept 10".
 *
 * <p>Plain {@link LocalDate}s, deliberately. Storing a stay as a date-time would stamp a meaningless
 * "12:00 AM" on every row, since a stay is not an appointment. Activities inside it carry the times.
 *
 * <p>Names are <strong>not</strong> unique within a plan: a real itinerary returns to the same place
 * ("Bangkok – Din Daeng" for Sept 9–10 and again for Sept 15–17), and those are two separate stays.
 */
@Getter
@Setter
public class PlannedDestination {

    /** Generated server-side so the UI can address this row to edit or delete it. */
    private String id;

    private String name;

    private LocalDate startsOn;
    private LocalDate endsOn;

    private List<PlannedActivity> activities = new ArrayList<>();
}
