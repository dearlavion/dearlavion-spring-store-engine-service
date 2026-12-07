package com.dearlavion.storeengine.masterdata.gender;

import com.dearlavion.storeengine.masterdata.gender.model.Gender;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/genders")
public class GenderController extends AbstractReferenceItemController<Gender> {
    public GenderController(GenderService service) {
        super(service);
    }
}
