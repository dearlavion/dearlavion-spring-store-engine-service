package com.dearlavion.storeengine.planner;

import com.dearlavion.storeengine.common.exception.NotFoundException;
import com.dearlavion.storeengine.planner.model.PlannedActivity;
import com.dearlavion.storeengine.planner.model.PlannedDestination;
import com.dearlavion.storeengine.planner.model.TravelPlan;
import com.dearlavion.storeengine.planner.request.ActivityRequest;
import com.dearlavion.storeengine.planner.request.DestinationRequest;
import com.dearlavion.storeengine.planner.request.SaveTravelPlanRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Travel plans, scoped to their owner.
 *
 * <p>Every method takes {@code userId} first and every lookup goes through
 * {@code findByIdAndUserId} — same discipline as {@code CollectionService}, so a caller who guesses
 * another user's plan id gets a 404 rather than their data.
 */
@Service
@RequiredArgsConstructor
public class TravelPlanService {

    private final TravelPlanRepository repository;

    public List<TravelPlan> listForUser(String userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public TravelPlan get(String userId, String id) {
        return repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Travel plan not found"));
    }

    public TravelPlan create(String userId, SaveTravelPlanRequest dto) {
        String name = dto.name().trim();
        if (repository.existsByUserIdAndNameIgnoreCase(userId, name)) {
            throw new IllegalArgumentException("You already have a trip named '" + name + "'");
        }

        TravelPlan plan = new TravelPlan();
        plan.setUserId(userId);
        plan.setName(name);
        plan.setDestinations(toDestinations(dto.destinations()));
        plan.setCreatedAt(Instant.now());
        plan.setUpdatedAt(plan.getCreatedAt());
        return repository.save(plan);
    }

    /** Replaces the name and the whole destination/activity tree in one write. */
    public TravelPlan update(String userId, String id, SaveTravelPlanRequest dto) {
        TravelPlan plan = get(userId, id);
        String name = dto.name().trim();
        if (repository.existsByUserIdAndNameIgnoreCaseAndIdNot(userId, name, id)) {
            throw new IllegalArgumentException("You already have a trip named '" + name + "'");
        }

        plan.setName(name);
        plan.setDestinations(toDestinations(dto.destinations()));
        plan.setUpdatedAt(Instant.now());
        return repository.save(plan);
    }

    public void delete(String userId, String id) {
        if (repository.deleteByIdAndUserId(id, userId) == 0) {
            throw new NotFoundException("Travel plan not found");
        }
    }

    // ── Mapping and rules ─────────────────────────────────────────────────────────────────────────

    private List<PlannedDestination> toDestinations(List<DestinationRequest> requests) {
        List<PlannedDestination> destinations = new ArrayList<>();
        if (requests == null) return destinations;

        for (DestinationRequest dto : requests) {
            // Only meaningful when an end was given — an open-ended stay is legitimate.
            if (dto.endsOn() != null && dto.endsOn().isBefore(dto.startsOn())) {
                throw new IllegalArgumentException(
                        "'" + dto.name().trim() + "' ends before it starts");
            }
            PlannedDestination destination = new PlannedDestination();
            // Reuse the client's id when editing an existing row, so identity survives a save.
            destination.setId(hasText(dto.id()) ? dto.id() : UUID.randomUUID().toString());
            destination.setName(dto.name().trim());
            destination.setStartsOn(dto.startsOn());
            destination.setEndsOn(dto.endsOn());
            destination.setActivities(toActivities(dto));
            destinations.add(destination);
        }
        return destinations;
    }

    private List<PlannedActivity> toActivities(DestinationRequest parent) {
        List<PlannedActivity> activities = new ArrayList<>();
        if (parent.activities() == null) return activities;

        // Unique per destination, not per plan: a trip that returns to Bangkok twice should be able
        // to have "Shopping" under both stays.
        Set<String> seen = new HashSet<>();

        for (ActivityRequest dto : parent.activities()) {
            String name = dto.name().trim();
            if (!seen.add(name.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "'" + parent.name().trim() + "' has two activities named '" + name + "'");
            }
            if (dto.endsAt() != null && dto.endsAt().isBefore(dto.startsAt())) {
                throw new IllegalArgumentException("'" + name + "' ends before it starts");
            }
            PlannedActivity activity = new PlannedActivity();
            activity.setId(hasText(dto.id()) ? dto.id() : UUID.randomUUID().toString());
            activity.setName(name);
            activity.setDescription(dto.description());
            activity.setStartsAt(dto.startsAt());
            activity.setEndsAt(dto.endsAt());
            activities.add(activity);
        }
        return activities;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
