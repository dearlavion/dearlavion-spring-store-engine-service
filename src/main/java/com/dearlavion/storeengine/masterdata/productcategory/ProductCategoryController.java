package com.dearlavion.storeengine.masterdata.productcategory;

import com.dearlavion.storeengine.masterdata.productcategory.model.ProductCategory;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/product-categories")
public class ProductCategoryController extends AbstractReferenceItemController<ProductCategory> {
    public ProductCategoryController(ProductCategoryService service) {
        super(service);
    }
}
