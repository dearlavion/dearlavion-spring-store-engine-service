package com.dearlavion.storeengine.collection;

import com.dearlavion.storeengine.collection.model.BuiltKit;
import com.dearlavion.storeengine.collection.model.KitItem;
import com.dearlavion.storeengine.collection.model.KitProduct;
import com.dearlavion.storeengine.collection.request.BuiltKitRequest;
import com.dearlavion.storeengine.collection.request.KitItemRequest;
import com.dearlavion.storeengine.collection.request.KitProductRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CollectionMapper {

    public BuiltKit toBuiltKit(BuiltKitRequest dto) {
        BuiltKit kit = new BuiltKit();
        kit.setItems(toKitItems(dto.items()));
        kit.setSummary(dto.summary() != null ? dto.summary() : "");
        kit.setTitle(dto.title());
        return kit;
    }

    public List<KitItem> toKitItems(List<KitItemRequest> items) {
        List<KitItem> result = new ArrayList<>();
        if (items == null) return result;

        for (KitItemRequest dto : items) {
            KitItem item = new KitItem();
            item.setLabel(dto.label());
            item.setProducts(toKitProducts(dto));
            result.add(item);
        }
        return result;
    }

    /**
     * Writes only the nested shape. A client still sending the old single {@code productId} has it
     * folded into a one-product list here, so nothing downstream has to know which form arrived.
     */
    private List<KitProduct> toKitProducts(KitItemRequest dto) {
        List<KitProduct> products = new ArrayList<>();
        if (dto.products() != null) {
            for (KitProductRequest product : dto.products()) {
                products.add(new KitProduct(product.productId(), product.productItemId()));
            }
        }
        if (products.isEmpty() && dto.productId() != null && !dto.productId().isBlank()) {
            products.add(new KitProduct(dto.productId()));
        }
        return products;
    }

    /**
     * Presents a stored kit in the nested shape regardless of when it was written.
     *
     * <p>Kits saved before items could hold several products have {@code productId} and no
     * {@code products}; those are surfaced as a single-product item. Doing it on read rather than
     * migrating means no stored document is rewritten, and each kit adopts the new shape naturally
     * the next time it is saved.
     */
    public BuiltKit normalise(BuiltKit kit) {
        if (kit == null || kit.getItems() == null) return kit;

        for (KitItem item : kit.getItems()) {
            if (item.getProducts() == null) item.setProducts(new ArrayList<>());
            if (item.getProducts().isEmpty() && item.getProductId() != null && !item.getProductId().isBlank()) {
                item.getProducts().add(new KitProduct(item.getProductId()));
            }
        }
        return kit;
    }
}
