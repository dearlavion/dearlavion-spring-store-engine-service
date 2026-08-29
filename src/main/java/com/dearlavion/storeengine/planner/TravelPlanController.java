package com.dearlavion.storeengine.planner;

import com.dearlavion.storeengine.planner.model.TravelPlan;
import com.dearlavion.storeengine.planner.request.SaveTravelPlanRequest;
import com.dearlavion.storeengine.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Travel plans for the logged-in user. No SecurityConfig entry needed — its chain ends with
 * {@code .anyRequest().authenticated()}, so this is login-protected by default; adding it to the
 * permitAll list would be the bug.
 */
@RestController
@RequestMapping("/travel-plans")
@RequiredArgsConstructor
public class TravelPlanController {

    private final TravelPlanService service;

    @GetMapping
    public List<TravelPlan> list(@AuthenticationPrincipal AuthenticatedUser user) {
        return service.listForUser(user.userId());
    }

    @GetMapping("/{id}")
    public TravelPlan get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable String id) {
        return service.get(user.userId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TravelPlan create(@AuthenticationPrincipal AuthenticatedUser user,
                             @Valid @RequestBody SaveTravelPlanRequest dto) {
        return service.create(user.userId(), dto);
    }

    /** Replaces the name and the whole destination/activity tree — the UI saves the form as a unit. */
    @PutMapping("/{id}")
    public TravelPlan update(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable String id,
                             @Valid @RequestBody SaveTravelPlanRequest dto) {
        return service.update(user.userId(), id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable String id) {
        service.delete(user.userId(), id);
    }
}
