package com.dearlavion.storeengine.masterdata;

import com.dearlavion.storeengine.masterdata.activity.model.Activity;
import com.dearlavion.storeengine.masterdata.destination.model.Destination;
import com.dearlavion.storeengine.masterdata.duration.model.Duration;
import com.dearlavion.storeengine.masterdata.gender.model.Gender;
import com.dearlavion.storeengine.masterdata.kitcategory.model.KitCategory;
import com.dearlavion.storeengine.masterdata.party.model.Party;
import com.dearlavion.storeengine.masterdata.productcategory.model.ProductCategory;
import com.dearlavion.storeengine.masterdata.season.model.Season;
import com.dearlavion.storeengine.masterdata.transportation.model.TransportationMode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Makes sure each reference list has its unique index on {@code value}, which is what turns a
 * duplicate add into a 409 instead of a second row.
 *
 * <p>The store engine runs with {@code auto-index-creation: false} (its older collections already
 * carry indexes under other names), so the {@code @Indexed} on ReferenceItem is not acted on here.
 * This does it for the reference lists only. Creating an index that already exists is a no-op; one
 * with the same keys under a different name is reported, not fatal.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class MasterDataIndexes implements ApplicationRunner {

    private static final List<Class<?>> LISTS = List.of(
            Destination.class, Season.class, Party.class, TransportationMode.class, Activity.class,
            KitCategory.class, ProductCategory.class, Duration.class, Gender.class);

    private final MongoTemplate mongoTemplate;

    @Override
    public void run(ApplicationArguments args) {
        for (Class<?> list : LISTS) {
            try {
                mongoTemplate.indexOps(list).ensureIndex(new Index().on("value", Sort.Direction.ASC).unique());
            } catch (RuntimeException e) {
                log.warn("Could not ensure the unique index on {}: {}", list.getSimpleName(), e.getMessage());
            }
        }
    }
}
