package com.dearlavion.storeengine.collection;

import com.dearlavion.storeengine.collection.model.BuiltKit;
import com.dearlavion.storeengine.collection.model.KitItem;
import com.dearlavion.storeengine.collection.model.SavedKit;
import com.dearlavion.storeengine.collection.request.BuiltKitRequest;
import com.dearlavion.storeengine.collection.request.KitItemRequest;
import com.dearlavion.storeengine.collection.request.KitProductRequest;
import com.dearlavion.storeengine.collection.request.UpdateSavedKitRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Covers the shape change that let a kit item hold several product items, and — more importantly —
 * that kits saved in the old single-product shape still read correctly. No Spring context or
 * database, so it runs on every build.
 */
class CollectionServiceTest {

    private static final String OWNER = "user-1";

    private SavedKitRepository repository;
    private CollectionService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(SavedKitRepository.class);
        Mockito.when(repository.save(Mockito.any())).thenAnswer(i -> i.getArgument(0));
        Mockito.when(repository.existsById(Mockito.anyString())).thenReturn(false);
        service = new CollectionService(repository, new CollectionMapper());
    }

    /** A kit exactly as it sits in Mongo from before items could hold several products. */
    private static SavedKit legacyKit() {
        KitItem item = new KitItem();
        item.setLabel("Polarized Sunglasses");
        item.setProductId("polarized-sunglasses");

        BuiltKit kit = new BuiltKit();
        kit.setItems(new java.util.ArrayList<>(List.of(item)));

        SavedKit saved = new SavedKit();
        saved.setId("beach-trip");
        saved.setUserId(OWNER);
        saved.setKit(kit);
        return saved;
    }

    @Test
    void aKitSavedBeforeTheShapeChangeReadsAsOneProduct() {
        // The guarantee that made a data migration unnecessary: old documents are presented in the
        // new shape, so /my-kit only ever handles one form.
        Mockito.when(repository.findByUserIdOrderBySavedAtDesc(OWNER)).thenReturn(List.of(legacyKit()));

        KitItem item = service.listForUser(OWNER).get(0).getKit().getItems().get(0);

        assertThat(item.getLabel()).isEqualTo("Polarized Sunglasses");
        assertThat(item.getProducts()).hasSize(1);
        assertThat(item.getProducts().get(0).getProductId()).isEqualTo("polarized-sunglasses");
        assertThat(item.getProducts().get(0).getProductItemId()).isNull();
    }

    @Test
    void anItemCanHoldSeveralProductItems() {
        UpdateSavedKitRequest patch = new UpdateSavedKitRequest(null, List.of(
                new KitItemRequest("Sun protection", List.of(
                        new KitProductRequest("50ml-sunscreen-spf50", "sku-50ml"),
                        new KitProductRequest("after-sun-aloe-gel", "sku-100ml")), null)));
        Mockito.when(repository.findByIdAndUserId("beach-trip", OWNER)).thenReturn(Optional.of(legacyKit()));

        KitItem item = service.update(OWNER, "beach-trip", patch).getKit().getItems().get(0);

        assertThat(item.getLabel()).isEqualTo("Sun protection");
        assertThat(item.getProducts()).hasSize(2);
        assertThat(item.getProducts().get(0).getProductItemId()).isEqualTo("sku-50ml");
    }

    @Test
    void anItemMayBeAHeadingWithNothingUnderItYet() {
        UpdateSavedKitRequest patch = new UpdateSavedKitRequest(null,
                List.of(new KitItemRequest("Drying off", List.of(), null)));
        Mockito.when(repository.findByIdAndUserId("beach-trip", OWNER)).thenReturn(Optional.of(legacyKit()));

        KitItem item = service.update(OWNER, "beach-trip", patch).getKit().getItems().get(0);

        assertThat(item.getLabel()).isEqualTo("Drying off");
        assertThat(item.getProducts()).isEmpty();
    }

    @Test
    void anOlderClientSendingASingleProductIdStillWorks() {
        UpdateSavedKitRequest patch = new UpdateSavedKitRequest(null,
                List.of(new KitItemRequest("Sunglasses", null, "polarized-sunglasses")));
        Mockito.when(repository.findByIdAndUserId("beach-trip", OWNER)).thenReturn(Optional.of(legacyKit()));

        KitItem item = service.update(OWNER, "beach-trip", patch).getKit().getItems().get(0);

        assertThat(item.getProducts()).hasSize(1);
        assertThat(item.getProducts().get(0).getProductId()).isEqualTo("polarized-sunglasses");
    }

    @Test
    void aKitCanBeCreatedEmptyAndFilledInLater() {
        // What "start a kit from scratch" needs: no new endpoint, just an empty item list.
        SavedKit created = service.save(OWNER, "Toiletry Kit", new BuiltKitRequest(List.of(), "", null));

        assertThat(created.getName()).isEqualTo("Toiletry Kit");
        assertThat(created.getKit().getItems()).isEmpty();
        assertThat(created.getUserId()).isEqualTo(OWNER);
    }
}
