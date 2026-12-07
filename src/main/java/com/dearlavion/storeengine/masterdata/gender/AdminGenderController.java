package com.dearlavion.storeengine.masterdata.gender;

import com.dearlavion.storeengine.masterdata.gender.model.Gender;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/genders")
public class AdminGenderController extends AbstractAdminReferenceItemController<Gender> {
    public AdminGenderController(GenderService service) {
        super(service);
    }
}
