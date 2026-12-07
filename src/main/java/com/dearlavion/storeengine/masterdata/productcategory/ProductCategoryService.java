package com.dearlavion.storeengine.masterdata.productcategory;

import com.dearlavion.storeengine.masterdata.productcategory.model.ProductCategory;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class ProductCategoryService extends AbstractReferenceItemService<ProductCategory> {
    public ProductCategoryService(ProductCategoryRepository repository) {
        super(repository, ProductCategory::new, "ProductCategory");
    }
}
