package com.dearlavion.storeengine.planner;

import com.dearlavion.storeengine.planner.model.TravelPlan;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TravelPlanRepository extends MongoRepository<TravelPlan, String> {

    List<TravelPlan> findByUserIdOrderByCreatedAtDesc(String userId);

    /** Every read and write goes through this, so one user can never touch another's plan. */
    Optional<TravelPlan> findByIdAndUserId(String id, String userId);

    long deleteByIdAndUserId(String id, String userId);

    /** Case-insensitive so "Thailand 2026" and "thailand 2026" collide, as a user would expect. */
    boolean existsByUserIdAndNameIgnoreCase(String userId, String name);

    /** The same check when renaming, ignoring the plan being renamed. */
    boolean existsByUserIdAndNameIgnoreCaseAndIdNot(String userId, String name, String id);
}
