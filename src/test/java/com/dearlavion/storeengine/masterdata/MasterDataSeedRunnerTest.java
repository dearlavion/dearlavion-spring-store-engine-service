package com.dearlavion.storeengine.masterdata;

import com.dearlavion.storeengine.masterdata.activity.ActivityService;
import com.dearlavion.storeengine.masterdata.destination.DestinationService;
import com.dearlavion.storeengine.masterdata.duration.DurationService;
import com.dearlavion.storeengine.masterdata.gender.GenderService;
import com.dearlavion.storeengine.masterdata.kitcategory.KitCategoryService;
import com.dearlavion.storeengine.masterdata.party.PartyService;
import com.dearlavion.storeengine.masterdata.productcategory.ProductCategoryService;
import com.dearlavion.storeengine.masterdata.season.SeasonService;
import com.dearlavion.storeengine.masterdata.seed.MasterDataSeedRunner;
import com.dearlavion.storeengine.masterdata.transportation.TransportationModeService;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Mocks only: the seeder is checked without any database. */
class MasterDataSeedRunnerTest {

    private final DestinationService destinations = mock(DestinationService.class);
    private final SeasonService seasons = mock(SeasonService.class);
    private final PartyService parties = mock(PartyService.class);
    private final TransportationModeService transportation = mock(TransportationModeService.class);
    private final ActivityService activities = mock(ActivityService.class);
    private final KitCategoryService kitCategories = mock(KitCategoryService.class);
    private final ProductCategoryService productCategories = mock(ProductCategoryService.class);
    private final DurationService durations = mock(DurationService.class);
    private final GenderService genders = mock(GenderService.class);

    private MasterDataSeedRunner runner() {
        return new MasterDataSeedRunner(destinations, seasons, parties, transportation, activities,
                kitCategories, productCategories, durations, genders);
    }

    @Test
    void emptyListsAreSeeded() {
        when(destinations.isEmpty()).thenReturn(true);
        when(durations.isEmpty()).thenReturn(true);

        runner().run(null);

        verify(destinations).upsert(eq("Beach"), anyInt(), any(), any());
        verify(durations).upsertWithCode(anyString(), anyInt(), any(), eq("day"));
    }

    @Test
    void aListThatAlreadyHasValuesIsNeverTouched() {
        when(destinations.isEmpty()).thenReturn(false);
        when(seasons.isEmpty()).thenReturn(true);
        when(durations.isEmpty()).thenReturn(false);

        runner().run(null);

        verify(destinations, never()).upsert(anyString(), any(), any(), any());
        verify(durations, never()).upsertWithCode(anyString(), anyInt(), any(), anyString());
        verify(seasons).upsert(eq("Summer"), anyInt(), any(), any());
    }
}
