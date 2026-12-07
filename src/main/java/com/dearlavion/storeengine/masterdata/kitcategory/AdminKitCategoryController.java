package com.dearlavion.storeengine.masterdata.kitcategory;

import com.dearlavion.storeengine.masterdata.kitcategory.model.KitCategory;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/kit-categories")
public class AdminKitCategoryController extends AbstractAdminReferenceItemController<KitCategory> {
    public AdminKitCategoryController(KitCategoryService service) {
        super(service);
    }
}
