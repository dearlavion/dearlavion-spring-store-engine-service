package com.dearlavion.storeengine.masterdata.kitcategory;

import com.dearlavion.storeengine.masterdata.kitcategory.model.KitCategory;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class KitCategoryService extends AbstractReferenceItemService<KitCategory> {
    public KitCategoryService(KitCategoryRepository repository) {
        super(repository, KitCategory::new, "KitCategory");
    }
}
