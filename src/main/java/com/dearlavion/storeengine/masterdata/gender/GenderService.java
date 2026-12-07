package com.dearlavion.storeengine.masterdata.gender;

import com.dearlavion.storeengine.masterdata.gender.model.Gender;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class GenderService extends AbstractReferenceItemService<Gender> {
    public GenderService(GenderRepository repository) {
        super(repository, Gender::new, "Gender");
    }
}
