package com.dearlavion.storeengine.masterdata.seed;

import com.dearlavion.storeengine.masterdata.activity.ActivityService;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import com.dearlavion.storeengine.masterdata.destination.DestinationService;
import com.dearlavion.storeengine.masterdata.duration.DurationService;
import com.dearlavion.storeengine.masterdata.gender.GenderService;
import com.dearlavion.storeengine.masterdata.kitcategory.KitCategoryService;
import com.dearlavion.storeengine.masterdata.party.PartyService;
import com.dearlavion.storeengine.masterdata.productcategory.ProductCategoryService;
import com.dearlavion.storeengine.masterdata.season.SeasonService;
import com.dearlavion.storeengine.masterdata.transportation.TransportationModeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Fills the reference lists of a brand-new database, and nothing else: a type is seeded only while
 * it has no values at all, so a list an admin has edited (or emptied on purpose and re-filled) is
 * never touched. Off by default — set {@code MASTER_DATA_SEED_WHEN_EMPTY=true} for an environment
 * whose store database has never held these lists, such as the homelab.
 *
 * <p>This replaces the old master-data service's overwrite seeder (profile "seed" plus
 * {@code app.seed-enabled}), which upserted every value and so reverted admin edits.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.master-data.seed-when-empty", havingValue = "true")
@Order(Ordered.HIGHEST_PRECEDENCE + 1) // after the registry bootstrap and the index runner
@RequiredArgsConstructor
public class MasterDataSeedRunner implements ApplicationRunner {

    private final DestinationService destinationService;
    private final SeasonService seasonService;
    private final PartyService partyService;
    private final TransportationModeService transportationModeService;
    private final ActivityService activityService;
    private final KitCategoryService kitCategoryService;
    private final ProductCategoryService productCategoryService;
    private final DurationService durationService;
    private final GenderService genderService;

    @Override
    public void run(ApplicationArguments args) {
        Map<String, AbstractReferenceItemService<?>> byType = Map.of(
                "destination", destinationService,
                "season", seasonService,
                "party", partyService,
                "transportation", transportationModeService,
                "activity", activityService,
                "kitCategory", kitCategoryService,
                "productCategory", productCategoryService,
                "gender", genderService);

        int seeded = 0;
        for (Map.Entry<String, AbstractReferenceItemService<?>> type : byType.entrySet()) {
            AbstractReferenceItemService<?> service = type.getValue();
            if (!service.isEmpty()) {
                continue;
            }
            for (ReferenceDataSeed.Entry entry : ReferenceDataSeed.ENTRIES) {
                if (entry.type().equals(type.getKey())) {
                    service.upsert(entry.value(), entry.order(), entry.emoji(), entry.subtext());
                    seeded++;
                }
            }
        }

        if (durationService.isEmpty()) {
            for (ReferenceDataSeed.DurationEntry entry : ReferenceDataSeed.DURATION_ENTRIES) {
                durationService.upsertWithCode(entry.value(), entry.order(), entry.subtext(), entry.code());
                seeded++;
            }
        }

        log.info("Master data: seeded {} value(s) into lists that were empty.", seeded);
    }
}
