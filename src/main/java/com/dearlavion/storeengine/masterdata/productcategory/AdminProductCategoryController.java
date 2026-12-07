package com.dearlavion.storeengine.masterdata.productcategory;

import com.dearlavion.storeengine.masterdata.productcategory.model.ProductCategory;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/product-categories")
public class AdminProductCategoryController extends AbstractAdminReferenceItemController<ProductCategory> {
    public AdminProductCategoryController(ProductCategoryService service) {
        super(service);
    }
}
