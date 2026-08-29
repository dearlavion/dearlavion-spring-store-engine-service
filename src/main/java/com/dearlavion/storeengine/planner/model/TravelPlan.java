package com.dearlavion.storeengine.planner.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * A named trip — "Thailand 2026" — holding the destinations it visits and what happens at each.
 *
 * <p>Destinations and activities are embedded rather than kept in their own collections: a plan is
 * always read and written whole, nothing queries activities across plans, and the document stays
 * orders of magnitude under Mongo's 16MB limit. Same choice {@code SavedKit} makes with
 * {@code BuiltKit}/{@code KitItem}.
 *
 * <p>{@code name} is unique per user, case-insensitively. That is enforced in
 * {@code TravelPlanService} <em>and</em> by a compound unique index on {@code {userId, name}} — the
 * service check alone races between two concurrent creates. Note {@code auto-index-creation} is
 * false for this service, so that index has to be created by hand in Atlas; {@code @Indexed} will
 * not create it.
 */
@Getter
@Setter
@Document(collection = "travel_plans")
public class TravelPlan {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String name;

    private List<PlannedDestination> destinations = new ArrayList<>();

    private Instant createdAt;
    private Instant updatedAt;
}
