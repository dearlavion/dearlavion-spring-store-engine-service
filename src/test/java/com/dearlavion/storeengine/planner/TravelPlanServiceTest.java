package com.dearlavion.storeengine.planner;

import com.dearlavion.storeengine.common.exception.NotFoundException;
import com.dearlavion.storeengine.planner.model.TravelPlan;
import com.dearlavion.storeengine.planner.request.ActivityRequest;
import com.dearlavion.storeengine.planner.request.DestinationRequest;
import com.dearlavion.storeengine.planner.request.SaveTravelPlanRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** No Spring context and no database, so this runs on every build — unlike the Testcontainers
 *  integration tests, which need Docker. */
class TravelPlanServiceTest {

    private static final String OWNER = "user-1";
    private static final String INTRUDER = "user-2";

    private TravelPlanRepository repository;
    private TravelPlanService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TravelPlanRepository.class);
        Mockito.when(repository.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));
        service = new TravelPlanService(repository);
    }

    private static ActivityRequest activity(String name, int startHour, int endHour) {
        return new ActivityRequest(null, name, "desc",
                LocalDateTime.of(2026, 9, 9, startHour, 0), LocalDateTime.of(2026, 9, 9, endHour, 0));
    }

    private static DestinationRequest bangkok(ActivityRequest... activities) {
        return new DestinationRequest(null, "Bangkok – Din Daeng",
                LocalDate.of(2026, 9, 9), LocalDate.of(2026, 9, 10), List.of(activities));
    }

    private static SaveTravelPlanRequest plan(DestinationRequest... destinations) {
        return new SaveTravelPlanRequest("Thailand 2026", List.of(destinations));
    }

    // ── Ownership ─────────────────────────────────────────────────────────────────────────────────

    @Test
    void anotherUsersPlanIsNotFoundRatherThanForbidden() {
        // Scoped at the query, so the intruder can't even learn the plan exists.
        Mockito.when(repository.findByIdAndUserId("plan-1", INTRUDER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(INTRUDER, "plan-1")).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.update(INTRUDER, "plan-1", plan())).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deletingAnotherUsersPlanDoesNothingAndReports404() {
        Mockito.when(repository.deleteByIdAndUserId("plan-1", INTRUDER)).thenReturn(0L);

        assertThatThrownBy(() -> service.delete(INTRUDER, "plan-1")).isInstanceOf(NotFoundException.class);
    }

    // ── Event name uniqueness ─────────────────────────────────────────────────────────────────────

    @Test
    void aDuplicateEventNameIsRejectedCaseInsensitively() {
        Mockito.when(repository.existsByUserIdAndNameIgnoreCase(OWNER, "Thailand 2026")).thenReturn(true);

        assertThatThrownBy(() -> service.create(OWNER, plan()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Thailand 2026");
        Mockito.verify(repository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void renamingIgnoresThePlanBeingRenamed() {
        // Saving a plan without changing its name must not collide with itself.
        TravelPlan existing = new TravelPlan();
        existing.setId("plan-1");
        existing.setUserId(OWNER);
        Mockito.when(repository.findByIdAndUserId("plan-1", OWNER)).thenReturn(Optional.of(existing));
        Mockito.when(repository.existsByUserIdAndNameIgnoreCaseAndIdNot(OWNER, "Thailand 2026", "plan-1"))
                .thenReturn(false);

        assertThat(service.update(OWNER, "plan-1", plan()).getName()).isEqualTo("Thailand 2026");
    }

    // ── Activity name uniqueness ──────────────────────────────────────────────────────────────────

    @Test
    void twoActivitiesInOneDestinationCannotShareAName() {
        SaveTravelPlanRequest dto = plan(bangkok(activity("Shopping", 13, 17), activity("shopping", 18, 20)));

        // Differing only in case still collides; the message quotes the offender as the user typed it.
        assertThatThrownBy(() -> service.create(OWNER, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("shopping")
                .hasMessageContaining("Bangkok – Din Daeng");
    }

    @Test
    void thesameActivityNameIsFineUnderTwoDestinations() {
        // The sample itinerary visits Bangkok twice; "Shopping" belongs under both.
        DestinationRequest second = new DestinationRequest(null, "Bangkok – Din Daeng",
                LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 17), List.of(activity("Shopping", 10, 12)));

        TravelPlan saved = service.create(OWNER, plan(bangkok(activity("Shopping", 13, 17)), second));

        assertThat(saved.getDestinations()).hasSize(2);
        assertThat(saved.getDestinations().get(1).getActivities().get(0).getName()).isEqualTo("Shopping");
    }

    // ── Date ranges ───────────────────────────────────────────────────────────────────────────────

    @Test
    void aDestinationCannotEndBeforeItStarts() {
        DestinationRequest backwards = new DestinationRequest(null, "Pattaya",
                LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 14), List.of());

        assertThatThrownBy(() -> service.create(OWNER, plan(backwards)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Pattaya");
    }

    @Test
    void anActivityCannotEndBeforeItStarts() {
        assertThatThrownBy(() -> service.create(OWNER, plan(bangkok(activity("Explore city", 17, 13)))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Explore city");
    }

    @Test
    void overlappingDestinationsAreAllowed() {
        // A real itinerary overlaps: the overnight train leaves Chiang Mai on the day the stay ends.
        DestinationRequest stay = new DestinationRequest(null, "Chiang Mai",
                LocalDate.of(2026, 9, 11), LocalDate.of(2026, 9, 13), List.of());
        DestinationRequest train = new DestinationRequest(null, "Chiang Mai to BKK Overnight Train",
                LocalDate.of(2026, 9, 13), LocalDate.of(2026, 9, 14), List.of());

        assertThat(service.create(OWNER, plan(stay, train)).getDestinations()).hasSize(2);
    }

    @Test
    void anActivityOutsideItsDestinationsDatesIsAllowed() {
        // An airport transfer can start before you have "arrived"; a half-built plan shouldn't be
        // rejected either.
        ActivityRequest early = new ActivityRequest(null, "Airport transfer", null,
                LocalDateTime.of(2026, 9, 8, 22, 0), LocalDateTime.of(2026, 9, 9, 1, 0));

        assertThat(service.create(OWNER, plan(bangkok(early))).getDestinations().get(0).getActivities())
                .hasSize(1);
    }

    // ── Ids ───────────────────────────────────────────────────────────────────────────────────────

    @Test
    void newRowsGetGeneratedIdsAndEditedRowsKeepTheirs() {
        ActivityRequest existing = new ActivityRequest("activity-abc", "Explore city", null,
                LocalDateTime.of(2026, 9, 9, 13, 0), LocalDateTime.of(2026, 9, 9, 17, 0));
        DestinationRequest destination = new DestinationRequest("dest-xyz", "Bangkok – Din Daeng",
                LocalDate.of(2026, 9, 9), LocalDate.of(2026, 9, 10), List.of(existing, activity("Shopping", 18, 20)));

        TravelPlan saved = service.create(OWNER, plan(destination));

        assertThat(saved.getDestinations().get(0).getId()).isEqualTo("dest-xyz");
        assertThat(saved.getDestinations().get(0).getActivities().get(0).getId()).isEqualTo("activity-abc");
        assertThat(saved.getDestinations().get(0).getActivities().get(1).getId()).isNotBlank();
    }

    @Test
    void namesAreTrimmed() {
        SaveTravelPlanRequest dto = new SaveTravelPlanRequest("  Thailand 2026  ", List.of());

        assertThat(service.create(OWNER, dto).getName()).isEqualTo("Thailand 2026");
    }

    // ── Optional ends ─────────────────────────────────────────────────────────────────────────────

    @Test
    void aDestinationNeedsNoEndDate() {
        // A single-day stop has no meaningful end, and a trip still being planned may not know it.
        DestinationRequest openEnded = new DestinationRequest(null, "MNL- BKK Arrival",
                LocalDate.of(2026, 9, 9), null, List.of());

        TravelPlan saved = service.create(OWNER, plan(openEnded));

        assertThat(saved.getDestinations().get(0).getStartsOn()).isEqualTo(LocalDate.of(2026, 9, 9));
        assertThat(saved.getDestinations().get(0).getEndsOn()).isNull();
    }

    @Test
    void anActivityNeedsNoEndTime() {
        ActivityRequest openEnded = new ActivityRequest(null, "Book insurance", null,
                LocalDateTime.of(2026, 9, 1, 9, 0), null);

        TravelPlan saved = service.create(OWNER, plan(bangkok(openEnded)));

        assertThat(saved.getDestinations().get(0).getActivities().get(0).getEndsAt()).isNull();
    }

    @Test
    void anEndThatIsPresentAndEarlierIsStillRejected() {
        // Optional means "may be absent", not "no longer checked".
        DestinationRequest backwards = new DestinationRequest(null, "Pattaya",
                LocalDate.of(2026, 9, 15), LocalDate.of(2026, 9, 14), List.of());

        assertThatThrownBy(() -> service.create(OWNER, plan(backwards)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Pattaya");
        assertThatThrownBy(() -> service.create(OWNER, plan(bangkok(activity("Explore city", 17, 13)))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Explore city");
    }

    @Test
    void aStartAndEndOnTheSameDayIsFine() {
        // "Sept 9 – Sept 9" is a normal single-day entry, not an error.
        DestinationRequest sameDay = new DestinationRequest(null, "MNL- BKK Arrival",
                LocalDate.of(2026, 9, 9), LocalDate.of(2026, 9, 9), List.of());

        assertThat(service.create(OWNER, plan(sameDay)).getDestinations()).hasSize(1);
    }
}
