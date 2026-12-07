package com.dearlavion.storeengine.survey;

import com.dearlavion.storeengine.survey.model.EngineProduct;
import com.dearlavion.storeengine.survey.model.KitAnswers;
import com.dearlavion.storeengine.survey.model.KitPick;
import com.dearlavion.storeengine.survey.model.Reason;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Runs the worked examples in docs/kit-algorithm.md through the real engine. If the engine's rules
 * change, this fails until the page is updated, so the page cannot quietly go out of date.
 */
class KitAlgorithmDocTest {

    private static final EngineProduct RAIN_JACKET = new EngineProduct("rain-jacket", "Rain Jacket", "Clothing",
            List.of("Mountain", "City"), List.of("Rainy"), List.of(), List.of("Hiking", "Sightseeing"),
            List.of(), List.of(), List.of(), List.of("Weather Kit", "Activity Gear Kit"), true, true);

    private static final EngineProduct BEACH_SANDALS = new EngineProduct("beach-sandals", "Beach Sandals", "Footwear",
            List.of(), List.of("Summer"), List.of(), List.of(), List.of(), List.of(), List.of(),
            List.of("Weather Kit"), false, false);

    // The rest of the catalog also has Beach and Summer products. That matters: a product tagged with
    // every destination the catalog uses counts as "All", so without Beach the jacket's two destinations
    // would be neutral (+0.5) instead of a match (+2).
    private static final KitEngine.AxisDomains CATALOG_DOMAINS =
            new KitEngine.AxisDomains(java.util.Set.of("Mountain", "City", "Beach"),
                    java.util.Set.of("Rainy", "Summer"), java.util.Set.of());

    private static final KitAnswers RAINY_MOUNTAIN_TRIP = new KitAnswers(List.of("Mountain"), "Rainy", "Solo", null,
            "day", List.of("Hiking"), null, null, List.of("Weather Kit"));

    @Test
    void workedExample1_theRainJacketScoresAsDocumented() {
        List<EngineProduct> catalog = List.of(RAIN_JACKET, BEACH_SANDALS);

        List<KitPick> kit = KitEngine.buildKit(RAINY_MOUNTAIN_TRIP, catalog, CATALOG_DOMAINS);

        KitPick jacket = kit.stream().filter(p -> p.productId().equals("rain-jacket")).findFirst().orElseThrow();
        assertThat(jacket.score()).isCloseTo(13.8, within(1e-9));
        assertThat(jacket.reasons()).extracting(Reason::text, Reason::points).containsExactly(
                org.assertj.core.groups.Tuple.tuple("Matches your destination", 2.0),
                org.assertj.core.groups.Tuple.tuple("Matches your season", 2.0),
                org.assertj.core.groups.Tuple.tuple("Suits any travel party", 0.5),
                org.assertj.core.groups.Tuple.tuple("Matches 1 of your activities", 3.0),
                org.assertj.core.groups.Tuple.tuple("In a kit you picked", 5.0),
                org.assertj.core.groups.Tuple.tuple("Popular with shoppers", 0.8),
                org.assertj.core.groups.Tuple.tuple("Tested by the team", 0.5));
    }

    @Test
    void workedExample2_theSummerSandalsAreExcludedWithTheDocumentedReason() {
        List<EngineProduct> catalog = List.of(RAIN_JACKET, BEACH_SANDALS);

        KitEngine.Explanation explanation =
                KitEngine.explain(RAINY_MOUNTAIN_TRIP, catalog, CATALOG_DOMAINS);

        assertThat(explanation.kit()).extracting(KitPick::productId).doesNotContain("beach-sandals");
        assertThat(explanation.excluded()).singleElement().satisfies(skipped -> {
            assertThat(skipped.productId()).isEqualTo("beach-sandals");
            assertThat(skipped.reason()).contains("tagged only for season [Summer], the trip is Rainy");
            assertThat(skipped.score()).isNull();
        });
    }

    @Test
    void tripLengthsGiveTheDocumentedItemCounts() {
        // The "How many items" table: one product category per product so the category cap never binds.
        for (var expected : java.util.Map.of("day", 10, "short", 14, "medium", 20, "long", 26).entrySet()) {
            List<EngineProduct> catalog = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                catalog.add(new EngineProduct("p" + i, "p" + i, "cat" + i, List.of(), List.of(), List.of(),
                        List.of(), List.of(), List.of(), List.of(), List.of("Weather Kit"), false, false));
            }
            KitAnswers answers = new KitAnswers(List.of(), "Summer", "Solo", null, expected.getKey(), List.of(), null,
                    null, List.of("Weather Kit"));

            assertThat(KitEngine.explain(answers, catalog, KitEngine.AxisDomains.of(catalog)).targetSize())
                    .as(expected.getKey()).isEqualTo(expected.getValue());
        }
    }
}
