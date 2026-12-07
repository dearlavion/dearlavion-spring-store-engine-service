package com.dearlavion.storeengine.masterdata.kitcategory;

import com.dearlavion.storeengine.masterdata.kitcategory.model.KitCategory;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/kit-categories")
public class KitCategoryController extends AbstractReferenceItemController<KitCategory> {
    public KitCategoryController(KitCategoryService service) {
        super(service);
    }
}
