package com.dearlavion.storeengine.masterdata;

import com.dearlavion.storeengine.masterdata.collections.CollectionRegistrySeed;
import com.dearlavion.storeengine.masterdata.collections.model.CollectionDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.mapping.Document;

import static org.assertj.core.api.Assertions.assertThat;

/** Master data's Mongo collections all carry the {@code master_} prefix, so they cannot be mistaken
 * for, or collide with, the shop's own collections. */
class MasterDataCollectionNamesTest {

    @Test
    void everyBuiltInListIsStoredUnderTheMasterPrefix() {
        assertThat(CollectionRegistrySeed.BUILT_INS).hasSize(9)
                .allSatisfy(c -> assertThat(c.getStorage()).startsWith("master_"));
    }

    @Test
    void theRegistryItselfIsPrefixedToo() {
        assertThat(CollectionDefinition.class.getAnnotation(Document.class).collection())
                .isEqualTo("master_collections");
    }

    @Test
    void anAdminCreatedListGetsTheSamePrefix() {
        assertThat(CollectionDefinition.storageFor("fabricType")).isEqualTo("master_fabric_type");
        assertThat(CollectionDefinition.storageFor("destinations")).isEqualTo("master_destinations");
    }
}
