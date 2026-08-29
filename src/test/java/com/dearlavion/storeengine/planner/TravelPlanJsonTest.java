package com.dearlavion.storeengine.planner;

import com.dearlavion.storeengine.planner.model.PlannedActivity;
import com.dearlavion.storeengine.planner.model.PlannedDestination;
import com.dearlavion.storeengine.planner.request.SaveTravelPlanRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The wire format between the browser and these DTOs.
 *
 * <p>The whole date design rests on the claim that {@code <input type="date">} and
 * {@code <input type="datetime-local">} emit exactly what LocalDate and LocalDateTime parse, with no
 * conversion layer anywhere. That is worth proving rather than assuming — it is the difference
 * between "1 PM in Bangkok" staying 1 PM and silently shifting by the reader's offset.
 */
class TravelPlanJsonTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void parsesExactlyWhatTheBrowsersDateInputsEmit() throws Exception {
        // Verbatim shapes: "2026-09-09" from type=date, "2026-09-09T13:00" from type=datetime-local.
        String json = """
                {
                  "name": "Thailand 2026",
                  "destinations": [{
                    "name": "Bangkok – Din Daeng",
                    "startsOn": "2026-09-09",
                    "endsOn": "2026-09-10",
                    "activities": [{
                      "name": "Explore city",
                      "description": "Old city and night market",
                      "startsAt": "2026-09-09T13:00",
                      "endsAt": "2026-09-09T17:00"
                    }]
                  }]
                }
                """;

        SaveTravelPlanRequest parsed = mapper.readValue(json, SaveTravelPlanRequest.class);

        assertThat(parsed.name()).isEqualTo("Thailand 2026");
        assertThat(parsed.destinations().get(0).startsOn()).isEqualTo(LocalDate.of(2026, 9, 9));
        assertThat(parsed.destinations().get(0).endsOn()).isEqualTo(LocalDate.of(2026, 9, 10));

        var activity = parsed.destinations().get(0).activities().get(0);
        // 13:00 in, 13:00 out — no offset applied, which is the entire point.
        assertThat(activity.startsAt()).isEqualTo(LocalDateTime.of(2026, 9, 9, 13, 0));
        assertThat(activity.endsAt()).isEqualTo(LocalDateTime.of(2026, 9, 9, 17, 0));
    }

    @Test
    void alsoAcceptsSecondsSinceSomeBrowsersIncludeThem() throws Exception {
        String json = """
                {"name":"T","destinations":[{"name":"D","startsOn":"2026-09-09","endsOn":"2026-09-10",
                 "activities":[{"name":"A","startsAt":"2026-09-09T13:00:00","endsAt":"2026-09-09T17:00:00"}]}]}
                """;

        var parsed = mapper.readValue(json, SaveTravelPlanRequest.class);

        assertThat(parsed.destinations().get(0).activities().get(0).startsAt())
                .isEqualTo(LocalDateTime.of(2026, 9, 9, 13, 0));
    }

    @Test
    void serialisesBackInTheSameShapeTheInputsExpect() throws Exception {
        PlannedActivity activity = new PlannedActivity();
        activity.setId("a1");
        activity.setName("Explore city");
        activity.setStartsAt(LocalDateTime.of(2026, 9, 9, 13, 0));
        activity.setEndsAt(LocalDateTime.of(2026, 9, 9, 17, 0));

        PlannedDestination destination = new PlannedDestination();
        destination.setId("d1");
        destination.setName("Bangkok – Din Daeng");
        destination.setStartsOn(LocalDate.of(2026, 9, 9));
        destination.setEndsOn(LocalDate.of(2026, 9, 10));
        destination.setActivities(java.util.List.of(activity));

        String json = mapper.writeValueAsString(destination);

        // Must round-trip straight back into the form controls without reformatting.
        assertThat(json).contains("\"startsOn\":\"2026-09-09\"");
        assertThat(json).contains("\"startsAt\":\"2026-09-09T13:00:00\"");
        assertThat(json).doesNotContain("Z");        // not an instant
        assertThat(json).doesNotContain("+00:00");   // no offset
    }
}
